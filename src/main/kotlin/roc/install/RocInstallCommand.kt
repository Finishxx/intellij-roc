package org.roc.community.roc.install

import com.intellij.notification.Notification
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.util.text.StringUtil
import com.intellij.util.messages.Topic
import org.roc.community.roc.RocMessageBundle
import org.roc.community.roc.lsp.scheduleRocServerUpdate
import org.roc.community.roc.settings.RocExecutableDiscovery.DOWNLOADED
import org.roc.community.roc.settings.RocSettings
import java.util.concurrent.CancellationException

internal object RocInstallCommand {
    private val logger = Logger.getInstance(RocInstallCommand::class.java)

    data class NotificationRequest(val settings: RocSettings, val executableRevision: Long)

    fun interface Listener {
        fun finished(request: Any?, succeeded: Boolean)
    }

    val FINISHED = Topic.create("Roc install finished", Listener::class.java, Topic.BroadcastDirection.NONE)

    fun queue(request: Any? = null) {
        val title = RocMessageBundle.message("action.Roc.InstallOrUpdate.text")
        object : Task.Backgroundable(null, title, true) {
            @Volatile private var started = false

            override fun run(indicator: ProgressIndicator) {
                started = true
                indicator.isIndeterminate = true
                install(indicator = indicator, request = request)
            }

            override fun onFinished() {
                if (!started) publishFinished(request, false)
            }
        }.queue()
    }

    internal fun install(
        detectPlatform: () -> RocReleasePlatform = { RocReleasePlatform.detect() },
        newestRelease: (RocReleasePlatform) -> RocRelease = { RocReleaseClient().newestRelease(it) },
        installAttempt: (() -> Pair<RocRelease, RocReleasePlatform>) -> DownloadedRoc = { selectRelease ->
            service<RocInstaller>().install(selectRelease)
        },
        openProjects: () -> Array<Project> = { ProjectManager.getInstance().openProjects },
        restart: (Project) -> Unit = { scheduleRocServerUpdate(it) },
        notify: (Notification, Project?) -> Unit = Notification::notify,
        indicator: ProgressIndicator? = ProgressManager.getInstance().progressIndicator,
        request: Any? = null,
    ) {
        val recovery = request as? NotificationRequest
        var succeeded = false
        val installed = try {
            installAttempt {
                checkCanceled(indicator)
                val platform = detectPlatform()
                newestRelease(platform) to platform
            }.also { succeeded = true }
        } catch (failure: CancellationException) {
            throw failure
        } catch (failure: Throwable) {
            try {
                report(indicator, notify) {
                    notification(
                        RocMessageBundle.message("roc.install.failed"),
                        StringUtil.escapeXmlEntities(failure.message ?: failure.javaClass.simpleName),
                        NotificationType.ERROR,
                    )
                }
            } finally {
                if (failure is Error) logger.error("Roc install failed.", failure)
            }
            return
        } finally {
            try {
                if (succeeded && recovery != null) {
                    recovery.settings.update(recovery.executableRevision) {
                        if (indicator?.isCanceled != true) rocExecutableDiscovery = DOWNLOADED
                    }
                }
            } catch (failure: Exception) {
                logger.warn("Could not save Downloaded Roc as the project choice.", failure)
            } finally {
                publishFinished(request, succeeded)
            }
        }

        for (project in openProjects()) {
            try {
                if (!project.isDisposed) restart(project)
            } catch (failure: Throwable) {
                logger.warn("Could not request a Roc server restart.", failure)
            }
        }
        fun success(usesDownload: Boolean): Notification = notification(
            RocMessageBundle.message("roc.install.succeeded"),
            RocMessageBundle.message(
                if (usesDownload) "roc.install.succeeded.project" else "roc.install.succeeded.tag",
                StringUtil.escapeXmlEntities(installed.tag),
            ),
            NotificationType.INFORMATION,
        )
        if (recovery == null) {
            report(indicator, notify) { success(false) }
        } else {
            val app = ApplicationManager.getApplication()
            val show = Runnable {
                if (indicator?.isCanceled == true) return@Runnable
                val settings = recovery.settings
                synchronized(settings) {
                    val target = settings.project.takeIf { !it.isDisposed && it.isOpen }
                    notify(success(target != null && settings.rocExecutableDiscovery == DOWNLOADED), target)
                }
            }
            if (app.isDispatchThread && ModalityState.current() == ModalityState.nonModal()) show.run()
            else app.invokeLater(show, ModalityState.nonModal())
        }
    }

    private fun publishFinished(request: Any?, succeeded: Boolean) {
        ApplicationManager.getApplication().messageBus.syncPublisher(FINISHED).finished(request, succeeded)
    }

    private inline fun report(
        indicator: ProgressIndicator?,
        notify: (Notification, Project?) -> Unit,
        create: () -> Notification,
    ) {
        checkCanceled(indicator)
        val notification = create()
        checkCanceled(indicator)
        notify(notification, null)
    }

    private fun checkCanceled(indicator: ProgressIndicator?) {
        if (indicator?.isCanceled == true) throw ProcessCanceledException()
    }

    private fun notification(title: String, content: String, type: NotificationType): Notification =
        NotificationGroupManager.getInstance().getNotificationGroup("Roc Installation")
            .createNotification(title, content, type)
}
