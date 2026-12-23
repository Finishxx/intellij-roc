package org.roc.community.roc.install

import com.intellij.notification.Notification
import com.intellij.notification.NotificationAction.createSimpleExpiring
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.application.EDT
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.application.asContextElement
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.util.text.StringUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.roc.community.roc.RocMessageBundle.message
import org.roc.community.roc.settings.RocUpdateSettings
import java.time.Duration
import java.time.Instant
import java.util.concurrent.CancellationException

internal class RocUpdateActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        service<RocUpdateCheck>().start()
    }
}

@Service(Service.Level.APP)
internal class RocUpdateCheck(
    private val scope: CoroutineScope,
    private val settings: RocUpdateSettings,
    private val readRecord: () -> DownloadedRoc? = { service<RocInstaller>().downloadedRoc() },
    private val now: () -> Instant = Instant::now,
    private val newest: () -> RocRelease = { RocReleaseClient().newestRelease(RocReleasePlatform.detect()) },
    private val saveCheckTime: (Instant) -> Unit = settings::saveCheckTime,
    private val notify: (Notification) -> Unit = { it.notify(null) },
    private val queueInstall: () -> Unit = { RocInstallCommand.queue() },
    private val warn: (String, Exception) -> Unit = { text, error ->
        Logger.getInstance(RocUpdateCheck::class.java).warn(text, error)
    },
) {
    constructor(scope: CoroutineScope) : this(scope, service<RocUpdateSettings>())

    fun start() {
        scope.launch(Dispatchers.IO) { check() }
    }

    internal suspend fun check() {
        logFailure("Could not check for Roc updates.") {
            synchronized(settings) {
                val (enabled, lastCheck) = settings.snapshot()
                if (!enabled || usableDownloadedRoc(readRecord) == null) return
                val time = now()
                if (lastCheck != null && lastCheck <= time && Duration.between(lastCheck, time) < WEEK) return
                saveCheckTime(time)
            }
            val release = newest()
            withContext(Dispatchers.EDT + ModalityState.nonModal().asContextElement()) {
                synchronized(settings) {
                    if (!settings.enabled) return@withContext
                    val active = usableDownloadedRoc(readRecord) ?: return@withContext
                    if (active.tag != release.tag) notify(offer(release.tag))
                }
            }
        }
    }

    private fun offer(tag: String): Notification =
        group().createNotification(
            message("roc.update.available"),
            message("roc.update.available.tag", StringUtil.escapeXmlEntities(tag)),
            NotificationType.INFORMATION,
        )
            .addAction(createSimpleExpiring(message("roc.update.now"), queueInstall))
            .addAction(createSimpleExpiring(message("roc.update.later")) {})
            .addAction(createSimpleExpiring(message("roc.update.disable")) {
                logFailure("Could not turn off Roc update checks.", onFailure = {
                    notify(group().createNotification(message("roc.update.save.failed"), NotificationType.ERROR))
                }) { settings.enabled = false }
            })

    private fun group() = NotificationGroupManager.getInstance().getNotificationGroup("Roc Installation")

    private inline fun logFailure(text: String, onFailure: () -> Unit = {}, run: () -> Unit) {
        try {
            run()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            warn(text, e)
            onFailure()
        }
    }

    private companion object {
        val WEEK: Duration = Duration.ofDays(7)
    }
}
