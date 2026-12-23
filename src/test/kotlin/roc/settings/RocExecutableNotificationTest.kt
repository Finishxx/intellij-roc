package org.roc.community.roc.settings

import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.notification.Notification
import com.intellij.notification.NotificationAction
import com.intellij.notification.Notifications
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.Disposable
import com.intellij.openapi.actionSystem.ActionUiKind
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.application.impl.LaterInvocator
import com.intellij.openapi.project.Project
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.impl.TempDirTestFixtureImpl
import com.intellij.testFramework.replaceService
import com.intellij.util.SystemProperties
import org.junit.Assert.assertThrows as expectThrows
import org.roc.community.roc.install.RocInstallCommand
import java.lang.reflect.Proxy
import java.nio.file.Files
import java.nio.file.Path

class RocExecutableNotificationTest : BasePlatformTestCase() {
    private var onPath: String? = null
    private var lookup: () -> String? = { onPath }
    private val base get() = Path.of(myFixture.tempDirFixture.tempDirPath)
    private val checkedPaths = mutableListOf<Path>()
    private val settings by lazy {
        RocSettings(project, { null }, { lookup() }, {
            checkedPaths.add(it)
            Files.isRegularFile(it) && Files.isExecutable(it)
        }, { base.toString() })
    }

    override fun createTempDirTestFixture() = TempDirTestFixtureImpl()

    override fun setUp() {
        super.setUp()
        val trust = TrustedProjects.isProjectTrusted(project)
        disposeOnTearDown(Disposable { TrustedProjects.setProjectTrusted(project, trust) })
        TrustedProjects.setProjectTrusted(project, true)
        settings.loadState(RocSettingsState().apply { lspEnabled = false })
        project.replaceService(RocSettings::class.java, settings, testRootDisposable)
    }

    fun testFixedPathForms() {
        val home = Path.of(SystemProperties.getUserHome())
        val nested = executable("bin/roc")
        val literal = executable("~user/roc")
        val bare = executable("roc")
        val homeRelative = home.relativize(nested)
        for ((value, expected) in listOf(
            "~/$homeRelative" to home.resolve(homeRelative), "~\\$homeRelative" to home.resolve(homeRelative),
            "\${userHome}/$homeRelative" to home.resolve(homeRelative),
            "~user/roc" to literal, "bin/roc" to nested, "roc" to bare,
        )) {
            fixed(value)
            assertEquals(expected.toString(), settings.resolveRocExecutable())
        }
        Files.delete(bare)
        onPath = nested.toString()
        val notExecutable = Files.createFile(base.resolve("not executable"))
        fixed("~")
        expectThrows(RocInvalidFixedPath::class.java) { settings.resolveRocExecutable() }
        assertEquals(home, checkedPaths.last())
        val invalid = listOf(" ", "roc", "bin", "missing", "\u0000")
        for (value in if (Files.isExecutable(notExecutable)) invalid else invalid + "not executable") {
            fixed(value)
            expectThrows(value, RocInvalidFixedPath::class.java) { settings.resolveRocExecutable() }
        }
        val rootless = RocSettings(project, { null }, { onPath }, projectBasePath = { null })
        val relativeToProcess = Path.of("").toAbsolutePath().relativize(nested)
        assertTrue(Files.isExecutable(relativeToProcess))
        fixed(relativeToProcess.toString())
        expectThrows(RocInvalidFixedPath::class.java) { rootless.resolveRocExecutable(settings.snapshot()) }
    }

    fun testDefaultFileRuleAndProjectFolder() {
        val folder = Files.createDirectory(base.resolve("test-project"))
        Files.createDirectory(folder.resolve(".idea"))
        val local = PlatformTestUtil.loadAndOpenProject(folder, testRootDisposable)
        local.getService(RocSettings::class.java).lspEnabled = false
        TrustedProjects.setProjectTrusted(local, true)
        val defaults = RocSettings(local, { null }, { error("Unexpected PATH lookup") })
        fixed(".")
        expectThrows(RocInvalidFixedPath::class.java) { defaults.resolveRocExecutable(settings.snapshot()) }

        val file = executable("test-project/relative-roc")
        fixed("relative-roc")
        assertEquals(file, Path.of(defaults.resolveRocExecutable(settings.snapshot())))
    }

    fun testBlankFixedPathHasSpecificDiagnosticAndOffersHelp() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        fixed("  ")
        val failure = expectThrows(RocInvalidFixedPath::class.java) { settings.resolveRocExecutable() }
        assertEquals("Roc executable path is not configured", failure.message)
        reportRocExecutableFailure(project, failure)
        probe.finish()
        assertEquals(failure.message, probe.notifications.single().content)
    }

    fun testDefaultSinkPublishesOnProjectBus() {
        val received = mutableListOf<Notification>()
        project.messageBus.connect(testRootDisposable).subscribe(Notifications.TOPIC, object : Notifications {
            override fun notify(notification: Notification) {
                if (notification.groupId == "Roc Installation") received.add(notification)
            }
        })
        val probe = RocExecutableNotification(project, headless = false)
        probe.report()
        PlatformTestUtil.waitWithEventsDispatching("Roc help was not delivered", { received.isNotEmpty() }, 10)
        val offer = received.single()
        try {
            assertEquals("roc not found on PATH", offer.content)
        } finally {
            offer.expire()
        }
    }

    fun testUnrelatedChangeBeforeDisplayStillOffersHelp() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        probe.service.report()
        settings.update { serverArguments = "new arguments" }
        probe.finish()
        assertEquals("roc not found on PATH", probe.notifications.single().content)
    }

    fun testSettingsChangeDuringTheCheckDoesNotUseAnOldResult() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        val executable = executable("new")
        lookup = {
            fixed(executable.toString())
            null
        }
        probe.service.report()
        probe.finish()
        assertEquals(listOf(executable), checkedPaths)
        assertEmpty(probe.notifications)
        Files.delete(executable)
        probe.service.report()
        probe.finish()
        assertSize(1, probe.notifications)
    }

    fun testResolutionRunsInTheDisplayStep() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        var onUi = false
        lookup = {
            onUi = ApplicationManager.getApplication().isDispatchThread
            null
        }
        probe.service.report()
        probe.finish()
        assertTrue("The display step did not check for Roc on the UI thread", onUi)
        assertSize(1, probe.notifications)
    }

    fun testReloadResetsTheLimit() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        probe.service.report()
        probe.finish()
        assertSize(1, probe.notifications)
        settings.loadState(settings.snapshot().apply { serverArguments = "reloaded arguments" })
        probe.service.report()
        probe.finish()
        assertSize(2, probe.notifications)
    }

    fun testDialogAlreadyOpenDefersTheCheck() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        var checks = 0
        lookup = { checks++; null }
        val modal = Any()
        LaterInvocator.enterModal(modal)
        try {
            probe.service.report()
            probe.finish()
            assertEquals(0, checks)
            assertEmpty(probe.notifications)
        } finally {
            LaterInvocator.leaveModal(modal)
        }
        probe.finish()
        assertEquals(1, checks)
        assertSize(1, probe.notifications)
    }

    fun testTrustRemovedBeforeDisplayPreventsFileAccessAndHelp() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        fixed("missing")
        val failure = expectThrows(RocInvalidFixedPath::class.java) { settings.resolveRocExecutable() }
        val before = checkedPaths.toList()
        reportRocExecutableFailure(project, failure)
        TrustedProjects.setProjectTrusted(project, false)
        probe.finish()
        assertEquals(before, checkedPaths)
        assertEmpty(probe.notifications)
    }

    fun testOnlyDownloadAndCompletedSelectionExpireHelp() {
        var selection: String? = null
        var opened = 0
        var downloaded = 0
        val probe = RocHelpTestProbe(project, testRootDisposable, choose = { selection }, install = { downloaded++ }, browse = { opened++ })
        probe.service.report()
        probe.finish()
        val offer = probe.notifications.single()
        click(offer, "Install Instructions")
        assertEquals(1, opened)
        assertFalse(offer.isExpired)
        click(offer, "Select Executable")
        assertFalse(offer.isExpired)

        selection = executable("selected").toString()
        click(offer, "Select Executable")
        assertTrue(offer.isExpired)
        assertEquals(selection, settings.rocExecutablePath)
        fixed("missing")
        probe.service.report()
        probe.finish()
        val second = probe.notifications.last()
        click(second, "Download Roc")
        assertTrue(second.isExpired)
        assertEquals(1, downloaded)
    }

    fun testClosedProjectIgnoresActionsAndChooserResult() {
        var open = true
        var chooserCalls = 0
        val closing = Proxy.newProxyInstance(Project::class.java.classLoader, arrayOf(Project::class.java)) { _, method, args ->
            if (method.name == "isOpen") open else method.invoke(project, *(args ?: emptyArray()))
        } as Project
        val selection = executable("selected").toString()
        val probe = RocHelpTestProbe(closing, testRootDisposable, register = false, choose = {
            chooserCalls++
            open = false
            selection
        })
        probe.service.report()
        probe.finish()
        val offer = probe.notifications.single()
        val revision = settings.revision
        click(offer, "Select Executable")
        click(offer, "Select Executable")
        click(offer, "Install Instructions")
        click(offer, "Download Roc")
        assertEquals(1, chooserCalls)
        assertEquals(revision, settings.revision)
    }

    private fun click(offer: Notification, label: String) {
        val action = offer.actions.single { it.templatePresentation.text == label } as NotificationAction
        val event = AnActionEvent.createEvent(action, DataContext.EMPTY_CONTEXT, null, "test", ActionUiKind.NONE, null)
        action.actionPerformed(event, offer)
    }

    fun testTrustRefusalTouchesNoFileAndDoesNotReport() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        fixed(executable("roc").toString())
        TrustedProjects.setProjectTrusted(project, false)
        val failure = expectThrows(RocFixedPathUntrusted::class.java) { settings.resolveRocExecutable() }
        var lookups = 0
        lookup = {
            lookups++
            null
        }
        reportRocExecutableFailure(project, failure)
        settings.rocExecutableDiscovery = RocExecutableDiscovery.PATH
        probe.finish()
        assertEmpty(checkedPaths)
        assertEmpty(probe.notifications)
        assertEquals(0, lookups)
    }

    fun testSimultaneousFailuresShareOneNotificationUntilAnySettingsChange() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        var checks = 0
        lookup = {
            checks++
            null
        }
        repeat(2) { probe.service.report() }
        probe.finish()
        assertSize(1, probe.notifications)
        assertEquals(1, checks)
        TrustedProjects.setProjectTrusted(project, false)
        probe.service.report()
        probe.finish()
        assertSize(1, probe.notifications)
        assertEquals(1, checks)
        settings.update { serverArguments = "new arguments" }
        probe.service.report()
        probe.finish()
        assertSize(2, probe.notifications)
        assertEquals(2, checks)
    }

    fun testStaleFailureDoesNotUseTheLimit() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        probe.service.report()
        settings.update { serverArguments = "new arguments" }
        onPath = executable("roc").toString()
        probe.finish()
        assertEmpty(probe.notifications)

        onPath = null
        probe.service.report()
        probe.finish()
        assertSize(1, probe.notifications)
    }

    fun testReportQueuedBeforeModalIsCheckedAfterModal() {
        val probe = RocHelpTestProbe(project, testRootDisposable)
        probe.service.report()
        val modal = Any()
        LaterInvocator.enterModal(modal)
        try {
            probe.finish()
            assertEmpty(probe.notifications)
            onPath = executable("roc").toString()
        } finally {
            LaterInvocator.leaveModal(modal)
        }
        probe.finish()
        assertEmpty(probe.notifications)
        onPath = null
        probe.service.report()
        probe.finish()
        assertSize(1, probe.notifications)
    }

    fun testProjectCloseAndHeadlessSkipDelivery() {
        var checks = 0
        lookup = {
            checks++
            null
        }
        val headless = RocHelpTestProbe(project, testRootDisposable, headless = true)
        headless.service.report()
        headless.finish()
        assertEquals(0, checks)
        assertEmpty(headless.notifications)
        var open = true
        val closing = Proxy.newProxyInstance(Project::class.java.classLoader, arrayOf(Project::class.java)) { _, method, args ->
            if (method.name == "isOpen") open else method.invoke(project, *(args ?: emptyArray()))
        } as Project
        val probe = RocHelpTestProbe(closing, testRootDisposable, register = false)
        probe.service.report()
        open = false
        probe.finish()
        assertEquals(0, checks)
        assertEmpty(probe.notifications)
    }

    fun testActionsAndEscaping() {
        var selection: String? = null
        val requests = mutableListOf<RocInstallCommand.NotificationRequest>()
        val links = mutableListOf<String>()
        val probe = RocHelpTestProbe(project, testRootDisposable, choose = { selection }, install = { requests.add(it) }, browse = { links.add(it) })
        fixed("<b>&")
        probe.service.report()
        probe.finish()
        val offer = probe.notifications.single()
        assertEquals("Fixed path does not name an executable file: &lt;b&gt;&amp;", offer.content)
        fun click(label: String) = click(offer, label)
        click("Install Instructions")
        assertEquals(listOf("https://www.roc-lang.org/install"), links)
        val unchanged = settings.revision
        click("Select Executable")
        assertEquals(unchanged, settings.revision)
        settings.rocExecutableDiscovery = RocExecutableDiscovery.PATH
        selection = executable("selected roc").toString()
        val before = settings.revision
        click("Select Executable")
        assertEquals(before + 1, settings.revision)
        assertEquals(RocExecutableDiscovery.SETTINGS, settings.rocExecutableDiscovery)
        assertEquals(selection, settings.rocExecutablePath)

        fixed("missing")
        probe.service.report()
        probe.finish()
        val downloadOffer = probe.notifications.last()
        val displayRevision = settings.executableRevision
        fixed("<other>&")
        assertTrue(settings.executableRevision > displayRevision)
        click(downloadOffer, "Download Roc")
        assertEquals(listOf(RocInstallCommand.NotificationRequest(settings, settings.executableRevision)), requests)
    }

    private fun fixed(path: String) = settings.update {
        rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
        rocExecutablePath = path
    }

    private fun executable(name: String): Path = base.resolve(name).also {
        Files.createDirectories(it.parent)
        Files.createFile(it)
        assertTrue(it.toFile().setExecutable(true))
    }
}

internal class RocHelpTestProbe(
    project: Project,
    lifetime: Disposable,
    headless: Boolean = false,
    register: Boolean = true,
    choose: () -> String? = { error("Unexpected chooser") },
    install: (RocInstallCommand.NotificationRequest) -> Unit = { error("Unexpected install") },
    browse: (String) -> Unit = { error("Unexpected browser") },
) {
    val notifications = mutableListOf<Notification>()
    val service = RocExecutableNotification(project, headless, { notifications.add(it) }, choose, install, browse)

    init {
        if (register) project.replaceService(RocExecutableNotification::class.java, service, lifetime)
    }

    fun finish() = PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
}
