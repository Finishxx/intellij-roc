package org.roc.community.roc.run

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.CommandLineState
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.OSProcessHandler
import com.intellij.execution.process.ProcessNotCreatedException
import com.intellij.execution.process.ProcessTerminatedListener
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.openapi.components.service
import com.intellij.openapi.util.text.StringUtil.escapeXmlEntities
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.util.execution.ParametersListUtil
import org.roc.community.roc.RocMessageBundle.message
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.settings.reportRocExecutableFailure
import org.roc.community.roc.util.RocFileUtil
import java.nio.file.Files
import java.nio.file.Path

internal class RocRunProfileState(environment: ExecutionEnvironment, private val configuration: RocRunConfiguration) :
    CommandLineState(environment) {

    private val project = configuration.project

    override fun startProcess(): OSProcessHandler {
        val commandLine = try {
            createCommandLine()
        } catch (failure: ExecutionException) {
            failure.cause?.let { reportRocExecutableFailure(project, it) }
            throw failure
        }
        requireRocRunTrust(project)
        val process = try {
            OSProcessHandler(commandLine)
        } catch (e: ExecutionException) {
            // The platform uses this message as notification content.
            val text = e.message ?: throw e
            val escaped = escapeXmlEntities(text)
            if (escaped == text) throw e
            if (e is ProcessNotCreatedException) {
                throw ProcessNotCreatedException(escaped, e.cause, e.commandLine)
            }
            throw ExecutionException(escaped, e)
        }
        return process.also { ProcessTerminatedListener.attach(it) }
    }

    internal fun createCommandLine(): GeneralCommandLine {
        requireRocRunTrust(project)
        val workingDirectory = configuration.resolveWorkingDirectory()
        if (!Files.isDirectory(workingDirectory)) {
            val directoryText = escapeXmlEntities(configuration.workingDirectory)
            throw ExecutionException(message("roc.run.error.working.directory", directoryText))
        }
        val file = configuration.resolveRocFile(workingDirectory)
        checkRocFile(file)
        val arguments = ParametersListUtil.parse(configuration.extraArguments, false, true)
        val executable = try {
            project.service<RocSettings>().resolveRocExecutable()
        } catch (e: IllegalStateException) {
            throw ExecutionException(message("roc.run.error.executable", escapeXmlEntities(e.message.orEmpty())), e)
        }

        return GeneralCommandLine(executable, configuration.command.argument, file.toString())
            .withWorkingDirectory(workingDirectory)
            .withParameters(arguments)
    }

    private fun checkRocFile(path: Path) {
        val value = configuration.filePath
        if (!Files.isRegularFile(path)) throw ExecutionException(message("roc.run.error.file", escapeXmlEntities(value)))
        val fileSystem = LocalFileSystem.getInstance()
        val file = fileSystem.findFileByNioFile(path) ?: fileSystem.refreshAndFindFileByNioFile(path)
        if (!RocFileUtil.isRocFile(file)) throw ExecutionException(message("roc.run.error.file.type", escapeXmlEntities(value)))
    }
}
