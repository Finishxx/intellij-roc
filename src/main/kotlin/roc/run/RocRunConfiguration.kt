package org.roc.community.roc.run

import com.intellij.execution.ExecutionException
import com.intellij.execution.Executor
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.LocatableConfigurationBase
import com.intellij.execution.configurations.LocatableRunConfigurationOptions
import com.intellij.execution.configurations.RuntimeConfigurationError
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.openapi.project.Project
import com.intellij.util.PathUtil
import org.jdom.Element
import org.roc.community.roc.RocMessageBundle.message

internal enum class RocCommand(val argument: String) {
    RUN("run"),
    TEST("test"),
    CHECK("check"),
    BUILD("build");

    override fun toString() = argument
}

internal class RocRunOptions : LocatableRunConfigurationOptions() {
    var command by enum(RocCommand.RUN)
    var filePath by string()
    var extraArguments by string()
    var workingDirectory by string()
}

internal class RocRunConfiguration(project: Project, factory: ConfigurationFactory) :
    LocatableConfigurationBase<Element>(project, factory, message("roc.run.type.name")) {

    override fun getOptions() = super.getOptions() as RocRunOptions

    var command: RocCommand
        get() = options.command
        set(value) { options.command = value }

    var filePath: String
        get() = options.filePath.orEmpty()
        set(value) { options.filePath = value }

    var extraArguments: String
        get() = options.extraArguments.orEmpty()
        set(value) { options.extraArguments = value }

    var workingDirectory: String
        get() = options.workingDirectory.orEmpty()
        set(value) { options.workingDirectory = value }

    override fun getConfigurationEditor() = RocRunSettingsEditor(project)

    override fun suggestedName() =
        message("roc.run.configuration.name", command.argument, PathUtil.getFileName(filePath))

    override fun checkConfiguration() {
        if (!TrustedProjects.isProjectTrusted(project)) {
            throw RuntimeConfigurationError(message("roc.run.error.untrusted"))
        }
    }

    override fun getState(executor: Executor, environment: ExecutionEnvironment): RocRunProfileState {
        requireRocRunTrust(project)
        return RocRunProfileState(environment, this)
    }
}

internal fun requireRocRunTrust(project: Project) {
    if (!TrustedProjects.isProjectTrusted(project)) {
        throw ExecutionException(message("roc.run.error.untrusted"))
    }
}
