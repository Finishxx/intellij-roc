package org.roc.community.roc.install

import com.intellij.openapi.progress.ProcessCanceledException
import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.archivers.tar.TarConstants
import org.apache.commons.compress.archivers.zip.AsiExtraField
import org.apache.commons.compress.archivers.zip.UnrecognizedExtraField
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream
import org.apache.commons.compress.archivers.zip.ZipMethod
import org.apache.commons.compress.archivers.zip.ZipShort
import org.junit.Assert.*
import org.junit.Assume.assumeFalse
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.StandardWatchEventKinds.ENTRY_CREATE
import java.nio.file.StandardWatchEventKinds.ENTRY_DELETE
import java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY
import java.nio.file.StandardWatchEventKinds.OVERFLOW
import java.nio.file.WatchEvent
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit.SECONDS
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import java.util.zip.ZipException

class RocInstallerTest {
    @get:Rule val temp = TemporaryFolder()
    private val storage get() = temp.root.toPath().resolve("installs")
    private val linux = RocReleasePlatform.LINUX_X64
    private val windows = RocReleasePlatform.WINDOWS_X64
    private val good = "#!/bin/sh\n[ \"\$1\" = version ]\n"
    private val release = RocRelease("0.1.0_RC1", Instant.EPOCH, false, RocReleaseAsset("../../unused", "", null))

    @Test
    fun installsTarAndWritesRecordAfterRunningVersion() {
        assumeShell()
        val installer = RocInstaller(storage, tar())
        val installed = installer.install(release, linux)
        assertEquals(release.tag, installed.tag)
        assertEquals(release.publishedAt, installed.publishedAt)
        assertEquals(installed, RocInstaller(storage, tar()).downloadedRoc())
        assertEquals(good, Files.readString(installed.executable))
        assertTrue("Installed executable must be in Roc storage: ${installed.executable}", installed.executable.startsWith(storage))
        assertEquals("roc-platform-tag", installed.executable.parent.fileName.toString())
        assertNoScratch()
    }

    @Test
    fun installsZipAndRejectsZipLinks() {
        fun zip(link: Boolean): (RocReleaseAsset, Path) -> Path = { _, staging ->
            val archive = staging.resolve("verified")
            ZipArchiveOutputStream(archive).use {
                val entry = ZipArchiveEntry(if (link) "link" else "roc.exe")
                if (link) entry.unixMode = 0xA1FF
                it.putArchiveEntry(entry)
                it.write("roc.exe".toByteArray())
                it.closeArchiveEntry()
                if (link) {
                    it.putArchiveEntry(ZipArchiveEntry("roc.exe"))
                    it.closeArchiveEntry()
                }
            }
            archive
        }
        val installed = RocInstaller(storage, zip(false), validate = {}).install(release, windows)
        val installer = RocInstaller(storage, zip(true), validate = {})
        rejected("contains a link") { installer.install(release, windows) }
        assertEquals(installed, installer.downloadedRoc())
    }

    @Test fun rejectsTarSymbolicLink() = rejectTarLink(TarConstants.LF_SYMLINK)
    @Test fun rejectsTarHardLink() = rejectTarLink(TarConstants.LF_LINK)
    @Test fun rejectsParentPath() = rejectTarPath("../outside")
    @Test fun rejectsDrivePath() = rejectTarPath("C:outside")

    @Test
    fun rejectsAbsolutePath() {
        val absolute = temp.root.toPath().resolve("absolute").toString().replace('\\', '/')
        rejectTarPath(absolute)
        assertFalse("Archive must not write $absolute", Files.exists(Path.of(absolute)))
    }

    @Test
    fun installsContainedPaxPathWithLeadingSlash() {
        assertInstalledTarEntry("outside", tar(
            extra = TarArchiveEntry("placeholder"),
            extraPaxHeader = "17 path=/outside\n",
        ))
    }

    @Test
    fun installsContainedGnuLongNameWithLeadingSlash() {
        val name = "outside-" + "a".repeat(100)
        assertInstalledTarEntry(name, tar(
            extra = TarArchiveEntry("/$name", true),
            longFileMode = TarArchiveOutputStream.LONGFILE_GNU,
        ))
    }

    @Test
    fun rejectsParentComponentInPaxPathAndKeepsActiveRoc() {
        val previous = installer(tar()).install(release, linux)
        val installer = installer(tar(
            extra = TarArchiveEntry("placeholder"),
            extraPaxHeader = "25 path=nested/../inside\n",
        ))

        rejected("unsafe entry path") { installer.install(release, linux) }
        assertEquals(previous, installer.downloadedRoc())
    }

    @Test
    fun installsRelativePaxLongName() {
        val name = "a".repeat(110)
        assertInstalledTarEntry(name, tar(
            extra = TarArchiveEntry(name),
            longFileMode = TarArchiveOutputStream.LONGFILE_POSIX,
        ))
    }

    @Test
    fun installsRelativeGnuLongName() {
        val name = "a".repeat(110)
        assertInstalledTarEntry(name, tar(
            extra = TarArchiveEntry(name),
            longFileMode = TarArchiveOutputStream.LONGFILE_GNU,
        ))
    }

    @Test
    fun rejectsDuplicateTarEntry() = rejected("Could not unpack the Roc archive") {
        installer(tar(extra = TarArchiveEntry("roc-platform-tag/roc"))).install(release, linux)
    }

    private fun assertInstalledTarEntry(name: String, download: (RocReleaseAsset, Path) -> Path) {
        val installer = installer(download)
        val installed = installer.install(release, linux)
        val releaseFolder = installed.executable.parent.parent
        assertTrue(Files.isRegularFile(releaseFolder.resolve(name), NOFOLLOW_LINKS))
        assertFalse(Files.exists(temp.root.toPath().resolve(name), NOFOLLOW_LINKS))
        assertFalse(Files.exists(storage.resolve(name), NOFOLLOW_LINKS))
        assertEquals(installed, installer.downloadedRoc())
        assertNoScratch()
    }

    @Test
    fun rejectsDirectoryAsExecutable() = rejected("does not contain a regular roc") {
        installer(tar(script = null, extra = TarArchiveEntry("roc/", TarConstants.LF_DIR))).install(release, linux)
    }

    @Test
    fun rejectsSymbolicLinkAsExecutable() {
        assumeShell()
        val stage = temp.newFolder().toPath()
        val target = Files.writeString(stage.resolve("other"), good)
        Files.createSymbolicLink(stage.resolve("roc"), target)
        assertThrows("Staging must reject a linked executable", RocReleaseFailure::class.java) {
            findStagedRoc(stage, "roc")
        }
    }

    @Test
    fun rejectsBadTagBeforeDownloadingOrCreatingStorage() {
        val installer = installer { _, _ -> error("Invalid tags must not reach download.") }
        for (tag in listOf("../../../evil", "a/b", "a\\b", "", ".", "..", "a:b", "a b")) {
            rejected("not a safe folder name") { installer.install(release.copy(tag = tag), linux) }
            assertFalse("Invalid tag must not create storage: $tag", Files.exists(storage))
        }
    }

    @Test fun keepsActiveRocAfterFailedVersion() = rejectVersion("#!/bin/sh\nexit 7\n", "code 7")

    @Test fun keepsActiveRocAfterTimeout() = rejectVersion("#!/bin/sh\nwhile :\ndo\n :\ndone\n", "timed out")

    @Test
    fun failedRecordWriteRollsBackNewRelease() {
        Files.createDirectories(storage.resolve("active.properties"))
        rejected("Could not write the downloaded Roc record") { installer(tar()).install(release, linux) }
        Files.list(storage).use { paths ->
            assertEquals(listOf("active.properties"), paths.map { it.fileName.toString() }.toList())
        }
    }

    private fun rejectVersion(bad: String, reason: String) {
        assumeShell()
        var script = good
        val installer = RocInstaller(storage, { asset, stage -> tar(script)(asset, stage) },
            validate = { verifyRocVersion(it, timeoutMs = 500, checkCanceled = {}) })
        val first = installer.install(release, linux)
        script = bad
        rejected(reason) { installer.install(release, linux) }
        assertEquals(first, installer.downloadedRoc())
        assertEquals(good, Files.readString(first.executable))
        script = good
        assertNotEquals(first.executable, installer.install(release, linux).executable)
    }

    @Test
    fun rejectsOverlapAndReleasesGuardAfterCancellationAndDownloadFailure() {
        val entered = CountDownLatch(1)
        val resume = CountDownLatch(1)
        val canceled = ProcessCanceledException()
        var attempt = 0
        val installer = installer { asset, staging ->
            when (++attempt) {
                1 -> {
                    entered.countDown()
                    check(resume.await(10, SECONDS))
                    throw canceled
                }
                2 -> throw IOException("Download failed.")
                else -> tar()(asset, staging)
            }
        }
        val first = FutureTask { assertSame(canceled, assertThrows(ProcessCanceledException::class.java) {
            installer.install(release, linux)
        }) }
        Thread(first).start()
        try {
            assertTrue("First install did not enter the download", entered.await(10, SECONDS))
            val failure = assertThrows("A second install must fail", RocReleaseFailure::class.java) {
                installer.install(release, linux)
            }
            assertTrue(failure.message.orEmpty(), failure.message.orEmpty().contains("already in progress"))
            assertEquals(1, attempt)
        } finally {
            resume.countDown()
            first.get(10, SECONDS)
        }
        assertNoScratch()
        rejected("Could not download Roc") { installer.install(release, linux) }
        assertEquals(installer.install(release, linux), installer.downloadedRoc())
    }

    @Test
    fun rejectsPkwareUnixZipField() {
        val entry = ZipArchiveEntry("unix").apply {
            addExtraField(UnrecognizedExtraField().apply {
                headerId = ZipShort(0x000D)
                localFileDataData = ByteArray(12)
            })
        }
        rejectZip(entry, "contains a link")
    }

    @Test
    fun rejectsAsiUnixZipLink() {
        val entry = ZipArchiveEntry("unix").apply {
            addExtraField(AsiExtraField().apply { linkedFile = "roc.exe" })
        }
        rejectZip(entry, "contains a link")
    }

    @Test
    fun rejectsUnsupportedZipType() =
        rejectZip(ZipArchiveEntry("special").apply { unixMode = 0x11A4 }, "unsupported ZIP entry")

    @Test
    fun rejectsUnreadableZipEntry() = rejected("unsupported ZIP entry") {
        val installer = installer { _, stage ->
            val archive = stage.resolve("verified")
            ZipArchiveOutputStream(archive).use {
                for (name in listOf("unreadable/", "roc.exe")) {
                    it.putArchiveEntry(ZipArchiveEntry(name))
                    it.closeArchiveEntry()
                }
            }
            // Set the directory's compression method in both headers. The archive has no comment.
            val bytes = ByteBuffer.wrap(Files.readAllBytes(archive)).order(LITTLE_ENDIAN)
            val centralDirectory = bytes.getInt(bytes.limit() - 6)
            bytes.putShort(8, ZipMethod.LZMA.code.toShort())
            bytes.putShort(centralDirectory + 10, ZipMethod.LZMA.code.toShort())
            Files.write(archive, bytes.array())
        }
        installer.install(release, windows)
    }

    @Test
    fun rejectsDamagedTarHeaderChecksum() {
        val download = tar()
        rejectsTarMetadata { asset, stage ->
            val archive = download(asset, stage)
            val bytes = GZIPInputStream(Files.newInputStream(archive)).use { it.readAllBytes() }
            // Toggle an octal digit in the header checksum without changing the file data.
            bytes[148] = if (bytes[148] == '0'.code.toByte()) '1'.code.toByte() else '0'.code.toByte()
            GZIPOutputStream(Files.newOutputStream(archive)).use { it.write(bytes) }
            archive
        }
    }

    @Test
    fun rejectsSparseMetadataOnRegularTarEntry() {
        // Each decimal byte count includes the count itself and the newline.
        val paxHeader = "21 GNU.sparse.size=1\n" +
            "26 GNU.sparse.numblocks=1\n" +
            "23 GNU.sparse.offset=1\n" +
            "25 GNU.sparse.numbytes=0\n"
        val download = tar(extra = TarArchiveEntry("sparse", TarConstants.LF_NORMAL), extraPaxHeader = paxHeader)
        rejectsTarMetadata { asset, stage ->
            val archive = download(asset, stage)
            TarArchiveInputStream(GZIPInputStream(Files.newInputStream(archive))).use { tar ->
                assertEquals("roc-platform-tag/roc", tar.nextEntry?.name)
                val entry = checkNotNull(tar.nextEntry)
                assertEquals("sparse", entry.name)
                assertEquals(TarConstants.LF_NORMAL, entry.linkFlag)
                assertTrue(entry.isCheckSumOK)
                assertTrue(entry.isPaxGNUSparse)
                assertArrayEquals(byteArrayOf(0), tar.readAllBytes())
            }
            archive
        }
    }

    @Test fun rejectsTarCharacterDevice() = rejectTarType(TarConstants.LF_CHR)
    @Test fun rejectsTarBlockDevice() = rejectTarType(TarConstants.LF_BLK)
    @Test fun rejectsTarFifo() = rejectTarType(TarConstants.LF_FIFO)
    @Test fun rejectsTarContiguousFile() = rejectTarType(TarConstants.LF_CONTIG)

    @Test fun rejectsBackslashInEntryName() = rejectZipPath("folder/back\\slash")
    @Test fun rejectsControlCharacterInEntryName() = rejectZipPath("folder/control\u0001")
    @Test fun rejectsTrailingDotInEntryName() = rejectZipPath("folder/dot.")
    @Test fun rejectsTrailingSpaceInEntryName() = rejectZipPath("folder/space ")
    @Test fun rejectsWindowsDeviceName() = rejectZipPath("folder/NUL.txt")

    @Test
    fun rejectsExecutableOutsideRecordedRelease() {
        val other = Files.createDirectory(temp.root.toPath().resolve("other"))
        Files.writeString(other.resolve("roc"), good)
        writeRecord("../other/roc")
        assertFailure("invalid executable path") { installer(tar()).downloadedRoc() }
    }

    @Test
    fun rejectsNonNormalizedRecordedExecutable() {
        writeRecord("$fixtureRelease/../roc")
        Files.createDirectory(storage.resolve(fixtureRelease))
        Files.writeString(storage.resolve("roc"), good)

        assertFailure("invalid executable path") { installer(tar()).downloadedRoc() }
    }

    @Test
    fun rejectsLinkedActiveRecord() {
        assumeShell()
        val active = installer(tar()).install(release, linux)
        val record = storage.resolve("active.properties")
        val original = Files.move(record, temp.root.toPath().resolve("valid-record"))
        Files.createSymbolicLink(record, original)

        val failure = assertFailure("Could not read the downloaded Roc record") { installer(tar()).downloadedRoc() }
        assertTrue("Expected an error opening the record link, got ${failure.cause}", failure.cause is IOException)
        assertEquals(good, Files.readString(active.executable))
    }

    @Test
    fun rejectsLinkedRecordedRelease() {
        assumeShell()
        val outside = temp.newFolder().toPath()
        val wrapper = Files.createDirectory(outside.resolve("wrapper"))
        Files.writeString(wrapper.resolve("roc"), good)
        writeRecord("$fixtureRelease/wrapper/roc")
        Files.createSymbolicLink(storage.resolve(fixtureRelease), outside)
        assertFailure("is not a regular file") { installer(tar()).downloadedRoc() }
    }

    @Test
    fun rejectsLinkedRecordedWrapper() {
        assumeShell()
        val outside = temp.newFolder().toPath()
        Files.writeString(outside.resolve("roc"), good)
        writeRecord("$fixtureRelease/wrapper/roc")
        val folder = Files.createDirectory(storage.resolve(fixtureRelease))
        Files.createSymbolicLink(folder.resolve("wrapper"), outside)
        assertFailure("is not a regular file") { installer(tar()).downloadedRoc() }
    }

    @Test
    fun rejectsLinkedRecordedExecutable() {
        assumeShell()
        val target = Files.writeString(temp.root.toPath().resolve("target"), good)
        writeRecord("$fixtureRelease/roc")
        val folder = Files.createDirectory(storage.resolve(fixtureRelease))
        Files.createSymbolicLink(folder.resolve("roc"), target)
        assertFailure("is not a regular file") { installer(tar()).downloadedRoc() }
    }

    @Test
    fun rejectsLinkedStorageBeforeDownloading() {
        assumeShell()
        val outside = temp.newFolder().toPath()
        Files.createSymbolicLink(storage, outside)
        var reachedDownload = false
        val installer = installer { _, _ ->
            reachedDownload = true
            throw IOException("Download must not start.")
        }

        rejected("storage is not a directory") { installer.install(release, linux) }

        assertFalse("Download must not start through a storage link", reachedDownload)
        Files.list(outside).use { assertEquals("No staging through a storage link", 0L, it.count()) }
    }

    @Test
    fun rejectsLinkedWrappedExecutable() {
        assumeShell()
        val stage = temp.newFolder().toPath()
        val target = Files.writeString(stage.resolve("target"), good)
        val wrapper = Files.createDirectory(stage.resolve("wrapper"))
        Files.createSymbolicLink(wrapper.resolve("roc"), target)

        assertThrows("A wrapped executable must not be a link", RocReleaseFailure::class.java) {
            findStagedRoc(stage, "roc")
        }
    }

    @Test
    fun rejectsLinkedWrapperFolder() {
        assumeShell()
        val stage = temp.newFolder().toPath()
        val outside = temp.newFolder().toPath()
        Files.writeString(outside.resolve("roc"), good)
        Files.createSymbolicLink(stage.resolve("wrapper"), outside)

        assertThrows("An executable wrapper must not be a link", RocReleaseFailure::class.java) {
            findStagedRoc(stage, "roc")
        }
    }

    @Test
    fun keepsPublishedReleasesAndEarlierLeftovers() {
        val first = installer(tar()).install(release, linux)
        val stage = Files.createTempDirectory(storage, ".staging-")
        val download = Files.writeString(stage.resolve("download"), "abandoned")
        val temporaryRecord = Files.createTempFile(storage, ".record-", ".tmp")
        Files.writeString(temporaryRecord, "record")
        val unrelated = Files.writeString(storage.resolve("notes"), "keep")

        val second = installer(tar()).install(release.copy(tag = "next"), linux)
        val installer = installer(tar())
        val newest = installer.install(release.copy(tag = "latest"), linux)
        assertEquals(newest, installer.downloadedRoc())
        assertEquals(3, listOf(first, second, newest).map { it.executable }.toSet().size)
        for (installed in listOf(first, second, newest)) {
            assertEquals(good, Files.readString(installed.executable))
        }
        val leftovers = mapOf(download to "abandoned", temporaryRecord to "record", unrelated to "keep")
        for ((path, contents) in leftovers) assertEquals(contents, Files.readString(path))

        val failing = installer { _, _ -> throw IOException("Download failed.") }
        assertFailure("Could not download Roc") { failing.install(release, linux) }
        assertEquals(newest, failing.downloadedRoc())
        for ((path, contents) in leftovers) assertEquals(contents, Files.readString(path))
    }

    @Test
    fun keepsEveryCopyWhenInstallingTheSameTagThreeTimes() {
        val installer = installer(tar())
        val copies = List(3) { installer.install(release, linux) }

        assertEquals(copies.last(), installer.downloadedRoc())
        assertEquals(3, copies.map { it.executable.parent.parent }.toSet().size)
        for (copy in copies) {
            assertEquals(good, Files.readString(copy.executable))
        }
    }

    @Test
    fun keepsEmptyStagingFolderFromEarlierAttempt() {
        Files.createDirectories(storage)
        val earlierStage = Files.createTempDirectory(storage, ".staging-")

        installer(tar()).install(release, linux)
        assertTrue("A successful install must keep earlier staging folders", Files.isDirectory(earlierStage))

        val failing = installer { _, _ -> throw IOException("Download failed.") }
        assertFailure("Could not download Roc") { failing.install(release, linux) }
        assertTrue("A failed install must keep earlier staging folders", Files.isDirectory(earlierStage))
    }

    @Test
    fun readsPreviousRecordAfterReleaseMoveAndNewRecordAfterPublication() {
        val reader = installer(tar())
        val previous = reader.install(release, linux)
        var validated = false
        var checksAfterValidation = 0
        var observed: DownloadedRoc? = null
        val installer = RocInstaller(storage, tar(), validate = { validated = true }, checkCanceled = {
            if (validated && ++checksAfterValidation == 2) {
                Files.list(storage).use { paths ->
                    assertEquals(2L, paths.filter { it.fileName.toString().startsWith("release-") }.count())
                }
                observed = reader.downloadedRoc()
            }
        })

        val installed = installer.install(release.copy(tag = "next"), linux)

        assertEquals(previous, observed)
        assertEquals(installed, reader.downloadedRoc())
        assertEquals(good, Files.readString(installed.executable))
    }

    @Test
    fun replacesActiveRecordWithoutAMissingOrPartialRecord() {
        assumeTrue("This test needs ordered Linux file events", System.getProperty("os.name") == "Linux")
        val installer = installer(tar())
        installer.install(release, linux)
        val changes = mutableMapOf<WatchEvent.Kind<*>, Int>()
        val marker = storage.resolve("watch-end")

        storage.fileSystem.newWatchService().use { watch ->
            storage.register(watch, ENTRY_CREATE, ENTRY_DELETE, ENTRY_MODIFY)
            installer.install(release.copy(tag = "next"), linux)
            // Linux reports directory events in order. The marker follows every install event.
            Files.createFile(marker)
            var sawMarker = false
            while (!sawMarker) {
                val key = checkNotNull(watch.poll(5, SECONDS)) { "Missing install completion marker event" }
                for (event in key.pollEvents()) {
                    assertNotEquals("The watch must retain every event", OVERFLOW, event.kind())
                    if (event.context().toString() == "active.properties") {
                        changes.merge(event.kind(), event.count(), Int::plus)
                    }
                    if (event.kind() == ENTRY_CREATE && event.context().toString() == marker.fileName.toString()) {
                        sawMarker = true
                    }
                }
                assertTrue("The storage watch must stay registered", key.reset())
            }
        }

        assertEquals("The active record must appear once without a write or deletion", mapOf(ENTRY_CREATE to 1), changes)
    }

    @Test
    fun stagingRemovalFailureDoesNotRollBackPublishedRelease() {
        val previous = installer(tar()).install(release, linux)
        val cleanupFailure = IOException("Staging folder is locked.")
        val warnings = mutableListOf<Pair<String, Exception>>()
        var remainingStage: Path? = null
        val installer = RocInstaller(storage, tar(), validate = {}, discard = { stage ->
            assertNotEquals("The record must be visible before staging removal", previous, installer(tar()).downloadedRoc())
            remainingStage = stage
            throw cleanupFailure
        }, warn = { message, error -> warnings.add(message to error) })

        val installed = installer.install(release, linux)

        assertEquals(installed, installer.downloadedRoc())
        val leftover = checkNotNull(remainingStage) { "Install did not attempt staging removal" }
        assertTrue("Failed removal must leave staging in place", Files.isDirectory(leftover, NOFOLLOW_LINKS))
        assertEquals(listOf("Could not remove Roc install path $leftover." to cleanupFailure), warnings)
        deleteRocTree(leftover)
        assertNoScratch()
        assertEquals(installed, installer.downloadedRoc())
    }

    @Test
    fun enforcesReleaseTagLengthBoundary() {
        val installer = installer(tar())
        val edge = "a".repeat(120)
        val accepted = installer.install(release.copy(tag = edge), linux)
        assertEquals(edge, accepted.tag)
        rejected("not a safe folder name") { installer.install(release.copy(tag = edge + "a"), linux) }
        assertEquals(accepted, installer.downloadedRoc())
    }

    @Test
    fun keepsCorruptArchiveReadCause() {
        val installer = installer { _, stage -> Files.writeString(stage.resolve("verified"), "not gzip") }
        val failure = assertFailure("Could not unpack the Roc archive") { installer.install(release, linux) }
        assertTrue("Expected a gzip read error, got ${failure.cause}", failure.cause is ZipException)
        assertNoScratch()
    }

    @Test
    fun keepsProcessStartFailureCause() {
        val installer = RocInstaller(storage, tar(), validate = {
            Files.delete(it)
            verifyRocVersion(it, checkCanceled = {})
        })
        val failure = assertFailure("Could not validate the downloaded Roc") { installer.install(release, linux) }
        assertTrue("Expected an I/O error starting the missing executable, got ${failure.cause}", failure.cause is IOException)
        assertNoScratch()
    }

    @Test
    fun keepsActivationMoveFailureCauseAndPreviousRecord() {
        val previous = installer(tar()).install(release, linux)
        val installer = RocInstaller(storage, tar(), validate = { deleteRocTree(it.parent.parent) })
        val failure = assertFailure("Could not move the validated Roc into storage") { installer.install(release, linux) }
        assertTrue("Expected a missing payload error, got ${failure.cause}", failure.cause is NoSuchFileException)
        assertEquals(previous, installer.downloadedRoc())
        assertNoScratch()
    }

    @Test
    fun keepsOriginalCauseAndSuppressesFailedRollbackCleanup() {
        val downloadFailure = IOException("Download failed.")
        val cleanupFailure = IOException("Staging folder is locked.")
        var remainingStage: Path? = null
        val warnings = mutableListOf<Exception>()
        val installer = RocInstaller(storage, { _, _ -> throw downloadFailure }, discard = {
            remainingStage = it
            throw cleanupFailure
        }, warn = { _, error -> warnings.add(error) })
        val failure = assertFailure("Could not download Roc") { installer.install(release, linux) }

        assertSame("The download error must remain the cause", downloadFailure, failure.cause)
        assertEquals("The cleanup error must be suppressed", listOf(cleanupFailure), failure.suppressed.toList())
        assertEquals(listOf(cleanupFailure), warnings)
        deleteRocTree(checkNotNull(remainingStage))
        assertNoScratch()
    }

    @Test
    fun keepsVersionCheckInterruptionAndRestoresInterruptFlag() {
        assumeShell()
        val script = "#!/bin/sh\nwhile :\ndo\n :\ndone\n"
        val installer = RocInstaller(storage, tar(script), validate = {
            verifyRocVersion(it, checkCanceled = { Thread.currentThread().interrupt() })
        })
        try {
            val failure = assertFailure("Could not validate the downloaded Roc") { installer.install(release, linux) }
            assertTrue("Expected an interrupted version wait, got ${failure.cause}", failure.cause is InterruptedException)
            assertTrue("Installer must restore the interrupt flag", Thread.currentThread().isInterrupted)
        } finally {
            Thread.interrupted()
        }
        assertNoScratch()
    }

    private val fixtureRelease get() = "release-${release.tag}-00000000-0000-4000-8000-000000000000"

    private fun writeRecord(executable: String) {
        Files.createDirectories(storage)
        Files.writeString(storage.resolve("active.properties"),
            "tag=${release.tag}\npublishedAt=${release.publishedAt}\nexecutable=$executable\n")
    }

    private fun rejectsTarMetadata(download: (RocReleaseAsset, Path) -> Path) {
        val active = installer(tar()).install(release, linux)
        val record = storage.resolve("active.properties")
        val original = Files.readString(record)
        val installer = installer(download)
        rejected("unsupported TAR entry") { installer.install(release, linux) }
        assertEquals(original, Files.readString(record))
        assertEquals(active, installer.downloadedRoc())
        assertEquals(good, Files.readString(active.executable))
    }

    private fun rejectTarType(type: Byte) = rejected("unsupported TAR entry") {
        installer(tar(extra = TarArchiveEntry("special", type))).install(release, linux)
    }

    private fun rejectZipPath(name: String) = rejectZip(ZipArchiveEntry(name), "unsafe entry path")

    private fun rejectZip(entry: ZipArchiveEntry, reason: String) = rejected(reason) {
        installer(zipWith {
            it.putArchiveEntry(entry)
            it.closeArchiveEntry()
        }).install(release, windows)
    }

    private fun zipWith(extra: (ZipArchiveOutputStream) -> Unit): (RocReleaseAsset, Path) -> Path = { _, stage ->
        val archive = stage.resolve("verified")
        ZipArchiveOutputStream(archive).use {
            it.putArchiveEntry(ZipArchiveEntry("roc.exe"))
            it.closeArchiveEntry()
            extra(it)
        }
        archive
    }

    private fun installer(download: (RocReleaseAsset, Path) -> Path) =
        RocInstaller(storage, download, checkCanceled = {}, validate = {})

    private fun rejected(reason: String, action: () -> Unit) {
        assertFailure(reason, action)
        assertNoScratch()
    }

    private fun assertFailure(reason: String, action: () -> Unit): RocReleaseFailure {
        val failure = assertThrows("Expected install failure: $reason", RocReleaseFailure::class.java, action)
        assertTrue("Expected '$reason', got '${failure.message}'", failure.message.orEmpty().contains(reason))
        return failure
    }

    private fun assertNoScratch() {
        if (Files.exists(storage)) Files.list(storage).use { paths ->
            val scratch = paths.filter { it.fileName.toString().startsWith(".") }.toList()
            assertFalse("Unexpected installation scratch paths: $scratch", scratch.isNotEmpty())
        }
    }

    private fun assumeShell() = assumeFalse(isWindows())

    private fun isWindows() = System.getProperty("os.name").startsWith("Windows", ignoreCase = true)

    private fun rejectTarLink(type: Byte) = rejected("contains a link") {
        val link = TarArchiveEntry("link", type).apply { linkName = "roc" }
        installer(tar(extra = link)).install(release, linux)
    }

    private fun rejectTarPath(name: String) = rejected("unsafe entry path") {
        installer(tar(extra = TarArchiveEntry(name, true))).install(release, linux)
    }

    private fun tar(
        script: String? = good,
        extra: TarArchiveEntry? = null,
        extraPaxHeader: String? = null,
        longFileMode: Int = TarArchiveOutputStream.LONGFILE_ERROR,
    ): (RocReleaseAsset, Path) -> Path = { _, stage ->
        val archive = stage.resolve("verified")
        TarArchiveOutputStream(GZIPOutputStream(Files.newOutputStream(archive))).use { tar ->
            tar.setLongFileMode(longFileMode)
            if (script != null) {
                val data = script.toByteArray()
                val entry = TarArchiveEntry("roc-platform-tag/roc").apply { size = data.size.toLong() }
                tar.putArchiveEntry(entry)
                tar.write(data)
                tar.closeArchiveEntry()
            }
            if (extra != null) {
                if (extraPaxHeader != null) {
                    val data = extraPaxHeader.toByteArray(Charsets.UTF_8)
                    val header = TarArchiveEntry("PaxHeaders/${extra.name}", TarConstants.LF_PAX_EXTENDED_HEADER_LC)
                        .apply { size = data.size.toLong() }
                    tar.putArchiveEntry(header)
                    tar.write(data)
                    tar.closeArchiveEntry()
                }
                tar.putArchiveEntry(extra)
                tar.closeArchiveEntry()
            }
        }
        archive
    }
}
