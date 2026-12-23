package org.roc.community.roc.run

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.CommandLineState
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.OSProcessHandler
import com.intellij.execution.process.ProcessTerminatedListener
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.openapi.components.service
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.util.execution.ParametersListUtil
import org.roc.community.roc.RocMessageBundle.message
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.util.RocFileUtil
import java.nio.file.Files
import java.nio.file.Path

internal class RocRunProfileState(environment: ExecutionEnvironment, private val configuration: RocRunConfiguration) :
    CommandLineState(environment) {

    private val project = configuration.project

    override fun startProcess(): OSProcessHandler {
        val commandLine = createCommandLine()
        requireRocRunTrust(project)
        return OSProcessHandler(commandLine).also { ProcessTerminatedListener.attach(it) }
    }

    internal fun createCommandLine(): GeneralCommandLine {
        requireRocRunTrust(project)
        val workingDirectory = configuration.resolveWorkingDirectory()
        if (!Files.isDirectory(workingDirectory)) {
            throw ExecutionException(message("roc.run.error.working.directory", configuration.workingDirectory))
        }
        val file = configuration.resolveRocFile(workingDirectory)
        checkRocFile(file)
        val executable = try {
            project.service<RocSettings>().resolveRocExecutable()
        } catch (e: IllegalStateException) {
            throw ExecutionException(message("roc.run.error.executable", e.message.orEmpty()), e)
        }

        return GeneralCommandLine(executable, configuration.command.argument, file.toString())
            .withWorkingDirectory(workingDirectory)
            .withParameters(ParametersListUtil.parse(configuration.extraArguments, false, true))
    }

    private fun checkRocFile(path: Path) {
        val value = configuration.filePath
        if (!Files.isRegularFile(path)) throw ExecutionException(message("roc.run.error.file", value))
        val fileSystem = LocalFileSystem.getInstance()
        val file = fileSystem.findFileByNioFile(path) ?: fileSystem.refreshAndFindFileByNioFile(path)
        if (!RocFileUtil.isRocFile(file)) throw ExecutionException(message("roc.run.error.file.type", value))
    }
}
