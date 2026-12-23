package org.roc.community.roc.run

import com.intellij.execution.ExecutionException
import com.intellij.openapi.util.text.StringUtil.escapeXmlEntities
import org.roc.community.roc.RocMessageBundle.message
import java.nio.file.InvalidPathException
import java.nio.file.Path

internal fun RocRunConfiguration.resolveWorkingDirectory(): Path {
    val value = workingDirectory
    if (value.isBlank()) throw ExecutionException(message("roc.run.error.working.directory.empty"))
    val error = message("roc.run.error.working.directory", escapeXmlEntities(value))
    val path = parsePath(value, error)
    val directory = if (path.isAbsolute) path else project.basePath?.let { Path.of(it).resolve(path) }
    return directory?.toAbsolutePath()?.normalize() ?: throw ExecutionException(error)
}

internal fun RocRunConfiguration.resolveRocFile(directory: Path = resolveWorkingDirectory()): Path {
    val value = filePath
    if (value.isBlank()) throw ExecutionException(message("roc.run.error.file.empty"))
    val path = parsePath(value, message("roc.run.error.file", escapeXmlEntities(value)))
    return directory.resolve(path).toAbsolutePath().normalize()
}

private fun parsePath(value: String, error: String): Path = try {
    Path.of(value)
} catch (e: InvalidPathException) {
    throw ExecutionException(error, e)
}
