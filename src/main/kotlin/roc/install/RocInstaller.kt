package org.roc.community.roc.install

import com.intellij.openapi.application.PathManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.progress.ProgressManager
import java.io.IOException
import java.nio.file.FileVisitResult.CONTINUE
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.nio.file.attribute.BasicFileAttributes
import java.time.Instant
import java.util.Properties
import java.util.UUID
import java.util.concurrent.CancellationException
import java.util.concurrent.TimeUnit.MILLISECONDS
import java.util.concurrent.TimeUnit.NANOSECONDS
import java.util.concurrent.atomic.AtomicBoolean

internal data class DownloadedRoc(val tag: String, val publishedAt: Instant, val executable: Path)

internal fun usableDownloadedRoc(
    read: () -> DownloadedRoc?,
    onUnusable: (Exception) -> Unit = {},
): DownloadedRoc? = try {
    read()?.also { check(Files.isRegularFile(it.executable) && Files.isExecutable(it.executable)) }
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    onUnusable(e)
    null
}

@Service(Service.Level.APP)
internal class RocInstaller(
    storage: Path?,
    private val download: (RocReleaseAsset, Path) -> Path,
    private val checkCanceled: () -> Unit = ProgressManager::checkCanceled,
    private val validate: (Path) -> Unit = { verifyRocVersion(it) },
    private val discard: (Path) -> Unit = ::deleteRocTree,
    private val warn: (String, Exception) -> Unit = { message, error ->
        Logger.getInstance(RocInstaller::class.java).warn(message, error)
    },
) {
    private val storage by lazy { storage ?: PathManager.getSystemDir().resolve("roc-installations") }
    private val installing = AtomicBoolean()

    constructor() : this(null, RocReleaseClient()::downloadVerified)

    fun install(release: RocRelease, platform: RocReleasePlatform): DownloadedRoc = install { release to platform }

    fun install(selectRelease: () -> Pair<RocRelease, RocReleasePlatform>): DownloadedRoc {
        if (!installing.compareAndSet(false, true)) throw RocReleaseFailure("A Roc install is already in progress.")
        try {
            val (release, platform) = selectRelease()
            val tag = release.tag
            if (!safeTag.matches(tag)) throw RocReleaseFailure("The Roc release tag is not a safe folder name: $tag")
            checkCanceled()
            val staging = installStep("Could not create Roc staging storage.") {
                Files.createDirectories(storage)
                requireStorage()
                Files.createTempDirectory(storage, ".staging-")
            }
            val installed = staging.deleteOnFailure {
                val archive = installStep("Could not download Roc.") { download(release.asset, staging) }
                val payload = staging.resolve("payload")
                val windows = platform == RocReleasePlatform.WINDOWS_X64
                val executable = installStep("Could not unpack the Roc archive.") {
                    unpackRoc(archive, payload, windows, checkCanceled)
                }
                installStep("Could not validate the downloaded Roc.") {
                    if (!windows && !executable.toFile().setExecutable(true, true)) {
                        throw RocReleaseFailure("Could not make the downloaded Roc executable.")
                    }
                    validate(executable)
                }
                checkCanceled()
                val folder = storage.resolve("release-$tag-${UUID.randomUUID()}")
                val record = DownloadedRoc(tag, release.publishedAt, folder.resolve(payload.relativize(executable)))
                installStep("Could not move the validated Roc into storage.") { Files.move(payload, folder, ATOMIC_MOVE) }
                folder.deleteOnFailure {
                    checkCanceled()
                    installStep("Could not write the downloaded Roc record.") { writeRecord(record) }
                    record
                }
            }
            discardPath(staging)
            return installed
        } finally {
            installing.set(false)
        }
    }

    fun downloadedRoc(): DownloadedRoc? = installStep("Could not read the downloaded Roc record.") {
        val record = storage.resolve("active.properties")
        if (Files.notExists(record, NOFOLLOW_LINKS)) return null
        requireStorage()
        val fields = Properties().apply { Files.newInputStream(record, NOFOLLOW_LINKS).use { load(it) } }
        val tag = fields.getProperty("tag")
        val relative = Path.of(fields.getProperty("executable"))
        if (!safeTag.matches(tag) || relative.root != null || relative.normalize() != relative ||
            relative.nameCount !in 2..3 || !isReleaseFolder(relative.getName(0).name, tag) ||
            relative.last().toString() !in setOf("roc", "roc.exe")
        ) throw RocReleaseFailure("The downloaded Roc record has an invalid executable path.")
        val executable = storage.resolve(relative)
        if (!Files.isDirectory(storage.resolve(relative.getName(0)), NOFOLLOW_LINKS) ||
            !Files.isDirectory(executable.parent, NOFOLLOW_LINKS) ||
            !Files.isRegularFile(executable, NOFOLLOW_LINKS)
        ) throw RocReleaseFailure("The downloaded Roc executable is missing or is not a regular file.")
        DownloadedRoc(tag, Instant.parse(fields.getProperty("publishedAt")), executable)
    }

    private fun writeRecord(record: DownloadedRoc) {
        val temporary = Files.createTempFile(storage, ".record-", ".tmp")
        temporary.deleteOnFailure {
            val fields = Properties().apply {
                setProperty("tag", record.tag)
                setProperty("publishedAt", record.publishedAt.toString())
                setProperty("executable", storage.relativize(record.executable).joinToString("/"))
            }
            Files.newOutputStream(temporary).use { fields.store(it, null) }
            Files.move(temporary, storage.resolve("active.properties"), ATOMIC_MOVE, REPLACE_EXISTING)
        }
    }

    private fun requireStorage() {
        if (!Files.isDirectory(storage, NOFOLLOW_LINKS)) throw RocReleaseFailure("Roc storage is not a directory.")
    }

    private inline fun <T> Path.deleteOnFailure(run: () -> T): T = try {
        run()
    } catch (failure: Throwable) {
        discardPath(this, failure)
        throw failure
    }

    private fun discardPath(path: Path, failure: Throwable? = null) {
        try {
            discard(path)
        } catch (e: Exception) {
            if (e !== failure) failure?.addSuppressed(e)
            warn("Could not remove Roc install path $path.", e)
        }
    }
}

private val safeTag = Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,119}")
private val releaseId = Regex("[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}")
private fun isReleaseFolder(name: String, tag: String): Boolean {
    val prefix = "release-$tag-"
    return name.startsWith(prefix) && releaseId.matches(name.removePrefix(prefix))
}

private val Path.name get() = fileName.toString()

private inline fun <T> installStep(reason: String, run: () -> T): T = try {
    run()
} catch (e: RocReleaseFailure) {
    throw e
} catch (e: CancellationException) {
    throw e
} catch (e: InterruptedException) {
    Thread.currentThread().interrupt()
    throw RocReleaseFailure(reason, e)
} catch (e: Exception) {
    throw RocReleaseFailure(reason, e)
}

internal fun deleteRocTree(root: Path) {
    if (Files.notExists(root, NOFOLLOW_LINKS)) return
    Files.walkFileTree(root, object : SimpleFileVisitor<Path>() {
        override fun visitFile(file: Path, attrs: BasicFileAttributes) = CONTINUE.also { Files.delete(file) }

        override fun postVisitDirectory(dir: Path, exc: IOException?) = CONTINUE.also {
            if (exc != null) throw exc
            Files.delete(dir)
        }
    })
}

internal fun verifyRocVersion(
    executable: Path,
    timeoutMs: Long = 30_000,
    checkCanceled: () -> Unit = ProgressManager::checkCanceled,
) {
    val process = ProcessBuilder(executable.toAbsolutePath().toString(), "version")
        .directory(executable.parent.toFile())
        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
        .redirectError(ProcessBuilder.Redirect.DISCARD)
        .start()
    try {
        val deadline = System.nanoTime() + MILLISECONDS.toNanos(timeoutMs)
        while (true) {
            checkCanceled()
            val remaining = deadline - System.nanoTime()
            if (remaining <= 0) throw RocReleaseFailure("The downloaded Roc version check timed out.")
            if (process.waitFor(NANOSECONDS.toMillis(remaining).coerceIn(1, 100), MILLISECONDS)) break
        }
        if (process.exitValue() != 0) {
            throw RocReleaseFailure("The downloaded Roc version check exited with code ${process.exitValue()}.")
        }
    } finally {
        if (process.isAlive) process.destroyForcibly().waitFor(1_000, MILLISECONDS)
    }
}
