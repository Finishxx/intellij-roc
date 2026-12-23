package org.roc.community.roc.settings

import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.openapi.components.PersistentStateComponentWithModificationTracker
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.intellij.util.messages.Topic
import org.roc.community.roc.RocMessageBundle.message
import org.roc.community.roc.install.DownloadedRoc
import org.roc.community.roc.install.RocInstaller
import org.roc.community.roc.lsp.scheduleRocServerUpdate
import java.nio.file.Files
import java.util.concurrent.CancellationException

@Service(Service.Level.PROJECT)
@State(name = "RocSettings", storages = [(Storage("roc.xml"))])
class RocSettings internal constructor(
    internal val project: Project,
    private val downloadedRoc: () -> DownloadedRoc?,
    private val findOnPath: () -> String?,
) : PersistentStateComponentWithModificationTracker<RocSettingsState> {

    constructor(project: Project) : this(
        project,
        { service<RocInstaller>().downloadedRoc() },
        { PathEnvironmentVariableUtil.findExecutableInPathOnAnyOS("roc")?.absolutePath },
    )

    private val currentState = RocSettingsState()
    private var hasLoadedState = false

    var lspEnabled: Boolean
        get() = synchronized(this) { currentState.lspEnabled }
        set(value) = update { lspEnabled = value }
    var rocExecutableDiscovery: RocExecutableDiscovery
        get() = synchronized(this) { currentState.rocExecutableDiscovery }
        set(value) = update { rocExecutableDiscovery = value }
    var rocExecutablePath: String?
        get() = synchronized(this) { currentState.rocExecutablePath }
        set(value) = update { rocExecutablePath = value }

    override fun getState(): RocSettingsState = snapshot()

    @Synchronized
    override fun getStateModificationCount(): Long = currentState.modificationCount

    @Synchronized
    internal fun snapshot(): RocSettingsState = RocSettingsState().also { it.copyFrom(currentState) }

    internal fun resolveRocExecutable(): String = resolveRocExecutable(snapshot())

    internal fun resolveRocExecutable(selection: RocSettingsState): String = when (selection.rocExecutableDiscovery) {
        RocExecutableDiscovery.DOWNLOADED ->
            (usableDownloadedRoc() ?: error(message("roc.executable.downloaded.missing"))).executable.toString()
        RocExecutableDiscovery.PATH -> findOnPath() ?: error("roc not found on PATH")
        RocExecutableDiscovery.SETTINGS -> {
            check(TrustedProjects.isProjectTrusted(project)) { message("roc.executable.fixed.untrusted") }
            selection.rocExecutablePath ?: error("Roc executable path is not configured")
        }
    }

    internal fun usableDownloadedRoc(): DownloadedRoc? = try {
        downloadedRoc()?.also {
            check(Files.isRegularFile(it.executable) && Files.isExecutable(it.executable))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.getInstance(RocSettings::class.java).debug("Could not use the downloaded Roc.", e)
        error(message("roc.executable.downloaded.unusable"))
    }

    override fun noStateLoaded() = loadState(RocSettingsState())

    override fun loadState(state: RocSettingsState) {
        val shouldRestart = synchronized(this) {
            val shouldRestart = hasLoadedState && state != currentState
            currentState.copyFrom(state)
            hasLoadedState = true
            shouldRestart
        }
        if (shouldRestart) settingsChanged()
    }

    internal fun update(change: RocSettingsState.() -> Unit) {
        synchronized(this) {
            val next = snapshot().apply(change)
            if (next == currentState) return
            currentState.copyFrom(next)
        }
        settingsChanged()
    }

    private fun settingsChanged() {
        scheduleRocServerUpdate(project)
        if (!project.isDisposed) project.messageBus.syncPublisher(CHANGED).run()
    }

    internal companion object {
        val CHANGED = Topic.create("Saved Roc settings changed", Runnable::class.java, Topic.BroadcastDirection.NONE)
    }
}
