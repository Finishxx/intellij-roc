package org.roc.community.roc.install

import com.intellij.notification.Notification
import com.intellij.notification.NotificationType
import com.intellij.notification.Notifications
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.EmptyProgressIndicator
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.project.Project
import com.intellij.testFramework.LoggedErrorProcessor
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.impl.TempDirTestFixtureImpl
import com.intellij.testFramework.replaceService
import com.intellij.util.concurrency.AppExecutorUtil
import org.roc.community.roc.settings.RocExecutableDiscovery
import org.roc.community.roc.settings.RocExecutableDiscovery.DOWNLOADED
import org.roc.community.roc.settings.RocExecutableDiscovery.PATH
import org.roc.community.roc.settings.RocExecutableDiscovery.SETTINGS
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.settings.RocSettingsState
import org.roc.community.roc.settings.withControlledRocPath
import java.lang.reflect.Proxy
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit.SECONDS
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class RocInstallCommandTest : BasePlatformTestCase() {
    private val notifications = mutableListOf<Notification>()
    private val platform = RocReleasePlatform.LINUX_X64
    private val release = RocRelease("test", Instant.EPOCH, false, RocReleaseAsset("roc", "", null))

    override fun createTempDirTestFixture() = TempDirTestFixtureImpl()

    fun testLookupFailure() {
        val reason = "Could not read the Roc releases from GitHub."
        runInstall(lookup = { throw RocReleaseFailure(reason) })
        assertFailure(reason)
    }

    fun testUnsupportedPlatform() {
        runInstall(detect = { RocReleasePlatform.detect("<OS>", "test") })
        assertFailure("Roc downloads do not support &lt;OS&gt; (test). See https://www.roc-lang.org/install")
    }

    fun testHttpRateLimit() {
        val reason = "GitHub returned HTTP 429."
        runInstall(lookup = { throw RocReleaseFailure(reason) })
        assertFailure(reason)
    }

    fun testOverlap() {
        val storage = Files.createTempDirectory("roc-overlap")
        try {
            lateinit var installer: RocInstaller
            installer = RocInstaller(storage, download = { _, _ ->
                runInstall(install = installer::install)
                throw ProcessCanceledException()
            })
            AppExecutorUtil.getAppExecutorService().submit {
                assertThrows(ProcessCanceledException::class.java) { installer.install(release, platform) }
            }.get()
            assertFailure("A Roc install is already in progress.")
        } finally {
            deleteRocTree(storage)
        }
    }

    fun testOverlapWhileLookingUpRelease() {
        val storage = tempPath("installs")
        useInstaller(storage)
        val lookingUp = CountDownLatch(1)
        val finishLookup = CountDownLatch(1)
        val first = AppExecutorUtil.getAppExecutorService().submit {
            runWithInstaller {
                lookingUp.countDown()
                assertTrue(finishLookup.await(10, SECONDS))
                release
            }
        }

        var secondLookedUp = false
        try {
            assertTrue(lookingUp.await(10, SECONDS))
            runWithInstaller {
                secondLookedUp = true
                release
            }
        } finally {
            finishLookup.countDown()
            first.get(10, SECONDS)
        }

        assertEquals(listOf(NotificationType.ERROR, NotificationType.INFORMATION), notifications.map { it.type })
        assertEquals("A Roc install is already in progress.", notifications.first().content)
        assertFalse(secondLookedUp)
        assertEquals(1L, Files.list(storage).use { paths ->
            paths.filter { it.fileName.toString().startsWith("release-") }.count()
        })
    }

    fun testDefaultNotificationSinkPublishesOnApplicationBus() {
        val received = mutableListOf<Notification>()
        val connection = ApplicationManager.getApplication().messageBus.connect(testRootDisposable)
        connection.subscribe(Notifications.TOPIC, object : Notifications {
            override fun notify(notification: Notification) {
                if (notification.groupId == "Roc Installation") received.add(notification)
            }
        })

        RocInstallCommand.install(detectPlatform = { platform }, newestRelease = { throw RocReleaseFailure("Lookup failed.") })
        PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
        val notification = received.single()
        try {
            assertEquals(NotificationType.ERROR, notification.type)
            assertEquals("Lookup failed.", notification.content)
        } finally {
            notification.expire()
        }
    }

    fun testDefaultSettingsReaderUsesInstallerRecord() {
        val installer = useInstaller(tempPath("installs"))
        val settings = RocSettings(project)
        fun select(choice: RocExecutableDiscovery) = settings.loadState(RocSettingsState().apply {
            lspEnabled = false
            rocExecutableDiscovery = choice
        })
        fun failure() = org.junit.Assert.assertThrows(IllegalStateException::class.java) { settings.resolveRocExecutable() }.message
        withControlledRocPath(tempPath("empty-path")) { path ->
            val rocOnPath = path.createExecutable().toString()
            select(RocExecutableDiscovery.DOWNLOADED)
            assertEquals("No downloaded Roc is installed.", failure())
            val installed = installer.install(release, RocReleasePlatform.WINDOWS_X64)
            if (!Files.isExecutable(installed.executable)) assertTrue(installed.executable.toFile().setExecutable(true))
            assertEquals(installed.executable.toString(), settings.resolveRocExecutable())
            select(RocExecutableDiscovery.PATH)
            assertEquals(rocOnPath, settings.resolveRocExecutable())
            Files.delete(Path.of(rocOnPath))
            assertEquals("roc not found on PATH", failure())
            path.createExecutable()
            select(RocExecutableDiscovery.DOWNLOADED)
            Files.delete(installed.executable)
            assertEquals("The downloaded Roc is missing or not usable.", failure())
        }
    }

    fun testDownloadFailure() = assertInstallFailure("Could not download Roc.")

    fun testChecksumFailure() = assertInstallFailure("The SHA-256 checksum for roc did not match.")

    fun testUnpackingFailureEscapesArchiveEntry() {
        runInstall(install = { _, _ -> throw RocReleaseFailure("Invalid entry: <b>roc</b> & files") })
        assertFailure("Invalid entry: &lt;b&gt;roc&lt;/b&gt; &amp; files")
    }

    fun testVersionCheckFailure() = assertInstallFailure("The downloaded Roc version check timed out.")

    fun testRecordWriteFailure() = assertInstallFailure("Could not write the downloaded Roc record.")

    fun testCancellationReportsNothing() {
        assertThrows(ProcessCanceledException::class.java) {
            runInstall(install = { _, _ -> throw ProcessCanceledException() })
        }
        assertEmpty(notifications)
    }

    fun testCancelledLookupDoesNotReportHttp429() = assertCancelledLookupReportsNothing { 429 }

    fun testCancelledLookupDoesNotReportSocketTimeout() = assertCancelledLookupReportsNothing {
        throw SocketTimeoutException("Request timed out")
    }

    fun testErrorIsLoggedAndReported() {
        val failure = AssertionError("Unexpected install error")
        var logged: Throwable? = null
        LoggedErrorProcessor.executeWith<RuntimeException>(object : LoggedErrorProcessor() {
            override fun processError(category: String, message: String, details: Array<String>, t: Throwable?) =
                if (t === failure) {
                    logged = t
                    Action.NONE
                } else {
                    super.processError(category, message, details, t)
                }
        }) {
            runInstall(install = { _, _ -> throw failure })
        }
        assertFailure("Unexpected install error")
        assertSame(failure, logged)
    }

    fun testRestartFailureDoesNotSkipOtherProjectsOrSuccess() {
        val first = stubProject(disposed = false)
        val second = stubProject(disposed = false)
        val failure = IllegalStateException("Could not request restart")
        val restarted = mutableListOf<Project>()
        var logged: Throwable? = null
        LoggedErrorProcessor.executeWith<RuntimeException>(object : LoggedErrorProcessor() {
            override fun processWarn(category: String, message: String, t: Throwable?): Boolean {
                if (t === failure) logged = t
                return super.processWarn(category, message, t)
            }
        }) {
            runInstall(
                install = { _, _ -> DownloadedRoc(release.tag, Instant.EPOCH, Path.of("roc")) },
                projects = { arrayOf(first, second) },
                restart = {
                    restarted.add(it)
                    if (it === first) throw failure
                },
            )
        }
        assertEquals(2, restarted.size)
        assertSame(first, restarted[0])
        assertSame(second, restarted[1])
        assertSame(failure, logged)
        assertEquals(NotificationType.INFORMATION, notifications.single().type)
    }

    fun testSuccessRestartsOpenProjectsAndEscapesTag() {
        val first = stubProject(disposed = false)
        val disposed = stubProject(disposed = true)
        val last = stubProject(disposed = false)
        val restarted = mutableListOf<Project>()
        runInstall(
            install = { selected, target ->
                assertEquals(release, selected)
                assertEquals(platform, target)
                DownloadedRoc("<tag>&", Instant.EPOCH, Path.of("roc"))
            },
            projects = { arrayOf(first, disposed, last) },
            restart = { restarted.add(it) },
        )

        assertEquals(2, restarted.size)
        assertSame(first, restarted[0])
        assertSame(last, restarted[1])
        val notification = notifications.single()
        assertEquals(NotificationType.INFORMATION, notification.type)
        assertEquals("Installed Roc &lt;tag&gt;&amp;. Select Downloaded Roc in the Roc settings to use it.", notification.content)
    }

    fun testNotificationInstallSelectsDownloadedRocForEachStartingChoice() {
        for (choice in RocExecutableDiscovery.entries) {
            val settings = recoverySettings(choice)
            var active = false
            val other = stubProject(disposed = false)
            runInstall(install = { _, _ ->
                assertEquals(choice, settings.rocExecutableDiscovery)
                active = true
                DownloadedRoc("<tag>&", Instant.EPOCH, Path.of("roc"))
            }, projects = { arrayOf(project, other) }, restart = {
                assertTrue(active)
                assertEquals(DOWNLOADED, settings.rocExecutableDiscovery)
            }, request = RocInstallCommand.NotificationRequest(settings, settings.executableRevision))
            assertEquals("Installed Roc &lt;tag&gt;&amp;. This project uses Downloaded Roc.", notifications.removeLast().content)
        }
    }

    fun testNotificationInstallRespectsExecutableChangeAndChangeBack() {
        val settings = recoverySettings(PATH)
        val installed = DownloadedRoc("test", Instant.EPOCH, Path.of("roc"))
        val hint = "Installed Roc test. Select Downloaded Roc in the Roc settings to use it."
        fun install(edit: () -> Unit) = runInstall(install = { _, _ ->
            edit()
            installed
        }, projects = { emptyArray() }, request = RocInstallCommand.NotificationRequest(settings, settings.executableRevision))

        install {
            settings.rocExecutableDiscovery = SETTINGS
            settings.rocExecutableDiscovery = PATH
        }
        assertEquals(PATH, settings.rocExecutableDiscovery)
        assertEquals(hint, notifications.removeLast().content)
        install {
            settings.rocExecutablePath = "changed"
            settings.rocExecutablePath = null
        }
        assertEquals(PATH, settings.rocExecutableDiscovery)
        assertEquals(hint, notifications.removeLast().content)
        install { settings.update { serverArguments = "new arguments" } }
        assertEquals(DOWNLOADED, settings.rocExecutableDiscovery)
        assertEquals("Installed Roc test. This project uses Downloaded Roc.", notifications.removeLast().content)
    }

    fun testNotificationInstallMessageUsesChoiceAtDisplay() {
        val settings = recoverySettings(PATH)
        val installed = DownloadedRoc("test", Instant.EPOCH, Path.of("roc"))
        runInstall(install = { _, _ -> installed }, projects = { arrayOf(project) }, restart = {
            assertEquals(DOWNLOADED, settings.rocExecutableDiscovery)
            settings.rocExecutableDiscovery = PATH
        }, request = RocInstallCommand.NotificationRequest(settings, settings.executableRevision))
        assertEquals("Installed Roc test. Select Downloaded Roc in the Roc settings to use it.", notifications.single().content)
    }

    fun testFailedCanceledAndClosedNotificationInstallsDoNotSaveAChoice() {
        val settings = recoverySettings(PATH)
        val request = RocInstallCommand.NotificationRequest(settings, settings.executableRevision)
        runInstall(install = { _, _ -> throw RocReleaseFailure("No release.") }, request = request)
        assertFailure("No release.")
        notifications.clear()
        assertThrows(ProcessCanceledException::class.java) {
            runInstall(install = { _, _ -> throw ProcessCanceledException() }, request = request)
        }
        assertEmpty(notifications)
        assertEquals(PATH, settings.rocExecutableDiscovery)
        var closed = false
        val closing = projectStub { closed }
        val closingSettings = RocSettings(closing, { null }, { null })
        runInstall(install = { _, _ ->
            closed = true
            DownloadedRoc("test", Instant.EPOCH, Path.of("roc"))
        }, projects = { emptyArray() }, request = RocInstallCommand.NotificationRequest(closingSettings, 0))
        assertEquals(PATH, closingSettings.rocExecutableDiscovery)
        assertEquals("Installed Roc test. Select Downloaded Roc in the Roc settings to use it.", notifications.single().content)
        assertEquals(PATH, settings.rocExecutableDiscovery)
    }

    fun testPooledNotificationInstallSendsProjectTextOnlyToRequester() {
        val settings = recoverySettings(PATH)
        val folder = Files.createDirectory(tempPath("other"))
        Files.createDirectory(folder.resolve(".idea"))
        val other = PlatformTestUtil.loadAndOpenProject(folder, testRootDisposable)
        val applicationMessages = mutableListOf<Notification>()
        val projectMessages = mutableListOf<Notification>()
        val otherMessages = mutableListOf<Notification>()
        ApplicationManager.getApplication().messageBus.connect(testRootDisposable)
            .subscribe(Notifications.TOPIC, installMessages(applicationMessages))
        project.messageBus.connect(testRootDisposable)
            .subscribe(Notifications.TOPIC, installMessages(projectMessages))
        other.messageBus.connect(testRootDisposable)
            .subscribe(Notifications.TOPIC, installMessages(otherMessages))

        AppExecutorUtil.getAppExecutorService().submit {
            RocInstallCommand.install(
                installAttempt = { DownloadedRoc("test", Instant.EPOCH, Path.of("roc")) },
                openProjects = { emptyArray() },
                request = RocInstallCommand.NotificationRequest(settings, settings.executableRevision),
            )
        }.get(10, SECONDS)
        try {
            PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
            assertEmpty(applicationMessages)
            assertEmpty(otherMessages)
            assertEquals(
                "Installed Roc test. This project uses Downloaded Roc.",
                projectMessages.single().content,
            )
        } finally {
            (applicationMessages + projectMessages + otherMessages).forEach { it.expire() }
        }
    }

    fun testPooledNotificationInstallReadsTheChoiceInTheDisplayStep() {
        val settings = recoverySettings(PATH)
        var deliveredOnUi = false
        AppExecutorUtil.getAppExecutorService().submit {
            RocInstallCommand.install(
                installAttempt = { DownloadedRoc("test", Instant.EPOCH, Path.of("roc")) },
                openProjects = { emptyArray() },
                notify = { offer, target ->
                    deliveredOnUi = ApplicationManager.getApplication().isDispatchThread
                    assertSame(project, target)
                    notifications.add(offer)
                },
                request = RocInstallCommand.NotificationRequest(settings, settings.executableRevision),
            )
        }.get(10, SECONDS)
        assertEquals(DOWNLOADED, settings.rocExecutableDiscovery)
        settings.rocExecutableDiscovery = PATH
        PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
        assertTrue(deliveredOnUi)
        assertEquals("Installed Roc test. Select Downloaded Roc in the Roc settings to use it.", notifications.single().content)
    }

    fun testAbsentAndEmptyPathsHaveTheSameExecutableRevision() {
        val settings = recoverySettings(PATH)
        val revision = settings.executableRevision
        settings.update { rocExecutablePath = null }
        assertNull(settings.rocExecutablePath)
        assertEquals(revision, settings.executableRevision)
        settings.loadState(RocSettingsState().apply { lspEnabled = false })
        assertEquals("", settings.rocExecutablePath)
        assertEquals(revision, settings.executableRevision)
    }

    fun testSaveFailureWarnsAndDoesNotInterruptSuccessfulInstall() {
        val failure = ProcessCanceledException()
        val closing = Proxy.newProxyInstance(Project::class.java.classLoader, arrayOf(Project::class.java)) { _, method, args ->
            if (method.name == "getMessageBus") throw failure
            method.invoke(project, *(args ?: emptyArray()))
        } as Project
        val settings = RocSettings(closing, { null }, { null }).apply {
            loadState(RocSettingsState().apply { lspEnabled = false })
        }
        val events = mutableListOf<String>()
        val first = stubProject(disposed = false)
        val second = stubProject(disposed = false)
        val request = RocInstallCommand.NotificationRequest(settings, settings.executableRevision)
        ApplicationManager.getApplication().messageBus.connect(testRootDisposable)
            .subscribe(RocInstallCommand.FINISHED, RocInstallCommand.Listener { actual, succeeded ->
                if (actual === request) {
                    assertTrue(succeeded)
                    events.add("finished")
                }
            })
        LoggedErrorProcessor.executeWith<RuntimeException>(object : LoggedErrorProcessor() {
            override fun processWarn(category: String, message: String, t: Throwable?): Boolean {
                if (t === failure) events.add("warning")
                return super.processWarn(category, message, t)
            }
        }) {
            runInstall(
                install = { _, _ -> DownloadedRoc("test", Instant.EPOCH, Path.of("roc")) },
                projects = { arrayOf(first, second) },
                restart = { events.add(if (it === first) "first restart" else "second restart") },
                request = request,
            )
        }
        assertEquals(listOf("warning", "finished", "first restart", "second restart"), events)
        assertEquals(NotificationType.INFORMATION, notifications.single().type)
    }

    fun testCancelAfterActivationSkipsTheProjectSaveAndSuccessMessage() {
        val indicator = EmptyProgressIndicator()
        val requestingProject = Proxy.newProxyInstance(Project::class.java.classLoader, arrayOf(Project::class.java)) { _, method, args ->
            if (method.name == "isOpen") indicator.cancel()
            method.invoke(project, *(args ?: emptyArray()))
        } as Project
        val settings = RocSettings(requestingProject, { null }, { null })
        var restarted = false
        RocInstallCommand.install(
            installAttempt = { DownloadedRoc("test", Instant.EPOCH, Path.of("roc")) },
            openProjects = { arrayOf(project) },
            restart = { restarted = true },
            notify = { offer, _ -> notifications.add(offer) },
            indicator = indicator,
            request = RocInstallCommand.NotificationRequest(settings, settings.executableRevision),
        )
        assertTrue(indicator.isCanceled)
        assertEquals(PATH, settings.rocExecutableDiscovery)
        assertTrue(restarted)
        assertEmpty(notifications)
    }

    fun testClosedButNotDisposedRequesterKeepsChoiceAndGetsApplicationHint() {
        var open = true
        val closing = Proxy.newProxyInstance(Project::class.java.classLoader, arrayOf(Project::class.java)) { _, method, _ ->
            when (method.name) {
                "isOpen" -> open
                "isDisposed" -> false
                else -> error("Unexpected call: ${method.name}")
            }
        } as Project
        val settings = RocSettings(closing, { null }, { null })
        val received = mutableListOf<Notification>()
        ApplicationManager.getApplication().messageBus.connect(testRootDisposable)
            .subscribe(Notifications.TOPIC, installMessages(received))
        RocInstallCommand.install(
            installAttempt = {
                open = false
                DownloadedRoc("test", Instant.EPOCH, Path.of("roc"))
            },
            openProjects = { emptyArray() },
            request = RocInstallCommand.NotificationRequest(settings, settings.executableRevision),
        )
        PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
        val offer = received.single()
        try {
            assertEquals(PATH, settings.rocExecutableDiscovery)
            assertEquals("Installed Roc test. Select Downloaded Roc in the Roc settings to use it.", offer.content)
        } finally {
            offer.expire()
        }
    }

    private fun installMessages(received: MutableList<Notification>) = object : Notifications {
        override fun notify(notification: Notification) {
            if (notification.groupId == "Roc Installation") received.add(notification)
        }
    }

    private fun recoverySettings(choice: RocExecutableDiscovery) = RocSettings(project, { null }, { null }).apply {
        loadState(RocSettingsState().apply {
            lspEnabled = false
            rocExecutableDiscovery = choice
        })
        project.replaceService(RocSettings::class.java, this, testRootDisposable)
    }

    private fun assertCancelledLookupReportsNothing(response: () -> Int) {
        val indicator = EmptyProgressIndicator()
        val client = RocReleaseClient(open = { uri ->
            object : HttpURLConnection(uri.toURL()) {
                override fun connect() = Unit
                override fun disconnect() = Unit
                override fun usingProxy() = false
                override fun getResponseCode(): Int {
                    indicator.cancel()
                    return response()
                }
            }
        })
        val failure = runCatching {
            ProgressManager.getInstance().runProcess(Runnable { runInstall(lookup = client::newestRelease) }, indicator)
        }.exceptionOrNull()
        assertTrue(indicator.isCanceled)
        assertEmpty(notifications)
        assertInstanceOf(failure, ProcessCanceledException::class.java)
    }

    private fun tempPath(name: String): Path = Path.of(myFixture.tempDirFixture.tempDirPath, name)

    private fun useInstaller(storage: Path): RocInstaller {
        val installer = RocInstaller(storage, download = { _, staging ->
            staging.resolve("release.zip").also { archive ->
                ZipOutputStream(Files.newOutputStream(archive)).use {
                    it.putNextEntry(ZipEntry("roc.exe"))
                    it.write(byteArrayOf(0))
                    it.closeEntry()
                }
            }
        }, validate = {})
        ApplicationManager.getApplication().replaceService(RocInstaller::class.java, installer, testRootDisposable)
        return installer
    }

    private fun runWithInstaller(lookup: (RocReleasePlatform) -> RocRelease) = RocInstallCommand.install(
        detectPlatform = { RocReleasePlatform.WINDOWS_X64 },
        newestRelease = lookup,
        openProjects = { emptyArray() },
        notify = { offer, _ -> notifications.add(offer) },
    )

    private fun assertInstallFailure(reason: String) {
        runInstall(install = { _, _ -> throw RocReleaseFailure(reason) })
        assertFailure(reason)
    }

    private fun assertFailure(reason: String) {
        val notification = notifications.single()
        assertEquals(NotificationType.ERROR, notification.type)
        assertEquals(reason, notification.content)
    }

    private fun runInstall(
        detect: () -> RocReleasePlatform = { platform },
        lookup: (RocReleasePlatform) -> RocRelease = { release },
        install: (RocRelease, RocReleasePlatform) -> DownloadedRoc = { _, _ -> error("Unexpected install") },
        projects: () -> Array<Project> = { error("Unexpected restart") },
        restart: (Project) -> Unit = { error("Unexpected restart") },
        request: Any? = null,
    ) = RocInstallCommand.install(
        detectPlatform = detect,
        newestRelease = lookup,
        installAttempt = { select ->
            val (release, platform) = select()
            install(release, platform)
        },
        openProjects = projects,
        restart = restart,
        notify = { offer, _ -> notifications.add(offer) },
        request = request,
    )

    private fun stubProject(disposed: Boolean) = projectStub { disposed }

    private fun projectStub(disposed: () -> Boolean): Project = Proxy.newProxyInstance(
        Project::class.java.classLoader, arrayOf(Project::class.java),
    ) { _, method, _ ->
        check(method.name == "isDisposed")
        disposed()
    } as Project
}
