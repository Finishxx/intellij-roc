package org.roc.community.roc.install

import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.archivers.tar.TarConstants.LF_DIR
import org.apache.commons.compress.archivers.tar.TarConstants.LF_NORMAL
import org.apache.commons.compress.archivers.tar.TarConstants.LF_OLDNORM
import org.apache.commons.compress.archivers.zip.AsiExtraField
import org.apache.commons.compress.archivers.zip.ZipFile
import org.apache.commons.compress.archivers.zip.ZipShort
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE_NEW
import java.util.zip.GZIPInputStream

internal fun unpackRoc(archive: Path, payload: Path, windows: Boolean, checkCanceled: () -> Unit): Path {
    Files.createDirectory(payload)
    fun unpack(name: String, input: InputStream?) {
        checkCanceled()
        val target = archivePath(payload, name)
        if (input == null) {
            Files.createDirectories(target)
            return
        }
        Files.createDirectories(target.parent)
        Files.newOutputStream(target, CREATE_NEW).use { output ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                checkCanceled()
                val size = input.read(buffer)
                if (size == -1) break
                output.write(buffer, 0, size)
            }
        }
    }

    if (windows) {
        ZipFile.builder().setPath(archive).get().use { zip ->
            for (entry in zip.entries.asSequence()) {
                val unixType = entry.unixMode and 0xF000
                // The PKWARE Unix field can encode a link target. Roc does not need this field.
                val hasUnixLink = entry.getExtraField(ZipShort(0x000D)) != null ||
                    entry.extraFields.any { it is AsiExtraField && it.isLink }
                if (entry.isUnixSymlink || hasUnixLink) throw RocReleaseFailure("The Roc archive contains a link.")
                if (unixType !in setOf(0, 0x8000, 0x4000) || !zip.canReadEntryData(entry)) {
                    throw RocReleaseFailure("The Roc archive contains an unsupported ZIP entry.")
                }
                val input = if (entry.isDirectory || unixType == 0x4000) null else zip.getInputStream(entry)
                input.use { unpack(entry.name, it) }
            }
        }
    } else {
        Files.newInputStream(archive).use { input ->
            TarArchiveInputStream(GZIPInputStream(input)).use { tar ->
                while (true) {
                    val entry = tar.nextEntry ?: break
                    if (entry.isSymbolicLink || entry.isLink) throw RocReleaseFailure("The Roc archive contains a link.")
                    // The TAR stream consumes metadata headers before returning entries.
                    if (!entry.isCheckSumOK || entry.isSparse || entry.linkFlag !in setOf(LF_DIR, LF_NORMAL, LF_OLDNORM)) {
                        throw RocReleaseFailure("The Roc archive contains an unsupported TAR entry.")
                    }
                    unpack(entry.name, tar.takeUnless { entry.isDirectory })
                }
            }
        }
    }
    return findStagedRoc(payload, if (windows) "roc.exe" else "roc")
}

private val windowsDevice = Regex("(?i)(CON|PRN|AUX|NUL|COM[1-9¹²³]|LPT[1-9¹²³])([.].*)?")

private fun archivePath(root: Path, name: String): Path {
    val parts = name.trimEnd('/').split('/')
    if (name.startsWith('/') || name.any { it == ':' || it == '\\' || it.code < 32 } ||
        parts.any { it == ".." || (it != "." && (it.endsWith('.') || it.endsWith(' ') || windowsDevice.matches(it))) }
    ) throw RocReleaseFailure("The Roc archive contains an unsafe entry path: $name")
    return root.resolve(parts.joinToString("/")).normalize()
}

internal fun findStagedRoc(payload: Path, name: String): Path {
    val direct = payload.resolve(name)
    if (Files.isRegularFile(direct, NOFOLLOW_LINKS)) return direct
    Files.list(payload).use { children ->
        val wrapped = children.filter { Files.isDirectory(it, NOFOLLOW_LINKS) }
            .map { it.resolve(name) }
            .filter { Files.isRegularFile(it, NOFOLLOW_LINKS) }
            .findFirst()
        if (wrapped.isPresent) return wrapped.get()
    }
    throw RocReleaseFailure("The Roc archive does not contain a regular $name file.")
}
