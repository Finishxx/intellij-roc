package org.roc.community.roc.settings

import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.openapi.Disposable
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.impl.TempDirTestFixtureImpl
import com.intellij.testFramework.replaceService
import com.intellij.util.SystemProperties
import org.junit.Assert.assertThrows as expectThrows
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
