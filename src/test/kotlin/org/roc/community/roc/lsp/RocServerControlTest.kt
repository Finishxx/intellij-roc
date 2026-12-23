package org.roc.community.roc.lsp

import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.openapi.Disposable
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.service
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
import com.intellij.util.xmlb.XmlSerializer
import org.junit.Assume.assumeTrue
import org.junit.runner.RunWith
import org.roc.community.roc.RocFileType
import org.roc.community.roc.settings.RocExecutableDiscovery
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.settings.RocSettingsState
import java.io.File

@RunWith(JUnit38AssumeSupportRunner::class)
class RocServerControlTest : BasePlatformTestCase() {
    private val settings get() = project.service<RocSettings>()
    private val requests = mutableListOf<String>()

    override fun createTempDirTestFixture() = TempDirTestFixtureImpl()

    override fun setUp() {
        super.setUp()
        project.replaceService(LspServerManager::class.java, object : LspServerManager {
            override fun getServersForProvider(providerClass: Class<out LspServerSupportProvider>) = emptyList<LspServer>()
            override fun ensureServerStarted(providerClass: Class<out LspServerSupportProvider>, descriptor: LspServerDescriptor) =
                error("Unexpected direct start")
            override fun startServersIfNeeded(providerClass: Class<out LspServerSupportProvider>) = record(providerClass, "start")
            override fun stopServers(providerClass: Class<out LspServerSupportProvider>) = record(providerClass, "stop")
            override fun stopAndRestartIfNeeded(providerClass: Class<out LspServerSupportProvider>) = record(providerClass, "restart")
            override fun addLspServerManagerListener(
                listener: LspServerManagerListener, parentDisposable: Disposable, sendEventsForExistingServers: Boolean,
            ) = Unit
        }, testRootDisposable)
        val originalSettings = settings.snapshot()
        val originallyTrusted = TrustedProjects.isProjectTrusted(project)
        disposeOnTearDown(Disposable {
            settings.loadState(originalSettings)
            TrustedProjects.setProjectTrusted(project, originallyTrusted)
            drainRequests()
        })
        TrustedProjects.setProjectTrusted(project, true)
        drainRequests()
    }

    fun testOldSettingsAndCommandArguments() {
        val old = XmlSerializer.deserialize(JDOMUtil.load("""
            <component name="RocSettings">
                <option name="lspEnabled" value="false" />
                <option name="rocExecutableDiscovery" value="SETTINGS" />
                <option name="rocExecutablePath" value="/fixed path/roc" />
            </component>
        """.trimIndent()), RocSettingsState::class.java)
        settings.loadState(old)
        val descriptor = RocServerDescriptor(project)
        assertFalse(settings.lspEnabled)
        assertEmpty(old.serverDebugFlags)
        assertEquals(listOf("/fixed path/roc", "experimental-lsp"), descriptor.createCommandLine().getCommandLineList(null))

        settings.update {
            serverArguments = """experimental-lsp --example "two words" 'three words'"""
            serverDebugFlags.addAll(listOf("--debug-server", "--debug-transport", "--debug-build", "--debug-syntax"))
        }
        val restored = XmlSerializer.deserialize(XmlSerializer.serialize(settings.snapshot()), RocSettingsState::class.java)
        settings.loadState(restored)
        assertEquals(
            listOf("/fixed path/roc", "experimental-lsp", "--example", "two words", "three words",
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
        val fromPath = PathEnvironmentVariableUtil.findExecutableInPathOnAnyOS("roc")
        if (fromPath == null) {
            assertEquals("roc not found on PATH", runCatching { settings.resolveRocExecutable() }.exceptionOrNull()?.message)
        } else {
            assertEquals(fromPath.absolutePath, settings.resolveRocExecutable())
        }
        settings.rocExecutablePath = "/new/roc"
        assertEquals(listOf("stop", "stop"), drainRequests())
        TrustedProjects.setProjectTrusted(project, true)
        assertEquals(listOf("restart"), drainRequests())
        provider.fileOpened(project, file, starter)
        assertTrue(requested)
        assertEquals("/new/roc", descriptor.createCommandLine().exePath)

        settings.rocExecutablePath = "/latest/roc"
        TrustedProjects.setProjectTrusted(project, false)
        TrustedProjects.setProjectTrusted(project, true)
        settings.lspEnabled = false
        assertEquals(listOf("stop", "stop", "stop", "stop"), drainRequests())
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

    private fun record(provider: Class<out LspServerSupportProvider>, request: String) {
        assertEquals(RocLspServerSupportProvider::class.java, provider)
        requests.add(request)
    }
}
