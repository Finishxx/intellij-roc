package org.roc.community.roc.settings

import com.intellij.openapi.application.PathManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import java.nio.channels.Channels
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.nio.file.StandardOpenOption.WRITE
import java.time.Instant
import java.util.Properties
import java.util.concurrent.CancellationException

@Service(Service.Level.APP)
internal class RocUpdateSettings(private val file: Path) {
    constructor() : this(PathManager.getConfigDir().resolve("roc-updates.xml"))

    internal data class Snapshot(val enabled: Boolean = true, val lastCheck: Instant? = null)

    private var saved: Snapshot? = null

    @Synchronized
    fun snapshot(): Snapshot = saved ?: read().also { saved = it }

    var enabled: Boolean
        get() = snapshot().enabled
        @Synchronized set(value) {
            val current = snapshot()
            if (value != current.enabled) save(current.copy(enabled = value))
        }

    @Synchronized
    fun saveCheckTime(time: Instant) = save(snapshot().copy(lastCheck = time))

    private fun read(): Snapshot = try {
        val fields = Properties()
        Files.newInputStream(file).use { fields.loadFromXML(it) }
        Snapshot(
            requireNotNull(fields.getProperty("enabled")).toBooleanStrict(),
            fields.getProperty("lastCheck")?.let(Instant::parse),
        )
    } catch (_: NoSuchFileException) {
        Snapshot()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.getInstance(RocUpdateSettings::class.java).warn("Could not read Roc update settings.", e)
        Snapshot(enabled = false)
    }

    private fun save(state: Snapshot) {
        val fields = Properties().apply {
            setProperty("enabled", state.enabled.toString())
            state.lastCheck?.let { setProperty("lastCheck", it.toString()) }
        }
        val temporary = Files.createTempFile(file.parent, ".roc-updates-", ".tmp")
        try {
            FileChannel.open(temporary, WRITE).use { channel ->
                fields.storeToXML(Channels.newOutputStream(channel), null)
                channel.force(true)
            }
            Files.move(temporary, file, ATOMIC_MOVE, REPLACE_EXISTING)
            saved = state
        } finally {
            Files.deleteIfExists(temporary)
        }
    }
}
