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
import org.roc.community.roc.install.usableDownloadedRoc
import org.roc.community.roc.lsp.scheduleRocServerUpdate
import java.io.File
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.Path

@Service(Service.Level.PROJECT)
@State(name = "RocSettings", storages = [(Storage("roc.xml"))])
class RocSettings internal constructor(
    internal val project: Project,
    private val downloadedRoc: () -> DownloadedRoc?,
    private val findOnPath: () -> String?,
    private val isExecutableFile: (Path) -> Boolean = { Files.isRegularFile(it) && Files.isExecutable(it) },
    private val projectBasePath: () -> String? = { project.basePath },
) : PersistentStateComponentWithModificationTracker<RocSettingsState> {

    constructor(project: Project) : this(
        project,
        { service<RocInstaller>().downloadedRoc() },
        { PathEnvironmentVariableUtil.findExecutableInPathOnAnyOS("roc")?.absolutePath },
    )

    private val currentState = RocSettingsState()
    private var hasLoadedState = false
    @Volatile internal var revision = 0L
        private set
    @Volatile internal var executableRevision = 0L
        private set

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
            (usableDownloadedRoc() ?: throw RocNotFound(message("roc.executable.downloaded.missing"))).executable.toString()
        RocExecutableDiscovery.PATH -> findOnPath() ?: throw RocNotFound("roc not found on PATH")
        RocExecutableDiscovery.SETTINGS -> {
            if (!TrustedProjects.isProjectTrusted(project)) throw RocFixedPathUntrusted()
            resolveFixedPath(selection.rocExecutablePath.orEmpty())
        }
    }

    private fun resolveFixedPath(value: String): String {
        if (value.isBlank()) throw RocInvalidFixedPath(value)
        try {
            val home = System.getProperty("user.home")
            val path = Path.of(when {
                value == "~" -> home
                value.startsWith("~/") || value.startsWith("~\\") -> home + File.separator + value.drop(2)
                value.startsWith("\${userHome}") -> home + value.removePrefix("\${userHome}")
                else -> value
            })
            val absolute = if (path.isAbsolute) path else {
                val base = projectBasePath() ?: throw RocInvalidFixedPath(value)
                Path.of(base).resolve(path)
            }
            if (!absolute.isAbsolute || !isExecutableFile(absolute)) throw RocInvalidFixedPath(value)
            return absolute.toString()
        } catch (_: InvalidPathException) {
            throw RocInvalidFixedPath(value)
        } catch (_: SecurityException) {
            throw RocInvalidFixedPath(value)
        }
    }

    internal fun usableDownloadedRoc(): DownloadedRoc? = usableDownloadedRoc(downloadedRoc) { e ->
        Logger.getInstance(RocSettings::class.java).debug("Could not use the downloaded Roc.", e)
        throw RocNotFound(message("roc.executable.downloaded.unusable"))
    }

    override fun noStateLoaded() = loadState(RocSettingsState())

    override fun loadState(state: RocSettingsState) {
        val shouldRestart = synchronized(this) {
            val shouldRestart = hasLoadedState && state != currentState
            if (state != currentState) store(state)
            hasLoadedState = true
            shouldRestart
        }
        if (shouldRestart) settingsChanged()
    }

    internal fun update(change: RocSettingsState.() -> Unit) = update(null, change)

    internal fun update(expectedExecutableRevision: Long?, change: RocSettingsState.() -> Unit) {
        synchronized(this) {
            if (expectedExecutableRevision != null &&
                (expectedExecutableRevision != executableRevision || project.isDisposed || !project.isOpen)
            ) return
            val next = snapshot().apply(change)
            if (next == currentState) return
            store(next)
        }
        settingsChanged()
    }

    private fun store(next: RocSettingsState) {
        if (next.rocExecutableDiscovery != currentState.rocExecutableDiscovery ||
            next.rocExecutablePath.orEmpty() != currentState.rocExecutablePath.orEmpty()
        ) executableRevision++
        currentState.copyFrom(next)
        revision++
    }

    private fun settingsChanged() {
        scheduleRocServerUpdate(project)
        if (!project.isDisposed) project.messageBus.syncPublisher(CHANGED).run()
    }

    internal companion object {
        val CHANGED = Topic.create("Saved Roc settings changed", Runnable::class.java, Topic.BroadcastDirection.NONE)
    }
}

internal sealed class RocExecutableFailure(reason: String) : IllegalStateException(reason)
internal class RocNotFound(reason: String) : RocExecutableFailure(reason)
internal class RocInvalidFixedPath(path: String) : RocExecutableFailure(
    if (path.isBlank()) message("roc.executable.fixed.blank") else message("roc.executable.fixed.invalid", path)
)
internal class RocFixedPathUntrusted : RocExecutableFailure(message("roc.executable.fixed.untrusted"))
