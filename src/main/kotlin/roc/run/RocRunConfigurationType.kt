package org.roc.community.roc.run

import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.ConfigurationTypeBase
import com.intellij.openapi.project.Project
import org.roc.community.roc.RocIcons
import org.roc.community.roc.RocMessageBundle.message

internal class RocRunConfigurationType : ConfigurationTypeBase(
    "Roc",
    message("roc.run.type.name"),
    message("roc.run.type.description"),
    RocIcons.RocIcon,
) {
    init {
        addFactory(RocRunConfigurationFactory(this))
    }
}

private class RocRunConfigurationFactory(type: RocRunConfigurationType) : ConfigurationFactory(type) {
    override fun getId() = "Roc"

    override fun getOptionsClass() = RocRunOptions::class.java

    override fun createTemplateConfiguration(project: Project) =
        RocRunConfiguration(project, this).apply {
            filePath = "main.roc"
            workingDirectory = project.basePath.orEmpty()
        }
}
