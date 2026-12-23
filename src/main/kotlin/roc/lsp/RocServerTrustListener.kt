package org.roc.community.roc.lsp

import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.ide.trustedProjects.TrustedProjectsListener
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.platform.lsp.api.LspServerManager
import org.roc.community.roc.settings.RocSettings

internal class RocServerTrustListener : TrustedProjectsListener {
    override fun onProjectTrusted(project: Project) = scheduleRocServerUpdate(project)

    override fun onProjectUntrusted(project: Project) = scheduleRocServerUpdate(project, restart = false)
}

internal fun canStartRocServer(project: Project): Boolean =
    TrustedProjects.isProjectTrusted(project) && project.service<RocSettings>().lspEnabled

internal fun scheduleRocServerUpdate(project: Project, restart: Boolean = true) {
    if (project.isDefault || project.isDisposed) return
    ApplicationManager.getApplication().invokeLater {
        if (project.isDisposed) return@invokeLater
        val manager = LspServerManager.getInstance(project)
        val provider = RocLspServerSupportProvider::class.java
        when {
            !canStartRocServer(project) -> manager.stopServers(provider)
            restart -> manager.stopAndRestartIfNeeded(provider)
            else -> manager.startServersIfNeeded(provider)
        }
    }
}
