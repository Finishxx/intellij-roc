package org.roc.community.roc.settings

import com.intellij.ide.BrowserUtil
import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.notification.Notification
import com.intellij.notification.NotificationAction.create
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.text.StringUtil.escapeXmlEntities
import org.roc.community.roc.RocMessageBundle.message
import org.roc.community.roc.install.RocInstallCommand

internal fun reportRocExecutableFailure(project: Project, failure: Throwable) {
    if (failure.needsExecutableHelp() && !project.isDisposed && project.isOpen) {
        project.service<RocExecutableNotification>().report()
    }
}

private fun Throwable.needsExecutableHelp() = this is RocNotFound || this is RocInvalidFixedPath

@Service(Service.Level.PROJECT)
internal class RocExecutableNotification(
    private val project: Project,
    private val headless: Boolean,
    private val notify: (Notification) -> Unit = { it.notify(project) },
    private val chooseFile: () -> String? = {
        FileChooser.chooseFile(FileChooserDescriptorFactory.singleFile(), project, null)?.path
    },
    private val install: (RocInstallCommand.NotificationRequest) -> Unit = RocInstallCommand::queue,
    private val browse: (String) -> Unit = BrowserUtil::browse,
) {
    constructor(project: Project) : this(project, ApplicationManager.getApplication().isHeadlessEnvironment)

    private val app = ApplicationManager.getApplication()
    private val settings get() = project.service<RocSettings>()
    private var displayedRevision: Long? = null

    fun report() {
        if (headless || !isOpen()) return
        app.invokeLater(::checkAndShow, ModalityState.nonModal(), { !isOpen() })
    }

    private fun checkAndShow() {
        val settings = settings
        val (revision, selection) = synchronized(settings) {
            if (displayedRevision == settings.revision) return
            settings.revision to settings.snapshot()
        }
        val trusted = TrustedProjects.isProjectTrusted(project)
        val reason = try {
            settings.resolveRocExecutable(selection)
            null
        } catch (e: RocExecutableFailure) {
            e.takeIf { it.needsExecutableHelp() }?.message
        }
        synchronized(settings) {
            if (!isOpen() || displayedRevision == settings.revision) return
            if (revision != settings.revision || trusted != TrustedProjects.isProjectTrusted(project)) {
                report()
            } else if (reason != null) {
                displayedRevision = revision
                notify(notification(reason))
            }
        }
    }

    private fun notification(reason: String): Notification =
        NotificationGroupManager.getInstance().getNotificationGroup("Roc Installation")
            .createNotification(
                message("roc.executable.help.title"),
                escapeXmlEntities(reason),
                NotificationType.WARNING,
            )
            .addAction(action("roc.executable.help.download") { offer ->
                val settings = settings
                install(RocInstallCommand.NotificationRequest(settings, settings.executableRevision))
                offer.expire()
            })
            .addAction(action("roc.executable.help.select") { offer ->
                val path = chooseFile()
                if (path != null && isOpen()) {
                    settings.update {
                        rocExecutablePath = path
                        rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
                    }
                    offer.expire()
                }
            })
            .addAction(action("roc.executable.help.instructions") { browse("https://www.roc-lang.org/install") })

    private fun action(key: String, run: (Notification) -> Unit) = create(message(key)) { _, offer ->
        if (isOpen()) run(offer)
    }

    private fun isOpen() = !project.isDisposed && project.isOpen
}
