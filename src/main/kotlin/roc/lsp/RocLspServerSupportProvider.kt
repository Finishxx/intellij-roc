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
import org.roc.community.roc.settings.reportRocExecutableFailure
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.settings.RocSettingsState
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

internal class RocServerDescriptor(
    project: Project,
    private val readVersion: (String) -> String?,
) : ProjectWideLspServerDescriptor(project, "Roc") {
    constructor(project: Project) : this(project, ::readRocVersion)

    override val lspCustomization = RocLspCustomization

    private val settings: RocSettings
        get() = project.service<RocSettings>()

    @Volatile
    internal var version: String? = null
        private set
    // The platform calls createCommandLine on the same thread when it starts the process.
    private val startingCommand = ThreadLocal<GeneralCommandLine>()

    override fun isSupportedFile(file: VirtualFile): Boolean = RocFileUtil.isRocFile(file)

    override fun getLanguageId(file: VirtualFile): String =
        if (isSupportedFile(file)) "roc" else super.getLanguageId(file)

    override fun startServerProcess(): OSProcessHandler {
        checkCanStart()
        val selection = settings.snapshot()
        val command = try {
            createCommandLine(selection)
        } catch (failure: IllegalStateException) {
            if (canStartRocServer(project)) reportRocExecutableFailure(project, failure)
            throw failure
        }
        checkCurrent(selection)
        version = readVersion(command.exePath)
        checkCurrent(selection)
        startingCommand.set(command)
        try {
            return super.startServerProcess()
        } finally {
            startingCommand.remove()
        }
    }

    private fun checkCanStart() {
        if (!canStartRocServer(project)) {
            throw ExecutionException("The Roc language server is disabled or the project is not trusted.")
        }
    }

    private fun checkCurrent(selection: RocSettingsState) {
        checkCanStart()
        if (settings.snapshot() != selection) throw ExecutionException("The Roc settings changed during server startup.")
    }

    override fun createCommandLine(): GeneralCommandLine =
        startingCommand.get() ?: createCommandLine(settings.snapshot())

    private fun createCommandLine(selection: RocSettingsState): GeneralCommandLine {
        val args = ParametersListUtil.parse(selection.serverArguments, false, true)
        val flags = RocServerDebugFlag.entries.map { it.argument }.filter { it in selection.serverDebugFlags }
        return GeneralCommandLine(listOf(settings.resolveRocExecutable(selection)) + args + flags)
    }
}