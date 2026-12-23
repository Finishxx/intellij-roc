package org.roc.community.roc.install

import com.google.gson.JsonArray
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.intellij.openapi.progress.ProcessCanceledException
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.util.Locale
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RocReleaseClientTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun selectsNewestEligibleStableReleaseAcrossPages() {
        val page = JsonArray().apply {
            add(release("too-old", "2026-11-21T19:38:07Z"))
            add(release("no-platform", platform = RocReleasePlatform.LINUX_ARM64))
            add(release("prerelease", "2026-12-01T00:00:00Z", prerelease = true))
            add(release("at-cutoff"))
            repeat(96) { add(release("draft-$it", "2026-12-15T00:00:00Z", draft = true)) }
        }
        val server = Server(Reply(body = page.toString()), listing(release("newest", "2026-11-22T00:00:00Z")))
        val selected = server.client.newestRelease(RocReleasePlatform.LINUX_X64)
        assertEquals("newest", selected.tag)
        assertEquals("roc-linux_x86_64-newest.tar.gz", selected.asset.name)
        assertEquals(listOf("$api?per_page=100&page=1",
            "$api?per_page=100&page=2"), server.addresses)
    }

    @Test
    fun fallsBackToNewestPrereleaseAndIncludesCutoff() {
        val server = Server(listing(
            release("pre-cutoff", "2026-11-21T19:38:07Z"),
            release("first", prerelease = true),
            release("second", "2026-11-22T00:00:00Z", prerelease = true),
        ))
        assertEquals("second", server.client.newestRelease(RocReleasePlatform.LINUX_X64).tag)
        val cutoff = Server(listing(release("first", prerelease = true)))
        assertEquals("first", cutoff.client.newestRelease(RocReleasePlatform.LINUX_X64).tag)
        val missing = Server(listing(release("other-platform", platform = RocReleasePlatform.WINDOWS_X64)))
        assertThrows(IOException::class.java) { missing.client.newestRelease(RocReleasePlatform.LINUX_X64) }
    }

    @Test
    fun supportsOnlyReleasePlatforms() {
        val tag = "0.1.0_RC1"
        assertEquals("roc-macos_apple_silicon-$tag.tar.gz", RocReleasePlatform.detect("Mac OS X", "aarch64").assetName(tag))
        assertEquals("roc-macos_x86_64-$tag.tar.gz", RocReleasePlatform.detect("Mac OS X", "x86_64").assetName(tag))
        assertEquals("roc-linux_arm64-$tag.tar.gz", RocReleasePlatform.detect("Linux", "aarch64").assetName(tag))
        assertEquals("roc-linux_x86_64-$tag.tar.gz", RocReleasePlatform.detect("Linux", "amd64").assetName(tag))
        assertEquals("roc-windows_x86_64-$tag.zip", RocReleasePlatform.detect("Windows 11", "amd64").assetName(tag))
        for ((os, arch) in listOf("Windows 11" to "aarch64", "FreeBSD" to "amd64", "Linux" to "x86")) {
            val error = assertThrows(RocReleaseFailure.UnsupportedPlatform::class.java) {
                RocReleasePlatform.detect(os, arch)
            }
            assertTrue(error.message.orEmpty().contains("https://www.roc-lang.org/install"))
        }
    }

    @Test
    fun verifiesDownloadAfterAllowedRedirects() {
        val relative = "/another-address"
        val subdomain = "https://downloads.github.com/archive"
        val storage = "https://release-assets.githubusercontent.com/archive?token=sample"
        val server = Server(redirect(relative), redirect(subdomain), redirect(storage), Reply(body = "abc"))
        val verified = server.client.downloadVerified(asset, temp.root.toPath())
        assertArrayEquals("abc".toByteArray(), Files.readAllBytes(verified))
        assertEquals(listOf(asset.url, "https://github.com$relative", subdomain, storage), server.addresses)
        assertEquals(4, server.disconnected)
    }

    @Test
    fun rejectsUnofficialInitialAddressesWithoutOpeningConnection() {
        val server = Server()
        val path = URI(asset.url).rawPath
        for (invalid in listOf(
            "http://github.com$path",
            "https://api.github.com$path",
            "https://release-assets.githubusercontent.com$path",
            "https://github.com.example.com$path",
            "https://github.com/other/roc/releases/download/v1/archive",
            "https://github.com/roc-lang/roc/releases/download/../archive",
            "https://github.com/roc-lang/roc/releases/download/%2e%2e/archive",
            "https://user@github.com$path",
        )) {
            assertThrows(invalid, RocReleaseFailure::class.java) {
                server.client.downloadVerified(asset.copy(url = invalid), temp.root.toPath())
            }
        }
        assertTrue(server.addresses.isEmpty())
        assertTrue(temp.root.list().orEmpty().isEmpty())
    }

    @Test
    fun rejectsAnUnapprovedRedirectAfterAnApprovedHop() {
        val approved = "https://release-assets.githubusercontent.com/archive"
        for (invalid in listOf(
            "http://github.com/archive",
            "//evil.example/archive",
            "https://github.com.example.com/archive",
            "https://othergithub.com/archive",
            "https://evilgithubusercontent.com/archive",
            "https://githubusercontent.com/archive",
            "https://user@github.com/archive",
        )) {
            val server = Server(redirect(approved), redirect(invalid))
            assertThrows(invalid, IOException::class.java) { server.client.downloadVerified(asset, temp.root.toPath()) }
            assertEquals(listOf(asset.url, approved), server.addresses)
            assertEquals(2, server.disconnected)
        }
        assertTrue(temp.root.list().orEmpty().isEmpty())
    }

    @Test
    fun rejectsInitialPortsFragmentsQueriesAndTrailingDots() {
        val path = URI(asset.url).rawPath
        for (invalid in listOf(
            "https://github.com:444$path",
            "${asset.url}#archive",
            "${asset.url}?archive=1",
            "https://github.com.$path",
        )) {
            val server = Server(Reply(body = "abc"))
            val error = assertThrows(invalid, RocReleaseFailure::class.java) {
                server.client.downloadVerified(asset.copy(url = invalid), temp.root.toPath())
            }
            assertTrue(error.message.orEmpty().contains("not an official Roc release asset"))
            assertTrue(server.addresses.isEmpty())
            assertTrue(temp.root.list().orEmpty().isEmpty())
        }
    }

    @Test
    fun rejectsRedirectPortsFragmentsAndTrailingDots() {
        val approved = "https://release-assets.githubusercontent.com/archive"
        for (invalid in listOf(
            "https://github.com:444/archive",
            "https://github.com/archive#archive",
            "https://github.com./archive",
            "https://x.githubusercontent.com./archive",
        )) {
            val server = Server(redirect(approved), redirect(invalid), Reply(body = "abc"))
            val error = assertThrows(invalid, RocReleaseFailure::class.java) {
                server.client.downloadVerified(asset, temp.root.toPath())
            }
            assertTrue(error.message.orEmpty().contains("unapproved address"))
            assertEquals(listOf(asset.url, approved), server.addresses)
            assertEquals(2, server.disconnected)
            assertTrue(temp.root.list().orEmpty().isEmpty())
        }
    }

    @Test
    fun rejectsMalformedInitialAndRedirectAddresses() {
        val invalid = "${asset.url}%"
        val initial = Server()
        val initialError = assertThrows(RocReleaseFailure::class.java) {
            initial.client.downloadVerified(asset.copy(url = invalid), temp.root.toPath())
        }
        assertTrue(initialError.message.orEmpty().contains("invalid Roc download address"))
        assertTrue(initial.addresses.isEmpty())
        val redirected = Server(redirect(invalid))
        val redirectError = assertThrows(RocReleaseFailure::class.java) {
            redirected.client.downloadVerified(asset, temp.root.toPath())
        }
        assertTrue(redirectError.message.orEmpty().contains("invalid Roc download redirect address"))
        assertEquals(listOf(asset.url), redirected.addresses)
        assertEquals(1, redirected.disconnected)
        assertTrue(temp.root.list().orEmpty().isEmpty())
    }

    @Test
    fun rejectsMissingRedirectAddressAndStopsRedirectLoops() {
        val missing = Server(Reply(status = 302))
        assertThrows(IOException::class.java) { missing.client.downloadVerified(asset, temp.root.toPath()) }
        assertEquals(1, missing.disconnected)
        val loop = Server(*Array(6) { redirect(asset.url) })
        assertThrows(IOException::class.java) { loop.client.downloadVerified(asset, temp.root.toPath()) }
        assertEquals(6, loop.disconnected)
    }

    @Test
    fun releaseApiDoesNotFollowRedirectsAndReportsHttpFailures() {
        val moved = Server(redirect(asset.url))
        assertThrows(IOException::class.java) { moved.client.newestRelease(RocReleasePlatform.LINUX_X64) }
        assertEquals(1, moved.disconnected)
        val rateLimited = Server(Reply(status = 403))
        val error = assertThrows(IOException::class.java) {
            rateLimited.client.newestRelease(RocReleasePlatform.LINUX_X64)
        }
        assertTrue(error.message.orEmpty().contains("403"))
    }

    @Test
    fun reportsDownloadHttpFailuresWithoutWritingAFile() {
        for (status in listOf(404, 500)) {
            val server = Server(Reply(status = status, body = "abc"))
            val error = assertThrows(RocReleaseFailure::class.java) {
                server.client.downloadVerified(asset, temp.root.toPath())
            }
            assertTrue(error.message.orEmpty().contains("HTTP $status"))
            assertEquals(listOf(asset.url), server.addresses)
            assertEquals(1, server.disconnected)
            assertTrue(temp.root.list().orEmpty().isEmpty())
        }
    }

    @Test
    fun reportsAReleaseListingThatIsNotAnArray() {
        val server = Server(Reply(body = "{}"))
        val error = assertThrows(RocReleaseFailure::class.java) {
            server.client.newestRelease(RocReleasePlatform.LINUX_X64)
        }
        assertTrue(error.message.orEmpty().contains("did not return a list of Roc releases"))
        assertEquals(1, server.disconnected)
    }

    @Test
    fun reportsMalformedJsonAndNullRequiredReleaseFields() {
        val malformed = Server(Reply(body = "[{"))
        val malformedError = assertThrows(RocReleaseFailure::class.java) {
            malformed.client.newestRelease(RocReleasePlatform.LINUX_X64)
        }
        assertTrue(malformedError.message.orEmpty().contains("invalid Roc release data"))
        for ((reply, field) in listOf(
            Reply(body = "[null]") to "'release'",
            listing(release("v1").apply { add("draft", JsonNull.INSTANCE) }) to "'draft'",
            listing(release("v1").apply { add("tag_name", JsonNull.INSTANCE) }) to "'tag_name'",
            listing(release("v1").apply { add("assets", JsonNull.INSTANCE) }) to "'assets'",
            listing(release("v1").apply { getAsJsonArray("assets").set(0, JsonNull.INSTANCE) }) to "'asset'",
            listing(release("v1").apply { add("prerelease", JsonNull.INSTANCE) }) to "'prerelease'",
            listing(release("v1", publishedAt = "invalid")) to "publication date",
        )) {
            val server = Server(reply)
            val error = assertThrows(RocReleaseFailure::class.java) {
                server.client.newestRelease(RocReleasePlatform.LINUX_X64)
            }
            assertTrue(error.message.orEmpty().contains(field))
        }
    }

    @Test
    fun skipsUnpublishedReleasesAndDraftsBeforeReadingTheirDates() {
        val server = Server(listing(
            release("draft-without-date", publishedAt = null, draft = true),
            release("draft-with-invalid-date", publishedAt = "invalid", draft = true),
            release("unpublished", publishedAt = null),
            release("published"),
        ))
        assertEquals("published", server.client.newestRelease(RocReleasePlatform.LINUX_X64).tag)
    }

    @Test
    fun rejectsAnAssetWithAJsonNullChecksumBeforeDownloading() {
        val server = Server(listing(release("v1", digest = null)))
        val selected = server.client.newestRelease(RocReleasePlatform.LINUX_X64)
        assertNull(selected.asset.digest)
        val error = assertThrows(RocReleaseFailure::class.java) {
            server.client.downloadVerified(selected.asset, temp.root.toPath())
        }
        assertTrue(error.message.orEmpty().contains("did not provide"))
        assertEquals(listOf("$api?per_page=100&page=1"), server.addresses)
        assertTrue(temp.root.list().orEmpty().isEmpty())
    }

    @Test
    fun rejectsAbsentAndInvalidChecksumsBeforeDownloading() {
        val server = Server()
        for (digest in listOf(null, "sha256:", "sha256:${"f".repeat(63)}z")) {
            val error = assertThrows(IOException::class.java) {
                server.client.downloadVerified(asset.copy(digest = digest), temp.root.toPath())
            }
            assertTrue(error.message.orEmpty().contains("did not provide"))
        }
        assertTrue(server.addresses.isEmpty())
        assertTrue(temp.root.list().orEmpty().isEmpty())
    }

    @Test
    fun rejectsLeadingAndTrailingChecksumJunk() {
        for (digest in listOf("x${asset.digest}", "${asset.digest}x")) {
            val server = Server(Reply(body = "abc"))
            val error = assertThrows(digest, RocReleaseFailure::class.java) {
                server.client.downloadVerified(asset.copy(digest = digest), temp.root.toPath())
            }
            assertTrue(error.message.orEmpty().contains("did not provide"))
            assertTrue(server.addresses.isEmpty())
            assertTrue(temp.root.list().orEmpty().isEmpty())
        }
    }

    @Test
    fun acceptsUppercaseChecksumHex() {
        val uppercase = "sha256:${asset.digest!!.substringAfter(':').uppercase(Locale.ROOT)}"
        val server = Server(Reply(body = "abc"))
        val verified = server.client.downloadVerified(asset.copy(digest = uppercase), temp.root.toPath())
        assertArrayEquals("abc".toByteArray(), Files.readAllBytes(verified))
    }

    @Test
    fun reportsMismatchAndDoesNotReturnTheArchive() {
        val server = Server(Reply(body = "different content"))
        val error = assertThrows(IOException::class.java) { server.client.downloadVerified(asset, temp.root.toPath()) }
        assertTrue(error.message.orEmpty().contains("did not match"))
        assertEquals(1, server.disconnected)
        assertTrue(temp.root.list().orEmpty().isEmpty())
    }

    @Test
    fun deletesPartialDownloadAfterReadFailure() {
        val partial = temp.root.resolve("download")
        val readFailure = IOException("Read failed.")
        val server = Server(Reply(input = {
            object : InputStream() {
                private var firstRead = true

                override fun read(): Int = error("Expected a bulk read.")

                override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                    if (firstRead) {
                        firstRead = false
                        return "abc".byteInputStream().read(buffer, offset, length)
                    }
                    assertEquals("abc", partial.readText())
                    throw readFailure
                }
            }
        }))
        val error = assertThrows(IOException::class.java) { server.client.downloadVerified(asset, temp.root.toPath()) }
        assertTrue(temp.root.list().orEmpty().isEmpty())
        assertEquals(1, server.disconnected)
        assertTrue(error is RocReleaseFailure)
        assertSame(readFailure, error.cause)
    }

    @Test
    fun deletesPartialDownloadAfterCancellation() {
        val partial = temp.root.resolve("download")
        val cancellation = ProcessCanceledException()
        val server = Server(Reply(body = "abc"), checkCanceled = {
            if (partial.exists() && partial.length() > 0) throw cancellation
        })
        val error = assertThrows(ProcessCanceledException::class.java) {
            server.client.downloadVerified(asset, temp.root.toPath())
        }
        assertSame(cancellation, error)
        assertTrue(temp.root.list().orEmpty().isEmpty())
        assertEquals(1, server.disconnected)
    }

    @Test
    fun doesNotReplaceAnExistingFile() {
        val server = Server(Reply(body = "abc"))
        val existing = temp.newFile("download").apply { writeText("keep") }
        assertThrows(IOException::class.java) { server.client.downloadVerified(asset, temp.root.toPath()) }
        assertEquals("keep", existing.readText())
        assertEquals(1, server.disconnected)
    }

    private fun release(
        tag: String,
        publishedAt: String? = "2026-11-21T19:38:08Z",
        prerelease: Boolean = false,
        draft: Boolean = false,
        platform: RocReleasePlatform = RocReleasePlatform.LINUX_X64,
        digest: String? = asset.digest,
    ) = JsonObject().apply {
        addProperty("tag_name", tag)
        addProperty("published_at", publishedAt)
        addProperty("prerelease", prerelease)
        addProperty("draft", draft)
        add("assets", JsonArray().apply {
            add(JsonObject().apply {
                addProperty("name", platform.assetName(tag))
                addProperty("browser_download_url", asset.url)
                addProperty("digest", digest)
            })
        })
    }

    private fun listing(vararg releases: JsonObject) = Reply(body = JsonArray().apply {
        releases.forEach { add(it) }
    }.toString())

    private fun redirect(target: String) = Reply(status = 302, location = target)

    private class Reply(
        val status: Int = 200,
        val location: String? = null,
        body: String = "",
        val input: () -> InputStream = { body.byteInputStream() },
    )

    private class Server(vararg replies: Reply, checkCanceled: () -> Unit = {}) {
        val addresses = mutableListOf<String>()
        var disconnected = 0
            private set
        val client = RocReleaseClient(open = { uri ->
            val reply = replies.getOrNull(addresses.size) ?: error("Unexpected request to $uri")
            addresses.add(uri.toString())
            object : HttpURLConnection(uri.toURL()) {
                init {
                    instanceFollowRedirects = true
                }

                override fun connect() = Unit
                override fun disconnect() { disconnected++ }
                override fun usingProxy() = false
                override fun getResponseCode(): Int {
                    assertFalse(instanceFollowRedirects)
                    return reply.status
                }
                override fun getHeaderField(name: String): String? = if (name == "Location") reply.location else null
                override fun getInputStream() = reply.input()
            }
        }, checkCanceled = checkCanceled)
    }

    private companion object {
        const val api = "https://api.github.com/repos/roc-lang/roc/releases"
        val asset = RocReleaseAsset(
            "roc-linux_x86_64-v1.tar.gz",
            "https://github.com/roc-lang/roc/releases/download/v1/roc-linux_x86_64-v1.tar.gz",
            "sha256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
        )
    }
}
