package org.roc.community.roc.settings

import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.openapi.components.PersistentStateComponentWithModificationTracker
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.project.Project
import org.roc.community.roc.lsp.scheduleRocServerUpdate

@Service(Service.Level.PROJECT)
@State(name = "RocSettings", storages = [(Storage("roc.xml"))])
class RocSettings(internal val project: Project) :
    PersistentStateComponentWithModificationTracker<RocSettingsState> {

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

    internal fun resolveRocExecutable(selection: RocSettingsState): String =
        if (selection.rocExecutableDiscovery == RocExecutableDiscovery.SETTINGS &&
            TrustedProjects.isProjectTrusted(project)
        ) {
            selection.rocExecutablePath ?: error("Roc executable path is not configured")
        } else {
            PathEnvironmentVariableUtil.findExecutableInPathOnAnyOS("roc")?.absolutePath
                ?: error("roc not found on PATH")
        }

    override fun noStateLoaded() = loadState(RocSettingsState())

    override fun loadState(state: RocSettingsState) {
        val shouldRestart = synchronized(this) {
            val shouldRestart = hasLoadedState && state != currentState
            currentState.copyFrom(state)
            hasLoadedState = true
            shouldRestart
        }
        if (shouldRestart) scheduleRocServerUpdate(project)
    }

    internal fun update(change: RocSettingsState.() -> Unit) {
        synchronized(this) {
            val next = snapshot().apply(change)
            if (next == currentState) return
            currentState.copyFrom(next)
        }
        scheduleRocServerUpdate(project)
    }
}
