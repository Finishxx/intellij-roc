package org.roc.community.roc.settings

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.util.SystemInfoRt
import com.intellij.testFramework.replaceService
import com.intellij.util.EnvironmentUtil
import kotlinx.coroutines.CompletableDeferred
import org.roc.community.roc.install.RocInstaller
import java.nio.file.Files
import java.nio.file.Path

private const val WINDOWS_EXTENSION = ".exe"

internal fun withControlledRocPath(
    directory: Path,
    parent: Disposable? = null,
    run: (ControlledRocPath) -> Unit,
) {
    Files.createDirectory(directory)
    if (parent != null) {
        val installer = RocInstaller(directory.resolve("installs"), download = { _, _ -> error("Unexpected download") })
        ApplicationManager.getApplication().replaceService(RocInstaller::class.java, installer, parent)
    }
    val environment = EnvironmentUtil.getEnvironmentMap()
    val systemEnvironment = getenvBackingMap()
    val previousPathExt = systemEnvironment["PATHEXT"]
    try {
        EnvironmentUtil.setEnvironmentLoader(CompletableDeferred(environment + ("PATH" to directory.toString())))
        systemEnvironment["PATHEXT"] = WINDOWS_EXTENSION
        check(System.getenv("PATHEXT") == WINDOWS_EXTENSION)
        run(ControlledRocPath(directory))
    } finally {
        EnvironmentUtil.setEnvironmentLoader(CompletableDeferred(environment))
        if (previousPathExt == null) systemEnvironment.remove("PATHEXT")
        else systemEnvironment["PATHEXT"] = previousPathExt
    }
}

// IntelliJ reads PATHEXT with System.getenv(String), not through EnvironmentUtil.
@Suppress("UNCHECKED_CAST")
private fun getenvBackingMap(): MutableMap<String, String> {
    val (owner, fieldName) = if (SystemInfoRt.isWindows) {
        null to "theCaseInsensitiveEnvironment"
    } else {
        System.getenv() to "m"
    }
    val ownerClass = owner?.javaClass ?: Class.forName("java.lang.ProcessEnvironment")
    val field = ownerClass.getDeclaredField(fieldName)
    field.isAccessible = true
    return field.get(owner) as MutableMap<String, String>
}

internal class ControlledRocPath(private val directory: Path) {
    fun createExecutable(): Path {
        val name = if (SystemInfoRt.isWindows) "roc$WINDOWS_EXTENSION" else "roc"
        return Files.createFile(directory.resolve(name)).also {
            if (!Files.isExecutable(it)) check(it.toFile().setExecutable(true))
        }
    }
}
