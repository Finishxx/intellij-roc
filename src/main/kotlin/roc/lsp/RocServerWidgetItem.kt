package org.roc.community.roc.lsp

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspServer
import com.intellij.platform.lsp.api.lsWidget.LspServerWidgetItem
import com.intellij.util.concurrency.annotations.RequiresBackgroundThread
import org.roc.community.roc.RocIcons
import org.roc.community.roc.settings.RocSettingsConfigurable

internal class RocServerWidgetItem(server: LspServer, file: VirtualFile?) :
    LspServerWidgetItem(server, file, RocIcons.RocIcon, RocSettingsConfigurable::class.java) {
    override val versionPostfix: String
        get() = (lspServer.descriptor as RocServerDescriptor).version?.let { " $it" } ?: super.versionPostfix
}

private val logger = Logger.getInstance(RocServerWidgetItem::class.java)

@RequiresBackgroundThread
internal fun readRocVersion(executable: String): String? {
    try {
        val command = GeneralCommandLine(executable, "version").withCharset(Charsets.UTF_8)
        val output = CapturingProcessHandler(command).runProcess(2_000)
        val version = output.stdout.lineSequence().first().trim().removePrefix("Roc compiler version ")
        if (!output.isTimeout && output.exitCode == 0 && version.isNotBlank()) return version
        logger.warn("Roc did not return a version. Timeout: ${output.isTimeout}. Exit code: ${output.exitCode}.")
    } catch (e: ExecutionException) {
        logger.warn("Could not run roc version.", e)
    }
    return null
}
