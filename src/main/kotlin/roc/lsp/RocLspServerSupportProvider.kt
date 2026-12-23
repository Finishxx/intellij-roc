package org.roc.community.roc.lsp

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.OSProcessHandler
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspServer
import com.intellij.platform.lsp.api.LspServerSupportProvider
import com.intellij.platform.lsp.api.ProjectWideLspServerDescriptor
import com.intellij.platform.lsp.api.lsWidget.LspServerWidgetItem
import com.intellij.util.execution.ParametersListUtil
import org.roc.community.roc.settings.RocServerDebugFlag
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.util.RocFileUtil

class RocLspServerSupportProvider : LspServerSupportProvider {
    override fun fileOpened(
        project: Project,
        file: VirtualFile,
        serverStarter: LspServerSupportProvider.LspServerStarter
    ) {
        if (RocFileUtil.isRocFile(file) && canStartRocServer(project)) {
            serverStarter.ensureServerStarted(RocServerDescriptor(project))
        }
    }

    override fun createLspServerWidgetItem(
        lspServer: LspServer,
        currentFile: VirtualFile?
    ): LspServerWidgetItem = RocServerWidgetItem(lspServer, currentFile)
}

internal class RocServerDescriptor(project: Project) : ProjectWideLspServerDescriptor(project, "Roc") {
    override val lspCustomization = RocLspCustomization

    private val settings: RocSettings
        get() = project.service<RocSettings>()

    @Volatile
    internal var version: String? = null
        private set
    private var probedExecutable: String? = null

    override fun isSupportedFile(file: VirtualFile): Boolean = RocFileUtil.isRocFile(file)

    override fun getLanguageId(file: VirtualFile): String =
        if (isSupportedFile(file)) "roc" else super.getLanguageId(file)

    override fun startServerProcess(): OSProcessHandler {
        checkCanStart()
        val executable = settings.resolveRocExecutable()
        probedExecutable = executable
        version = readRocVersion(executable)
        checkCanStart()
        return super.startServerProcess()
    }

    private fun checkCanStart() {
        if (!canStartRocServer(project)) {
            throw ExecutionException("The Roc language server is disabled or the project is not trusted.")
        }
    }

    override fun createCommandLine(): GeneralCommandLine {
        val selection = settings.snapshot()
        val executable = settings.resolveRocExecutable(selection)
        if (executable != probedExecutable) version = null
        val args = ParametersListUtil.parse(selection.serverArguments, false, true)
        val flags = RocServerDebugFlag.entries.map { it.argument }.filter { it in selection.serverDebugFlags }
        return GeneralCommandLine(listOf(executable) + args + flags)
    }
}