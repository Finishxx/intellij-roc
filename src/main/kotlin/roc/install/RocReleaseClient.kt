package org.roc.community.roc.install

import com.google.gson.JsonArray
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import com.intellij.openapi.progress.ProgressManager
import com.intellij.util.net.HttpConnectionUtils
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URISyntaxException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE_NEW
import java.nio.file.StandardOpenOption.WRITE
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.HexFormat
import java.util.Locale

internal class RocReleaseClient(
    private val open: (URI) -> HttpURLConnection = { HttpConnectionUtils.openHttpConnection(it.toString()) },
    private val checkCanceled: () -> Unit = ProgressManager::checkCanceled,
) {
    fun newestRelease(platform: RocReleasePlatform = RocReleasePlatform.detect()): RocRelease {
        var best: RocRelease? = null
        var pageNumber = 1
        do {
            val uri = URI("$RELEASES_API?per_page=$PAGE_SIZE&page=$pageNumber")
            val page = withIoFailure("Could not read the Roc releases from GitHub.") {
                request(uri, download = false) { input ->
                    val body = try {
                        JsonParser.parseReader(input.bufferedReader(Charsets.UTF_8))
                    } catch (e: JsonParseException) {
                        throw RocReleaseFailure("GitHub returned invalid Roc release data.", e)
                    }
                    body as? JsonArray ?: throw RocReleaseFailure("GitHub did not return a list of Roc releases.")
                }
            }
            for (item in page) {
                val release = RocRelease.fromGitHub(item, platform) ?: continue
                val previous = best
                if (previous == null || RocRelease.preference.compare(release, previous) < 0) best = release
            }
            pageNumber++
        } while (page.size() == PAGE_SIZE)
        return best ?: throw RocReleaseFailure("No Roc release is available for this platform.")
    }

    fun downloadVerified(asset: RocReleaseAsset, staging: Path): Path {
        val expected = asset.digest?.let { sha256Pattern.matchEntire(it)?.groupValues?.get(1) }
            ?: throw RocReleaseFailure("GitHub did not provide a valid SHA-256 checksum for ${asset.name}.")
        val initial = try {
            URI(asset.url)
        } catch (e: URISyntaxException) {
            throw RocReleaseFailure("GitHub returned an invalid Roc download address.", e)
        }
        if (downloadHost(initial) != "github.com" ||
            initial.rawQuery != null || !officialAssetPath.matches(initial.rawPath) ||
            initial.rawPath.split('/').any { it == "." || it == ".." }
        ) throw RocReleaseFailure("Download address is not an official Roc release asset.")

        val archive = staging.resolve("download")
        val digest = MessageDigest.getInstance("SHA-256")
        var created = false
        try {
            withIoFailure("Could not download ${asset.name}.") {
                request(initial, download = true) { input ->
                    val bytes = DigestInputStream(input, digest)
                    Files.newOutputStream(archive, CREATE_NEW, WRITE).use { output ->
                        created = true
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            checkCanceled()
                            val size = bytes.read(buffer)
                            if (size == -1) break
                            output.write(buffer, 0, size)
                        }
                    }
                }
            }
            if (!HexFormat.of().formatHex(digest.digest()).equals(expected, ignoreCase = true)) {
                throw RocReleaseFailure("The SHA-256 checksum for ${asset.name} did not match.")
            }
            return archive
        } catch (failure: Throwable) {
            if (created) {
                try {
                    Files.deleteIfExists(archive)
                } catch (cleanupFailure: Exception) {
                    failure.addSuppressed(cleanupFailure)
                }
            }
            throw failure
        }
    }

    private inline fun <T> withIoFailure(message: String, action: () -> T): T = try {
        action()
    } catch (e: RocReleaseFailure) {
        throw e
    } catch (e: IOException) {
        throw RocReleaseFailure(message, e)
    } catch (e: SecurityException) {
        throw RocReleaseFailure(message, e)
    }

    private fun <T> request(initial: URI, download: Boolean, read: (InputStream) -> T): T {
        var uri = initial
        var redirects = 0
        while (true) {
            checkCanceled()
            val connection = open(uri)
            try {
                connection.instanceFollowRedirects = false
                connection.setRequestProperty("User-Agent", "IntelliJ-Roc")
                if (!download) connection.setRequestProperty("Accept", "application/vnd.github+json")
                val status = connection.responseCode
                if (status == HttpURLConnection.HTTP_OK) return connection.inputStream.use(read)
                if (!download || status !in redirectStatuses) throw RocReleaseFailure("GitHub returned HTTP $status.")
                if (redirects++ == MAX_REDIRECTS) throw RocReleaseFailure("Too many redirects for the Roc download.")
                val location = connection.getHeaderField("Location")
                    ?: throw RocReleaseFailure("GitHub returned a redirect without an address.")
                val target = try {
                    uri.resolve(location)
                } catch (e: IllegalArgumentException) {
                    throw RocReleaseFailure("GitHub returned an invalid Roc download redirect address.", e)
                }
                val host = downloadHost(target)
                if (host == null || host != "github.com" &&
                    !host.endsWith(".github.com") && !host.endsWith(".githubusercontent.com")
                ) throw RocReleaseFailure("Roc download redirect has an unapproved address.")
                uri = target
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun downloadHost(uri: URI): String? {
        if (!uri.scheme.equals("https", ignoreCase = true) ||
            uri.rawUserInfo != null || uri.rawFragment != null || uri.port !in setOf(-1, 443)
        ) return null
        return uri.host?.lowercase(Locale.ROOT)
    }

    private companion object {
        const val RELEASES_API = "https://api.github.com/repos/roc-lang/roc/releases"
        const val PAGE_SIZE = 100
        const val MAX_REDIRECTS = 5
        val officialAssetPath = Regex("/roc-lang/roc/releases/download/[A-Za-z0-9._-]+/[A-Za-z0-9._-]+")
        val sha256Pattern = Regex("sha256:([a-fA-F0-9]{64})")
        val redirectStatuses = setOf(301, 302, 303, 307, 308)
    }
}
