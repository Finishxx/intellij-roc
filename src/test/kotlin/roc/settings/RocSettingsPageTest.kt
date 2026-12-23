package org.roc.community.roc.settings

import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.ide.trustedProjects.TrustedProjectsLocator
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.testFramework.ExtensionTestUtil
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.impl.TempDirTestFixtureImpl
import com.intellij.testFramework.replaceService
import com.intellij.util.concurrency.AppExecutorUtil
import com.intellij.util.ui.UIUtil
import org.roc.community.roc.install.DownloadedRoc
import org.roc.community.roc.install.RocInstallCommand
import org.roc.community.roc.install.RocRelease
import org.roc.community.roc.install.RocReleaseAsset
import org.roc.community.roc.install.RocReleasePlatform
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit.SECONDS
import javax.swing.JButton
import javax.swing.JCheckBox
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import javax.swing.JLabel
import javax.swing.JRadioButton

class RocSettingsPageTest : BasePlatformTestCase() {
    private val work = ArrayDeque<Runnable>()
    private var installed: DownloadedRoc? = null
    private var request: Any? = null
    private val settings by lazy { RocSettings(project, { installed }, { "/path/roc" }) }

    override fun createTempDirTestFixture() = TempDirTestFixtureImpl()

    override fun setUp() {
        super.setUp()
        val trusted = TrustedProjects.isProjectTrusted(project)
        disposeOnTearDown(Disposable { TrustedProjects.setProjectTrusted(project, trusted) })
        TrustedProjects.setProjectTrusted(project, true)
        settings.loadState(RocSettingsState().apply { lspEnabled = false })
        project.replaceService(RocSettings::class.java, settings, testRootDisposable)
    }

    fun testLatestProbeWinsAndDisposalDiscardsResults() {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val fixed = executable("fixed")
        val page = Page {
            assertFalse(javax.swing.SwingUtilities.isEventDispatchThread())
            if (it == "/path/roc") {
                entered.countDown()
                assertTrue(release.await(10, SECONDS))
                "old version"
            } else null
        }
        assertTrue(page.has("Checking Roc version"))
        drain()
        val old = AppExecutorUtil.getAppExecutorService().submit(work.removeFirst())
        try {
            assertTrue(entered.await(10, SECONDS))
            settings.update {
                rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
                rocExecutablePath = fixed.toString()
            }
            finishChecks()
            assertTrue(page.has("Fixed path: $fixed, version unknown"))
        } finally {
            release.countDown()
            old.get(10, SECONDS)
        }
        drain()
        assertTrue(page.has("Fixed path: $fixed, version unknown"))
        assertFalse(page.has("old version"))

        page.configurable.reset()
        page.configurable.apply()
        drain()
        assertTrue(page.has("Checking Roc version"))
        runChecks()
        page.configurable.disposeUIResources()
        settings.rocExecutablePath = "/after-close/roc"
        drain()
        assertTrue(page.has("Checking Roc version"))
        assertEmpty(work)
    }

    fun testSavedPathChangeDropsResultBeforePageReceivesRefresh() {
        val old = executable("old")
        val new = executable("new")
        settings.update {
            rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
            rocExecutablePath = old.toString()
        }
        lateinit var page: Page
        var sawOldResult = false
        project.messageBus.connect(testRootDisposable).subscribe(RocSettings.CHANGED, Runnable {
            drain()
            sawOldResult = page.has("Fixed path: $old, 1.0")
        })
        page = Page { "1.0" }
        drain()
        runChecks()
        settings.rocExecutablePath = new.toString()
        assertFalse("The old path became visible after the saved path changed", sawOldResult)
        finishChecks()
        assertTrue(page.has("Fixed path: $new, 1.0"))
    }

    fun testTrustAndApplyUseSavedChoiceWithoutStartingUnqualifiedProgram() {
        var probes = 0
        val page = Page {
            probes++
            "1.0"
        }
        finishChecks()
        assertTrue(page.has("Roc in use from saved settings"))
        assertTrue(page.has("PATH: /path/roc, 1.0"))
        page.choice("Fixed path").doClick()
        val fixed = executable("fixed")
        settings.rocExecutablePath = fixed.toString()
        finishChecks()
        assertTrue(page.has("PATH: /path/roc, 1.0"))
        page.configurable.reset()
        page.choice("Fixed path").doClick()
        page.configurable.apply()
        finishChecks()
        assertTrue(page.has("Fixed path: $fixed, 1.0"))
        assertEquals(3, probes)
        TrustedProjects.setProjectTrusted(project, false)
        finishChecks()
        assertTrue(page.has("Trust the project before using the fixed path."))
        assertEquals(3, probes)
    }

    fun testFixedPathProbeRequiresTrustAtResolution() {
        settings.update {
            rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
            rocExecutablePath = executable("fixed").toString()
        }
        val trustedRoot = myFixture.tempDirFixture.findOrCreateDir("trusted").toNioPath()
        val untrustedRoot = myFixture.tempDirFixture.findOrCreateDir("untrusted").toNioPath()
        val recordTrust = ThreadLocal<Boolean>()
        val locator = object : TrustedProjectsLocator {
            override fun getProjectRoots(project: Project): List<Path> {
                val trusted = recordTrust.get() == true
                recordTrust.remove()
                return listOf(if (trusted) trustedRoot else untrustedRoot)
            }

            override fun getProjectRoots(projectRoot: Path, project: Project?) = listOf(projectRoot)
        }
        ExtensionTestUtil.maskExtensions(TrustedProjectsLocator.EP_NAME, listOf(locator), testRootDisposable)
        TrustedProjects.setProjectTrusted(trustedRoot, true)
        TrustedProjects.setProjectTrusted(untrustedRoot, false)

        val probes = mutableListOf<String>()
        val page = Page {
            probes.add(it)
            "1.0"
        }
        drain()
        val check = work.removeFirst()
        AppExecutorUtil.getAppExecutorService().submit {
            // Only the first trust read in this check sees the trusted root.
            recordTrust.set(true)
            try {
                check.run()
                assertFalse("The page did not record the initial trust state", recordTrust.get() == true)
            } finally {
                recordTrust.remove()
            }
        }.get(10, SECONDS)
        drain()
        assertEquals("A fixed-path probe ran after trust changed", emptyList<String>(), probes)
        assertTrue(page.has("Checking Roc version"))
    }

    fun testInstallRefreshesAllPagesAndRespectsEachPageChoice() {
        val first = Page()
        val other = Page()
        finishChecks()
        assertTrue(first.has("No downloaded Roc is installed."))
        for ((tag, changed, closed) in listOf(Triple("first", false, false), Triple("second", true, false), Triple("third", false, true))) {
            first.choice("PATH").doClick()
            first.install()
            if (changed) {
                first.choice("Fixed path").doClick()
                first.choice("PATH").doClick()
            }
            if (closed) first.configurable.disposeUIResources()
            RocInstallCommand.install(
                detectPlatform = { RocReleasePlatform.LINUX_X64 },
                newestRelease = { RocRelease(tag, Instant.EPOCH, false, RocReleaseAsset("roc", "", null)) },
                installAttempt = { select ->
                    val release = select().first
                    val path = myFixture.tempDirFixture.createFile("$tag.exe").toNioPath()
                    if (!Files.isExecutable(path)) assertTrue(path.toFile().setExecutable(true))
                    DownloadedRoc(release.tag, release.publishedAt, path).also { installed = it }
                },
                openProjects = { emptyArray() }, notify = { _, _ -> }, request = checkNotNull(request),
            )
            finishChecks()
            assertTrue(other.has("$tag, published 1970-01-01"))
            assertTrue(other.has("PATH: /path/roc, 1.0"))
            assertTrue(other.choice("PATH").isSelected)
            assertEquals(!changed && !closed, first.choice("Downloaded Roc").isSelected)
            assertEquals(!closed, first.has("$tag, published 1970-01-01"))
            assertEquals(RocExecutableDiscovery.PATH, settings.rocExecutableDiscovery)
        }
    }

    fun testInstallRefreshesRocInUseOnEveryOpenPage() {
        var version = "before install"
        val first = Page { version }
        val other = Page { version }
        finishChecks()
        for (page in listOf(first, other)) assertTrue(page.has("PATH: /path/roc, before install"))

        first.install()
        RocInstallCommand.install(
            detectPlatform = { RocReleasePlatform.LINUX_X64 },
            newestRelease = { RocRelease("new", Instant.EPOCH, false, RocReleaseAsset("roc", "", null)) },
            installAttempt = { select ->
                val release = select().first
                version = "after install"
                DownloadedRoc(release.tag, release.publishedAt, executable("new")).also { installed = it }
            },
            openProjects = { emptyArray() }, notify = { _, _ -> }, request = checkNotNull(request),
        )
        finishChecks()
        for (page in listOf(first, other)) {
            assertTrue(page.has("new, published 1970-01-01"))
            assertTrue("An open page did not refresh Roc in use", page.has("PATH: /path/roc, after install"))
        }
    }

    fun testDownloadedLineReportsUnusableRecordAndDoesNotProbe() {
        val path = executable("recorded")
        installed = DownloadedRoc("recorded", Instant.EPOCH, path)
        val probes = mutableListOf<String>()
        val page = Page {
            probes.add(it)
            "1.0"
        }
        finishChecks()
        assertTrue(page.has("recorded, published 1970-01-01"))
        assertEquals(listOf("/path/roc"), probes)

        Files.delete(path)
        settings.rocExecutablePath = "/unused/roc"
        finishChecks()
        assertTrue("The record still exists but its file is missing", page.has("The downloaded Roc is missing or not usable."))
        assertFalse(page.has("No downloaded Roc is installed."))
        assertEquals(listOf("/path/roc", "/path/roc"), probes)

        if (Files.getFileStore(path.parent).supportsFileAttributeView("posix")) {
            Files.createFile(path)
            assertFalse(Files.isExecutable(path))
            settings.rocExecutablePath = "/still-unused/roc"
            finishChecks()
            assertTrue("The recorded file is not executable", page.has("The downloaded Roc is missing or not usable."))
            assertFalse(page.has("No downloaded Roc is installed."))
            assertEquals(List(3) { "/path/roc" }, probes)
        }
    }

    fun testClosedPageDoesNotQueueWorkOnChanges() {
        val page = Page()
        finishChecks()
        page.install()
        page.configurable.disposeUIResources()

        val queued = listOf(
            "saved settings" to { settings.rocExecutablePath = "/after-close/roc" },
            "project trust" to { TrustedProjects.setProjectTrusted(project, false) },
            "install finish" to {
                ApplicationManager.getApplication().messageBus.syncPublisher(RocInstallCommand.FINISHED)
                    .finished(checkNotNull(request), true)
            },
        ).mapNotNull { (event, publish) ->
            publish()
            drain()
            event.takeIf { work.isNotEmpty() }.also { work.clear() }
        }
        assertEmpty(queued)
    }

    fun testUntouchedExecutableFieldsTakeOverSavedValuesAndKeepOtherEdits() {
        val page = Page()
        page.lsp.doClick()
        val fixed = executable("selected").toString()
        settings.update {
            rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
            rocExecutablePath = fixed
        }
        finishChecks()
        assertTrue(page.choice("Fixed path").isSelected)
        assertEquals(fixed, page.path.text)
        assertTrue(page.lsp.isSelected)
        assertTrue(page.configurable.isModified())
    }

    fun testEditedFieldsStayOnPageAndApplyOnlyWritesTheEditedField() {
        val page = Page()
        page.path.text = "draft"
        settings.update {
            rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED
            rocExecutablePath = "outside"
        }
        finishChecks()
        assertTrue(page.choice("PATH").isSelected)
        assertEquals("draft", page.path.text)
        page.configurable.apply()
        assertEquals(RocExecutableDiscovery.DOWNLOADED, settings.rocExecutableDiscovery)
        assertEquals("draft", settings.rocExecutablePath)

        page.choice("Fixed path").doClick()
        settings.rocExecutablePath = "newer"
        finishChecks()
        assertTrue(page.choice("Fixed path").isSelected)
        assertEquals("draft", page.path.text)
        page.configurable.apply()
        assertEquals(RocExecutableDiscovery.SETTINGS, settings.rocExecutableDiscovery)
        assertEquals("newer", settings.rocExecutablePath)
    }

    fun testPageInstallSelectionSurvivesAnOutsidePathChange() {
        val page = Page()
        page.install()
        ApplicationManager.getApplication().messageBus.syncPublisher(RocInstallCommand.FINISHED).finished(request, true)
        finishChecks()
        settings.rocExecutablePath = "outside"
        finishChecks()
        assertTrue(page.choice("Downloaded Roc").isSelected)
        assertEquals("", page.path.text)
        page.configurable.apply()
        assertEquals(RocExecutableDiscovery.DOWNLOADED, settings.rocExecutableDiscovery)
        assertEquals("outside", settings.rocExecutablePath)
    }

    fun testApplyBeforeQueuedRefreshDoesNotRestoreOldValues() {
        val page = Page()
        page.lsp.doClick()
        settings.update {
            rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED
            rocExecutablePath = "outside"
        }
        assertTrue(page.choice("PATH").isSelected)
        page.configurable.apply()
        assertEquals(RocExecutableDiscovery.DOWNLOADED, settings.rocExecutableDiscovery)
        assertEquals("outside", settings.rocExecutablePath)
        assertTrue(settings.lspEnabled)
    }

    fun testRevertedEditsStillSaveBothControlsAfterAnOutsideChange() {
        val page = Page()
        page.choice("Fixed path").doClick()
        page.path.text = "draft"
        settings.update {
            rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED
            rocExecutablePath = "outside"
        }
        finishChecks()
        page.choice("PATH").doClick()
        page.path.text = ""
        assertTrue(page.configurable.isModified())
        page.configurable.apply()
        assertEquals(RocExecutableDiscovery.PATH, settings.rocExecutableDiscovery)
        assertEquals("", settings.rocExecutablePath.orEmpty())
        assertFalse(page.configurable.isModified())
    }

    fun testInstallWithDownloadedAlreadySelectedDoesNotMarkPageEdited() {
        settings.rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED
        val page = Page()
        page.install()
        finishInstall()
        assertFalse(page.configurable.isModified())

        settings.update {
            rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
            rocExecutablePath = "outside"
        }
        finishChecks()
        assertTrue(page.choice("Fixed path").isSelected)
        assertEquals("outside", page.path.text)
        assertFalse(page.configurable.isModified())
    }

    fun testExecutableControlsAndApplyEnablement() {
        val page = Page()
        assertFalse(page.configurable.isModified())
        page.choice("Fixed path").doClick()
        assertTrue(page.configurable.isModified())
        page.choice("PATH").doClick()
        assertFalse(page.configurable.isModified())
        page.path.text = "draft"
        assertTrue(page.configurable.isModified())
        page.path.text = ""
        assertFalse(page.configurable.isModified())
        page.path.text = "saved"
        page.configurable.apply()
        assertEquals("saved", settings.rocExecutablePath)
        assertFalse(page.configurable.isModified())
        page.choice("Fixed path").doClick()
        page.path.text = "discard"
        assertTrue(page.configurable.isModified())
        page.configurable.reset()
        assertFalse(page.configurable.isModified())
        settings.update {
            rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED
            rocExecutablePath = "newer"
        }
        finishChecks()
        assertTrue(page.choice("Downloaded Roc").isSelected)
        assertEquals("newer", page.path.text)
    }

    fun testOutsideChoiceChangeDoesNotOverridePendingPageInstallSelection() {
        val page = Page()
        page.install()
        settings.rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
        finishChecks()
        assertTrue(page.choice("Fixed path").isSelected)
        assertFalse(page.configurable.isModified())
        finishInstall()
        assertTrue(page.choice("Downloaded Roc").isSelected)
        assertTrue(page.configurable.isModified())
        assertEquals(RocExecutableDiscovery.SETTINGS, settings.rocExecutableDiscovery)
    }

    fun testApplyOfOtherSettingDoesNotChangeExecutableRevision() {
        val page = Page()
        val revision = settings.executableRevision
        page.lsp.doClick()
        page.configurable.apply()
        assertTrue(settings.lspEnabled)
        assertEquals(revision, settings.executableRevision)
    }

    private fun finishInstall() {
        ApplicationManager.getApplication().messageBus.syncPublisher(RocInstallCommand.FINISHED)
            .finished(checkNotNull(request), true)
        finishChecks()
    }

    private fun executable(tag: String) = myFixture.tempDirFixture.createFile("$tag.exe").toNioPath().also {
        if (!Files.isExecutable(it)) assertTrue(it.toFile().setExecutable(true))
    }

    private inner class Page(probe: (String) -> String? = { "1.0" }) {
        val configurable = RocSettingsConfigurable(project, { request = it }, probe, { work.add(it) })
        private val component = configurable.createComponent()
        init {
            disposeOnTearDown(Disposable { configurable.disposeUIResources() })
        }
        val path get() = UIUtil.findComponentsOfType(component, TextFieldWithBrowseButton::class.java).single().textField
        val lsp get() = UIUtil.findComponentsOfType(component, JCheckBox::class.java).single { it.text == "LSP enabled" }
        fun has(text: String) = UIUtil.findComponentsOfType(component, JLabel::class.java).any { it.text?.contains(text) == true }
        fun choice(text: String) = UIUtil.findComponentsOfType(component, JRadioButton::class.java).single { it.text == text }
        fun install() = UIUtil.findComponentsOfType(component, JButton::class.java).single { it.text == "Install or Update Roc" }.doClick()
    }

    private fun drain() = PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
    private fun runChecks() {
        while (work.isNotEmpty()) AppExecutorUtil.getAppExecutorService().submit(work.removeFirst()).get(10, SECONDS)
    }
    private fun finishChecks() {
        drain()
        runChecks()
        drain()
    }
}
