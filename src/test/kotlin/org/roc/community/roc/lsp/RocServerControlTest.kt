package org.roc.community.roc.lsp

import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.openapi.Disposable
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.util.JDOMUtil
import com.intellij.openapi.util.SystemInfoRt
import com.intellij.platform.lsp.api.LspServer
import com.intellij.platform.lsp.api.LspServerDescriptor
import com.intellij.platform.lsp.api.LspServerManager
import com.intellij.platform.lsp.api.LspServerManagerListener
import com.intellij.platform.lsp.api.LspServerSupportProvider
import com.intellij.testFramework.JUnit38AssumeSupportRunner
import com.intellij.testFramework.LightVirtualFile
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.impl.TempDirTestFixtureImpl
import com.intellij.testFramework.replaceService
import com.intellij.util.concurrency.AppExecutorUtil
import com.intellij.util.ui.UIUtil
import com.intellij.util.xmlb.XmlSerializer
import org.junit.Assume.assumeTrue
import org.junit.runner.RunWith
import org.roc.community.roc.RocFileType
import org.roc.community.roc.install.DownloadedRoc
import org.roc.community.roc.install.RocInstallCommand
import org.roc.community.roc.install.RocRelease
import org.roc.community.roc.install.RocReleaseAsset
import org.roc.community.roc.install.RocReleaseFailure
import org.roc.community.roc.install.RocReleasePlatform
import org.roc.community.roc.settings.RocExecutableDiscovery
import org.roc.community.roc.settings.RocHelpTestProbe
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.settings.RocSettingsConfigurable
import org.roc.community.roc.settings.RocSettingsState
import org.roc.community.roc.settings.withControlledRocPath
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit.SECONDS
import javax.swing.JRadioButton

@RunWith(JUnit38AssumeSupportRunner::class)
class RocServerControlTest : BasePlatformTestCase() {
    private val settings get() = project.service<RocSettings>()
    private val requests = mutableListOf<String>()

    override fun createTempDirTestFixture() = TempDirTestFixtureImpl()

    override fun setUp() {
        super.setUp()
        recordServerRequests(project) { requests.add(it) }
        val originalService = settings
        val originalSettings = originalService.snapshot()
        val originallyTrusted = TrustedProjects.isProjectTrusted(project)
        disposeOnTearDown(Disposable {
            originalService.loadState(originalSettings)
            TrustedProjects.setProjectTrusted(project, originallyTrusted)
            drainRequests()
        })
        TrustedProjects.setProjectTrusted(project, true)
        drainRequests()
    }

    fun testOldSettingsAndCommandArguments() {
        val executable = executable("fixed path roc")
        val old = XmlSerializer.deserialize(JDOMUtil.load("""
            <component name="RocSettings">
                <option name="lspEnabled" value="false" />
                <option name="rocExecutableDiscovery" value="SETTINGS" />
                <option name="rocExecutablePath" value="${executable.path}" />
            </component>
        """.trimIndent()), RocSettingsState::class.java)
        settings.loadState(old)
        val descriptor = RocServerDescriptor(project)
        assertFalse(settings.lspEnabled)
        assertEmpty(old.serverDebugFlags)
        assertEquals(listOf(executable.path, "experimental-lsp"), descriptor.createCommandLine().getCommandLineList(null))

        settings.update {
            serverArguments = """experimental-lsp --example "two words" 'three words'"""
            serverDebugFlags.addAll(listOf("--debug-server", "--debug-transport", "--debug-build", "--debug-syntax"))
        }
        val restored = XmlSerializer.deserialize(XmlSerializer.serialize(settings.snapshot()), RocSettingsState::class.java)
        settings.loadState(restored)
        assertEquals(
            listOf(executable.path, "experimental-lsp", "--example", "two words", "three words",
                "--debug-transport", "--debug-build", "--debug-syntax", "--debug-server"),
            descriptor.createCommandLine().getCommandLineList(null),
        )
    }

    fun testFirstStoredSettingsLoadDoesNotRestartServer() {
        assertTrue(project.isInitialized)
        val newSettings = RocSettings(project)
        val stored = RocSettingsState().apply { serverArguments = "experimental-lsp --initial" }

        newSettings.loadState(stored)
        assertEquals(stored, newSettings.snapshot())
        assertEmpty(drainRequests())

        newSettings.loadState(RocSettingsState().apply { copyFrom(stored) })
        assertEmpty(drainRequests())

        newSettings.loadState(RocSettingsState().apply { serverArguments = "experimental-lsp --changed" })
        assertEquals(listOf("restart"), drainRequests())
    }

    fun testSettingsReloadAfterStartingWithoutStoredSettingsRestartsServer() {
        val newSettings = RocSettings(project)
        newSettings.noStateLoaded()
        assertEmpty(drainRequests())

        newSettings.loadState(RocSettingsState().apply { serverArguments = "experimental-lsp --changed" })
        assertEquals(listOf("restart"), drainRequests())

        newSettings.noStateLoaded()
        assertEquals(listOf("restart"), drainRequests())
    }

    fun testStateHeldBySerializerDoesNotChangeWhenFlagsChange() {
        val firstFlags = setOf("--debug-build", "--debug-server")
        val nextFlags = setOf("--debug-syntax", "--debug-transport")
        settings.update { serverDebugFlags.addAll(firstFlags) }

        val component: PersistentStateComponent<RocSettingsState> = settings
        val stateToSave = checkNotNull(component.state)
        settings.update { serverDebugFlags = nextFlags.toMutableSet() }

        val saved = XmlSerializer.deserialize(XmlSerializer.serialize(stateToSave), RocSettingsState::class.java)
        assertEquals(firstFlags, saved.serverDebugFlags)
        assertEquals(nextFlags, checkNotNull(component.state).serverDebugFlags)
    }

    fun testTrustGrantRestartsServerAfterRapidTrustChanges() {
        settings.lspEnabled = true
        drainRequests()

        TrustedProjects.setProjectTrusted(project, false)
        TrustedProjects.setProjectTrusted(project, true)
        assertEquals("restart", drainRequests().last())
    }

    fun testSettingsAndTrustRequestsUseCurrentProjectState() {
        val file = LightVirtualFile("main.roc", RocFileType, "")
        val provider = RocLspServerSupportProvider()
        val descriptor = RocServerDescriptor(project)
        settings.lspEnabled = false
        assertTrue(descriptor.isSupportedFile(file))
        var requested = false
        val starter = object : LspServerSupportProvider.LspServerStarter {
            override fun ensureServerStarted(descriptor: LspServerDescriptor) {
                requested = true
            }
        }
        provider.fileOpened(project, file, starter)
        assertFalse(requested)
        assertEquals(listOf("stop"), drainRequests())

        val changes = listOf<() -> Unit>(
            { settings.lspEnabled = true },
            { settings.rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS },
            { settings.rocExecutablePath = "/fixed/roc" },
            { settings.update { serverArguments = "experimental-lsp --stdio" } },
            { settings.update { serverDebugFlags.add("--debug-build") } },
        )
        for (change in changes) {
            change()
            assertEquals(listOf("restart"), drainRequests())
        }
        settings.update { serverDebugFlags.add("--debug-build") }
        assertEmpty(drainRequests())

        TrustedProjects.setProjectTrusted(project, false)
        provider.fileOpened(project, file, starter)
        assertFalse(requested)
        assertEquals("Trust the project before using the fixed path.", resolutionFailure { settings.resolveRocExecutable() })
        assertEquals("The Roc language server is disabled or the project is not trusted.",
            resolutionFailure { descriptor.startServerProcess() })
        val new = executable("new roc")
        settings.rocExecutablePath = new.path
        assertEquals(listOf("stop", "stop"), drainRequests())
        TrustedProjects.setProjectTrusted(project, true)
        assertEquals(listOf("restart"), drainRequests())
        provider.fileOpened(project, file, starter)
        assertTrue(requested)
        assertEquals(new.path, descriptor.createCommandLine().exePath)

        settings.rocExecutablePath = "/latest/roc"
        TrustedProjects.setProjectTrusted(project, false)
        TrustedProjects.setProjectTrusted(project, true)
        settings.lspEnabled = false
        assertEquals(listOf("stop", "stop", "stop", "stop"), drainRequests())
    }

    fun testUntrustedPathSearchesOnlyPath() {
        TrustedProjects.setProjectTrusted(project, false)
        settings.rocExecutableDiscovery = RocExecutableDiscovery.PATH
        withControlledRocPath(Path.of(myFixture.tempDirFixture.tempDirPath, "empty-path"), testRootDisposable) { path ->
            assertEquals("roc not found on PATH", resolutionFailure { settings.resolveRocExecutable() })
            assertEquals(path.createExecutable().toString(), settings.resolveRocExecutable())
        }
    }

    fun testOldXmlWithAndWithoutFixedPathAndNewChoiceRoundTrip() {
        for ((option, choice) in listOf(
            "" to RocExecutableDiscovery.PATH,
            """<option name="rocExecutableDiscovery" value="PATH" />""" to RocExecutableDiscovery.PATH,
            """<option name="rocExecutableDiscovery" value="SETTINGS" />""" to RocExecutableDiscovery.SETTINGS,
        )) {
            for (path in listOf("", "/fixed/roc")) {
                val pathOption = if (path.isEmpty()) "" else """<option name="rocExecutablePath" value="/fixed/roc" />"""
                val old = XmlSerializer.deserialize(JDOMUtil.load("""
                    <project version="4"><component name="RocSettings">
                        $option
                        $pathOption
                    </component></project>
                """.trimIndent()).getChild("component"), RocSettingsState::class.java)
                settings.loadState(old)
                assertEquals(choice, settings.rocExecutableDiscovery)
                assertEquals(path, settings.rocExecutablePath)
                if (choice == RocExecutableDiscovery.PATH) assertEquals("/system/roc",
                    RocSettings(project, { error("Unexpected record read") }, { "/system/roc" })
                        .resolveRocExecutable(settings.snapshot()))
            }
        }
        settings.rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED
        val saved = XmlSerializer.serialize(settings.snapshot())
        assertEquals("DOWNLOADED", saved.getChildren("option")
            .single { it.getAttributeValue("name") == "rocExecutableDiscovery" }.getAttributeValue("value"))
        val restored = XmlSerializer.deserialize(saved, RocSettingsState::class.java)
        assertEquals(RocExecutableDiscovery.DOWNLOADED, restored.rocExecutableDiscovery)
    }

    fun testDownloadedRocUsesExecutableInUntrustedProject() {
        assumeTrue(SystemInfoRt.isUnix)
        TrustedProjects.setProjectTrusted(project, false)
        val executable = tempFile("downloaded")
        assertTrue(executable.setExecutable(true))
        assertEquals(executable.path, downloadedSettings { record(executable) }.resolveRocExecutable())
    }

    fun testDownloadedRocReportsNoRecord() {
        assertEquals("No downloaded Roc is installed.", resolutionFailure { downloadedSettings { null }.resolveRocExecutable() })
    }

    fun testDownloadedRocReportsReleaseFailure() {
        assertUnusable { throw RocReleaseFailure("Invalid record") }
    }

    fun testDownloadedRocReportsOtherReadError() {
        assertUnusable { throw IOException("Cannot read record") }
    }

    fun testDownloadedRocReportsNonExecutableRoc() {
        assumeTrue(SystemInfoRt.isUnix)
        val executable = tempFile("not-executable")
        assertFalse(executable.canExecute())
        assertUnusable { record(executable) }
    }

    fun testServerStartDoesNotFallBackToPath() {
        val help = RocHelpTestProbe(project, testRootDisposable)
        project.replaceService(RocSettings::class.java, downloadedSettings { null }, testRootDisposable)
        assertEquals("No downloaded Roc is installed.", resolutionFailure { RocServerDescriptor(project).startServerProcess() })
        help.finish()
        assertEquals("No downloaded Roc is installed.", help.notifications.single().content)
    }

    fun testServerUsesOneResolutionForVersionAndCommand() {
        assumeTrue(SystemInfoRt.isUnix)
        val replacement = tempFile("replacement")
        val executable = tempFile("roc").apply {
            writeText("""
                #!/bin/sh
                if [ "$1" = version ]; then
                    echo 'Roc compiler version 1.2.3'
                else
                    printf 'started' > "$0.started"
                fi
            """.trimIndent())
            assertTrue(setExecutable(true))
        }
        val started = File(executable.path + ".started")
        var resolutions = 0
        val chosen = RocSettings(
            project,
            downloadedRoc = { record(if (resolutions++ == 0) executable else replacement) },
            findOnPath = { error("The active record changed during server start") },
        )
        chosen.rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED
        project.replaceService(RocSettings::class.java, chosen, testRootDisposable)
        val descriptor = RocServerDescriptor(project)

        AppExecutorUtil.getAppExecutorService().submit {
            val handler = descriptor.startServerProcess()
            handler.startNotify()
            assertTrue(handler.waitFor(5_000))
        }.get()

        assertEquals(1, resolutions)
        assertEquals("1.2.3", descriptor.version)
        assertEquals("started", started.readText())
    }

    fun testSettingsChangeRestartsServerDuringVersionProbe() {
        settings.rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
        val old = executable("old roc")
        val new = executable("new roc")
        settings.rocExecutablePath = old.path
        drainRequests()
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val descriptor = RocServerDescriptor(project) {
            assertEquals(old.path, it)
            entered.countDown()
            assertTrue(release.await(10, SECONDS))
            "1.0"
        }
        val starting = AppExecutorUtil.getAppExecutorService().submit<String?> {
            resolutionFailure { descriptor.startServerProcess() }
        }
        try {
            assertTrue(entered.await(10, SECONDS))
            settings.rocExecutablePath = new.path
            assertEquals(listOf("restart"), drainRequests())
        } finally {
            release.countDown()
        }
        assertEquals("The Roc settings changed during server startup.", starting.get(10, SECONDS))
        assertEquals(new.path, RocServerDescriptor(project).createCommandLine().exePath)
    }

    fun testStartingSameDescriptorTwiceReadsNewExecutable() {
        assumeTrue(SystemInfoRt.isUnix)
        val versions = listOf("1.2.3", "4.5.6")
        val executables = versions.map { version ->
            tempFile("roc-$version").apply {
                writeText("""
                    #!/bin/sh
                    if [ "$1" = version ]; then
                        echo 'Roc compiler version $version'
                    else
                        printf '%s' '$version' > "$0.started"
                    fi
                """.trimIndent())
                assertTrue(setExecutable(true))
            }
        }
        var resolutions = 0
        project.replaceService(RocSettings::class.java, RocSettings(
            project,
            downloadedRoc = { record(executables[resolutions++]) },
            findOnPath = { error("Unexpected PATH lookup") },
        ).apply { rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED }, testRootDisposable)
        val descriptor = RocServerDescriptor(project)

        AppExecutorUtil.getAppExecutorService().submit {
            for (version in versions) {
                val handler = descriptor.startServerProcess()
                handler.startNotify()
                assertTrue(handler.waitFor(5_000))
                assertEquals(version, descriptor.version)
            }
        }.get()

        assertEquals(2, resolutions)
        assertEquals(versions, executables.map { File(it.path + ".started").readText() })
    }

    fun testDefaultInstallRestartDispatchReachesOpenProjects() {
        val otherPath = Files.createDirectory(Path.of(myFixture.tempDirFixture.tempDirPath, "other"))
        Files.createDirectory(otherPath.resolve(".idea"))
        val other = PlatformTestUtil.loadAndOpenProject(otherPath, testRootDisposable)
        val otherRequests = mutableListOf<String>()
        recordServerRequests(other) { otherRequests.add(it) }
        TrustedProjects.setProjectTrusted(other, true)
        other.service<RocSettings>().lspEnabled = true
        settings.lspEnabled = true
        drainRequests()
        otherRequests.clear()
        assertContainsElements(ProjectManager.getInstance().openProjects.toList(), project, other)

        RocInstallCommand.install(
            detectPlatform = { RocReleasePlatform.LINUX_X64 },
            newestRelease = { RocRelease("test", Instant.EPOCH, false, RocReleaseAsset("roc", "", null)) },
            installAttempt = { select ->
                val (release, _) = select()
                DownloadedRoc(release.tag, release.publishedAt, Path.of("roc"))
            },
            notify = { _, _ -> },
        )

        assertEquals(listOf("restart"), drainRequests())
        assertEquals(listOf("restart"), otherRequests)
    }

    fun testSettingsPageListsOnlyExplicitChoices() {
        val page = RocSettingsConfigurable(project, { error("Unexpected install") }, { error("Unexpected probe") })
        try {
            val buttons = UIUtil.findComponentsOfType(page.createComponent(), JRadioButton::class.java)
            assertEquals(listOf("Downloaded Roc", "PATH", "Fixed path"), buttons.map { it.text })
        } finally {
            page.disposeUIResources()
        }
    }

    private fun tempFile(name: String) = File(myFixture.tempDirFixture.tempDirPath, name).apply {
        writeText("")
    }

    private fun executable(name: String) = tempFile("$name.exe").apply { assertTrue(setExecutable(true)) }

    private fun record(executable: File) = DownloadedRoc("test", Instant.EPOCH, executable.toPath())

    private fun downloadedSettings(read: () -> DownloadedRoc?) =
        RocSettings(project, read, findOnPath = { error("Unexpected PATH lookup") }).apply {
            loadState(RocSettingsState().apply { rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED })
        }

    private fun resolutionFailure(action: () -> Unit) = runCatching(action).exceptionOrNull()?.message

    private fun assertUnusable(read: () -> DownloadedRoc?) {
        assertEquals("The downloaded Roc is missing or not usable.",
            resolutionFailure { downloadedSettings(read).resolveRocExecutable() })
    }

    fun testEachServerDescriptorReadsItsOwnVersion() {
        assumeTrue(SystemInfoRt.isUnix)
        settings.rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
        fun start(version: String): RocServerDescriptor {
            val file = File(myFixture.tempDirFixture.tempDirPath, "roc $version")
            file.writeText("#!/bin/sh\nif [ \"$1\" = version ]; then echo 'Roc compiler version $version'; fi\n")
            assertTrue(file.setExecutable(true))
            settings.rocExecutablePath = file.path
            return RocServerDescriptor(project).also { descriptor ->
                AppExecutorUtil.getAppExecutorService().submit {
                    descriptor.startServerProcess().startNotify()
                }.get()
            }
        }
        val old = start("1.2.3")
        val current = start("4.5.6")
        assertEquals("1.2.3", old.version)
        assertEquals("4.5.6", current.version)
    }

    private fun drainRequests(): List<String> {
        PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
        return requests.toList().also { requests.clear() }
    }

    private fun recordServerRequests(target: Project, recordRequest: (String) -> Unit) {
        target.replaceService(LspServerManager::class.java, object : LspServerManager {
            override fun getServersForProvider(providerClass: Class<out LspServerSupportProvider>) = emptyList<LspServer>()
            override fun ensureServerStarted(providerClass: Class<out LspServerSupportProvider>, descriptor: LspServerDescriptor) =
                error("Unexpected direct start")
            override fun startServersIfNeeded(providerClass: Class<out LspServerSupportProvider>) = record(providerClass, "start")
            override fun stopServers(providerClass: Class<out LspServerSupportProvider>) = record(providerClass, "stop")
            override fun stopAndRestartIfNeeded(providerClass: Class<out LspServerSupportProvider>) = record(providerClass, "restart")
            override fun addLspServerManagerListener(
                listener: LspServerManagerListener, parentDisposable: Disposable, sendEventsForExistingServers: Boolean,
            ) = Unit

            private fun record(provider: Class<out LspServerSupportProvider>, request: String) {
                assertEquals(RocLspServerSupportProvider::class.java, provider)
                recordRequest(request)
            }
        }, testRootDisposable)
    }
}
