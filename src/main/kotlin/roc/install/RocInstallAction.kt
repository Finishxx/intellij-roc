package org.roc.community.roc.install

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction

internal class RocInstallAction : DumbAwareAction() {
    override fun actionPerformed(event: AnActionEvent) = RocInstallCommand.queue()
}
