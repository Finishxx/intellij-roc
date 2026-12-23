package org.roc.community.roc.settings

import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.ide.trustedProjects.TrustedProjectsListener
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Disposer
import org.roc.community.roc.RocMessageBundle.message
import org.roc.community.roc.install.RocInstallCommand
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicLong
import javax.swing.JLabel

internal class RocSettingsInfo(
    private val settings: RocSettings,
    lifetime: Disposable,
    private val executor: Executor,
    private val readVersion: (String) -> String?,
    savedExecutableChanged: () -> Unit,
    selectDownloaded: () -> Unit,
) {
    val inUse = plainLabel()
    val downloaded = plainLabel()

    private val app = ApplicationManager.getApplication()
    private val generation = AtomicLong()
    @Volatile private var closed = false
    private var choiceRevision = 0L
    private val installs = mutableMapOf<Any, Long>()

    init {
        Disposer.register(lifetime, Disposable { closed = true })
        settings.project.messageBus.connect(lifetime).subscribe(RocSettings.CHANGED, Runnable {
            onUi(savedExecutableChanged)
            refresh()
        })
        val connection = app.messageBus.connect(lifetime)
        connection.subscribe(TrustedProjectsListener.TOPIC, object : TrustedProjectsListener {
            override fun onProjectTrusted(project: Project) {
                if (project == settings.project) refresh()
            }

            override fun onProjectUntrusted(project: Project) = onProjectTrusted(project)
        })
        connection.subscribe(RocInstallCommand.FINISHED, RocInstallCommand.Listener { request, succeeded ->
            refresh()
            if (request != null) onUi {
                val revision = installs.remove(request)
                if (succeeded && revision == choiceRevision) selectDownloaded()
            }
        })
        inUse.text = message("settings.roc.in.use.waiting")
        refresh()
    }

    fun choiceChanged() {
        choiceRevision++
    }

    fun startInstall(queue: (Any) -> Unit) {
        val request = Any()
        installs[request] = choiceRevision
        queue(request)
    }

    fun refresh() {
        val check = generation.incrementAndGet()
        onUi {
            if (check != generation.get()) return@onUi
            inUse.text = message("settings.roc.in.use.waiting")
            executor.execute {
                if (!isCurrent(check)) return@execute
                val release = display {
                    settings.usableDownloadedRoc()?.let { message("settings.roc.downloaded.release", it.tag, it.publishedAt) }
                        ?: message("roc.executable.downloaded.missing")
                }
                onUi { if (isCurrent(check)) downloaded.text = release }
                val selection = settings.snapshot()
                val trusted = TrustedProjects.isProjectTrusted(settings.project)
                val result = display {
                    val path = settings.resolveRocExecutable(selection)
                    if (!isCurrent(check)) return@execute
                    val version = readVersion(path) ?: message("settings.roc.in.use.unknown")
                    message("settings.roc.in.use.result", selection.rocExecutableDiscovery.label, path, version)
                }
                onUi {
                    if (isCurrent(check) && settings.snapshot() == selection &&
                        TrustedProjects.isProjectTrusted(settings.project) == trusted
                    ) {
                        inUse.text = result
                    }
                }
            }
        }
    }

    private fun isCurrent(check: Long) = !closed && !settings.project.isDisposed && check == generation.get()

    private fun onUi(action: () -> Unit) {
        app.invokeLater({ if (!closed && !settings.project.isDisposed) action() }, ModalityState.any())
    }

    private inline fun display(read: () -> String): String = try {
        read()
    } catch (e: IllegalStateException) {
        e.message.orEmpty()
    }

    private fun plainLabel() = JLabel().apply { putClientProperty("html.disable", true) }
}
