package org.roc.community.roc.run

import com.intellij.execution.ProgramRunnerUtil
import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction

internal class RocTestFileAction : DumbAwareAction() {
    private val producer = RocTestConfigurationProducer()

    override fun getActionUpdateThread() = ActionUpdateThread.BGT

    override fun update(event: AnActionEvent) {
        event.presentation.isEnabledAndVisible =
            event.project != null && producer.rocFile(ConfigurationContext.getFromEvent(event)) != null
    }

    override fun actionPerformed(event: AnActionEvent) {
        val context = ConfigurationContext.getFromEvent(event)
        val settings = producer.findOrCreateConfigurationFromContext(context)?.configurationSettings ?: return
        val runManager = context.runManager
        if (!runManager.hasSettings(settings)) {
            runManager.setTemporaryConfiguration(settings)
        } else if (runManager.shouldSetRunConfigurationFromContext()) {
            runManager.selectedConfiguration = settings
        }
        ProgramRunnerUtil.executeConfiguration(settings, DefaultRunExecutor.getRunExecutorInstance())
    }
}
