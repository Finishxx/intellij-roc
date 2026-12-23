package org.roc.community.roc.install

import com.intellij.notification.Notification
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationType
import com.intellij.notification.Notifications
import com.intellij.openapi.actionSystem.ActionUiKind
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.application.PathManager
import com.intellij.openapi.application.impl.LaterInvocator
import com.intellij.openapi.components.service
import com.intellij.openapi.extensions.ExtensionPointName
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.options.ConfigurationException
import com.intellij.openapi.util.SystemInfo
import com.intellij.testFramework.LoggedErrorProcessor
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.impl.TempDirTestFixtureImpl
import com.intellij.testFramework.replaceService
import com.intellij.util.concurrency.AppExecutorUtil
import com.intellij.util.ui.UIUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.roc.community.roc.RocMessageBundle.message
import org.roc.community.roc.settings.RocUpdateConfigurable
import org.roc.community.roc.settings.RocUpdateSettings
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.time.Instant
import java.util.Properties
import java.util.concurrent.CancellationException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit.SECONDS
import java.util.concurrent.atomic.AtomicBoolean
import javax.swing.JCheckBox

class RocUpdateCheckTest : BasePlatformTestCase() {
    private lateinit var file: Path
    private lateinit var settings: RocUpdateSettings
    private lateinit var active: DownloadedRoc
    private var now = Instant.parse("2026-12-22T00:00:00Z")
    private val release = RocRelease("<new>&", Instant.EPOCH, false, RocReleaseAsset("roc", "", null))
    private val scope = CoroutineScope(SupervisorJob())
    private val offers = CopyOnWriteArrayList<Notification>()
    private val failures = mutableListOf<Exception>()
    private var requests = 0
    private var installs = 0

    override fun createTempDirTestFixture() = TempDirTestFixtureImpl()

    override fun setUp() {
        super.setUp()
        val folder = Path.of(myFixture.tempDirFixture.tempDirPath)
        file = folder.resolve("updates.xml")
        settings = RocUpdateSettings(file)
        val executable = Files.createFile(folder.resolve("roc.exe"))
        assertTrue(executable.toFile().setExecutable(true))
        active = DownloadedRoc("old", now, executable)
    }

    override fun tearDown() {
        try {
            scope.cancel()
        } finally {
            super.tearDown()
        }
    }

    fun testConcurrentTriggersSaveBeforeLookupAndSendOneRequest() {
        val lookupStarted = CountDownLatch(1)
        val finishLookup = CountDownLatch(1)
        val lockedRead = AtomicBoolean()
        val check = checker(
            read = {
                lockedRead.set(Thread.holdsLock(settings))
                active
            },
            lookup = {
                assertFalse("The request must not hold the settings lock", Thread.holdsLock(settings))
                lookupStarted.countDown()
                assertTrue(finishLookup.await(10, SECONDS))
                release
            },
        )
        val executor = Executors.newSingleThreadExecutor()
        val first = executor.submit { runBlocking { check.check() } }
        try {
            assertTrue(lookupStarted.await(10, SECONDS))
            assertTrue("The eligibility read must hold the settings lock", lockedRead.get())
            assertEquals(now, RocUpdateSettings(file).snapshot().lastCheck)
            check.runCheck()
            assertEquals(1, requests)
        } finally {
            finishLookup.countDown()
            executor.shutdown()
            PlatformTestUtil.waitForFuture(first, 10_000)
        }
        assertEquals(1, offers.size)
    }

    fun testFailedLookupWaitsSevenDays() {
        val failure = IOException("Lookup failed")
        val check = checker(lookup = { throw failure })
        check.runCheck()
        now = now.plus(Duration.ofDays(7)).minusNanos(1)
        check.runCheck()
        assertEquals(1, requests)
        assertEquals(listOf(failure), failures)
        now = now.plusNanos(1)
        check.runCheck()
        assertEquals(2, requests)
        assertEquals(now, settings.snapshot().lastCheck)
        assertEmpty(offers)
    }

    fun testFutureSavedTimeAllowsCheck() {
        settings.saveCheckTime(now.plusSeconds(1))
        checker().runCheck()
        assertEquals(1, requests)
        assertEquals(now, settings.snapshot().lastCheck)
    }

    fun testIneligibleTriggersDoNotSaveTime() {
        settings.enabled = false
        checker().runCheck()
        settings.enabled = true
        checker(read = { null }).runCheck()
        checker(read = { active.copy(executable = file.parent) }).runCheck()
        if (!SystemInfo.isWindows) {
            val notExecutable = Files.createFile(file.parent.resolve("not-executable"))
            checker(read = { active.copy(executable = notExecutable) }).runCheck()
        }
        checker(read = { throw IOException("Unreadable record") }).runCheck()
        assertEquals(0, requests)
        assertNull(settings.snapshot().lastCheck)
        assertEmpty(offers)
    }

    fun testFailedTimeSaveSendsNoRequest() {
        val failure = IOException("Save failed")
        checker(save = { throw failure }).runCheck()
        assertEquals(listOf(failure), failures)
        assertEquals(0, requests)
        assertNull(RocUpdateSettings(file).snapshot().lastCheck)
        assertEmpty(offers)
    }

    fun testSameTagSendsNoOffer() {
        checker(read = { active.copy(tag = release.tag) }).runCheck()
        assertEquals(1, requests)
        assertEmpty(offers)
    }

    fun testRecordReplacedDuringLookupSendsNoOffer() {
        checker(lookup = {
            active = active.copy(tag = release.tag)
            release
        }).runCheck()
        assertEquals(1, requests)
        assertEmpty(offers)
    }

    fun testRecordRemovedDuringLookupSendsNoOffer() {
        checker(lookup = {
            Files.delete(active.executable)
            release
        }).runCheck()
        assertEmpty(offers)
    }

    fun testOptOutDuringLookupSendsNoOffer() {
        checker(lookup = {
            settings.enabled = false
            release
        }).runCheck()
        assertEquals(1, requests)
        assertEmpty(offers)
    }

    fun testUnsupportedPlatformOnlyLogs() {
        checker(lookup = { throw RocReleaseFailure.UnsupportedPlatform("Other", "test") }).runCheck()
        assertInstanceOf(failures.single(), RocReleaseFailure.UnsupportedPlatform::class.java)
        assertEmpty(offers)
    }

    fun testCancellationPropagatesWithoutLogging() {
        val canceled = CancellationException()
        for (check in listOf(
            checker(read = { throw canceled }),
            checker(save = { throw canceled }),
            checker(lookup = { throw canceled }),
        )) {
            assertSame(canceled, org.junit.Assert.assertThrows(CancellationException::class.java) { check.runCheck() })
        }
        assertEmpty(failures)
        assertEmpty(offers)
    }

    fun testOfferEscapesTagAndEachActionExpiresOffer() {
        for ((name, install, enabled) in listOf(
            Triple("Later", 0, true),
            Triple("Update Now", 1, true),
            Triple("Do Not Check Again", 1, false),
        )) {
            checker().runCheck()
            val offer = offers.single()
            offers.clear()
            assertEquals("Roc Installation", offer.groupId)
            assertEquals("Roc &lt;new&gt;&amp; is available.", offer.content)
            performAction(offer, name)
            assertTrue(offer.isExpired)
            assertEquals(install, installs)
            assertEquals(enabled, RocUpdateSettings(file).enabled)
            now = now.plus(Duration.ofDays(7))
        }
    }

    fun testWiredPageAndActivityUseApplicationServices() {
        val app = ApplicationManager.getApplication()
        app.replaceService(RocUpdateSettings::class.java, settings, testRootDisposable)
        val extension = Configurable.APPLICATION_CONFIGURABLE.extensionList.single { it.id == "Settings.Roc.Updates" }
        assertEquals("tools", extension.parentId)
        val page = assertInstanceOf(extension.createConfigurable(), RocUpdateConfigurable::class.java)
        try {
            val checkbox = UIUtil.findComponentsOfType(page.createComponent(), JCheckBox::class.java).single()
            page.reset()
            assertTrue(checkbox.isSelected)
            assertFalse(page.isModified)
            settings.enabled = false
            assertFalse(page.isModified)
            page.apply()
            assertFalse(settings.enabled)
            assertFalse(checkbox.isSelected)
            checkbox.isSelected = true
            assertTrue(page.isModified)
            page.reset()
            assertFalse(checkbox.isSelected)
            checkbox.isSelected = true
            page.apply()
            assertTrue(settings.enabled)
            assertFalse(page.isModified)
        } finally {
            page.disposeUIResources()
        }

        app.replaceService(RocUpdateCheck::class.java, checker(lookup = {
            assertFalse(app.isDispatchThread)
            release
        }), testRootDisposable)
        val activity = ExtensionPointName<Any>("com.intellij.postStartupActivity")
            .findExtensionOrFail(RocUpdateActivity::class.java)
        runBlocking { activity.execute(project) }
        PlatformTestUtil.waitWithEventsDispatching("The activity did not start the check", { offers.isNotEmpty() }, 10)
        assertEquals(1, requests)
    }

    fun testOptOutWhileModalSuppressesQueuedOffer() = assertNoStaleOffer { settings.enabled = false }

    fun testRecordReplacementWhileModalSuppressesQueuedOffer() = assertNoStaleOffer {
        active = active.copy(tag = release.tag)
    }

    private fun assertNoStaleOffer(change: () -> Unit) {
        val app = ApplicationManager.getApplication()
        val modal = Any()
        val delivered = installationNotifications()
        val ready = CompletableFuture<Unit>()
        val executor = Executors.newSingleThreadExecutor()
        LaterInvocator.enterModal(modal)
        try {
            val check = checker(notify = ::notifyWithoutUnitTestShortcut)
            val finished = executor.submit {
                runBlocking {
                    launch(start = CoroutineStart.UNDISPATCHED) { check.check() }
                    app.invokeLater({ ready.complete(Unit) }, ModalityState.any())
                }
            }
            try {
                PlatformTestUtil.waitForFuture(ready, 10_000)
                assertEmpty(delivered)
                change()
            } finally {
                LaterInvocator.leaveModal(modal)
                PlatformTestUtil.waitForFuture(finished, 10_000)
                PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()
            }
            assertEmpty(delivered)
            assertEquals(1, requests)
        } finally {
            delivered.forEach(Notification::expire)
            executor.shutdownNow()
        }
    }

    private fun notifyWithoutUnitTestShortcut(notification: Notification) {
        val app = ApplicationManager.getApplication()
        val testMode = app.javaClass.getDeclaredField("myTestModeFlag").apply { isAccessible = true }
        val previous = testMode.getBoolean(app)
        try {
            testMode.setBoolean(app, false)
            assertFalse(app.isUnitTestMode)
            notification.notify(null)
        } finally {
            testMode.setBoolean(app, previous)
        }
    }

    fun testCheckContinuesAfterStartingProjectCloses() {
        val app = ApplicationManager.getApplication()
        val started = CountDownLatch(1)
        val finish = CountDownLatch(1)
        app.replaceService(RocUpdateCheck::class.java, checker(lookup = {
            started.countDown()
            assertTrue(finish.await(10, SECONDS))
            release
        }), testRootDisposable)
        val path = Files.createDirectory(file.parent.resolve("starting-project"))
        Files.createDirectory(path.resolve(".idea"))
        val starting = PlatformTestUtil.loadAndOpenProject(path, testRootDisposable)
        try {
            PlatformTestUtil.waitWithEventsDispatching("The lookup did not start", { started.count == 0L }, 10)
            assertEquals(now, RocUpdateSettings(file).snapshot().lastCheck)
            PlatformTestUtil.forceCloseProjectWithoutSaving(starting)
            assertTrue(starting.isDisposed)
            assertFalse(project.isDisposed)
        } finally {
            finish.countDown()
        }
        PlatformTestUtil.waitWithEventsDispatching("Closing the starting project lost the offer", { offers.isNotEmpty() }, 5)
        assertEquals(1, offers.size)
        assertEquals(1, requests)
        assertEmpty(failures)
    }

    fun testCancelingServiceScopeSuppressesOffer() {
        val started = CountDownLatch(1)
        val finish = CountDownLatch(1)
        checker(lookup = {
            started.countDown()
            assertTrue(finish.await(10, SECONDS))
            release
        }).start()
        val checkJob = scope.coroutineContext[Job]!!.children.single()
        try {
            assertTrue(started.await(10, SECONDS))
            scope.cancel()
        } finally {
            finish.countDown()
        }
        PlatformTestUtil.waitWithEventsDispatching("The check did not stop", { checkJob.isCompleted }, 10)
        assertTrue(checkJob.isCancelled)
        assertEmpty(offers)
        assertEmpty(failures)
    }

    fun testEmptySettingsFileOpensUncheckedAndCanBeRepaired() = assertSettingsCanBeRepaired("")

    fun testTruncatedSettingsFileOpensUncheckedAndCanBeRepaired() =
        assertSettingsCanBeRepaired("<properties><entry key=\"enabled\">false")

    fun testInvalidEnabledOpensUncheckedAndCanBeRepaired() =
        assertSettingsCanBeRepaired(settingsXml("enabled", "maybe"))

    fun testInvalidLastCheckOpensUncheckedAndCanBeRepaired() =
        assertSettingsCanBeRepaired(settingsXml("lastCheck", "yesterday"))

    fun testFolderAtSettingsPathOpensUncheckedAndStaysIntact() {
        Files.createDirectory(file)
        val child = Files.createFile(file.resolve("keep"))
        assertSettingsCanBeRepaired { page, checkbox ->
            assertTrue(Files.isRegularFile(child))
            checkbox.isSelected = true
            org.junit.Assert.assertThrows(ConfigurationException::class.java, page::apply)
            assertFalse(checkbox.isSelected)
            assertTrue(Files.isRegularFile(child))
            Files.move(file, file.resolveSibling("preserved-settings-folder"))
            applyRepair(page, checkbox)
        }
    }

    private fun settingsXml(key: String, value: String): String {
        val output = ByteArrayOutputStream()
        Properties().apply {
            setProperty("enabled", "true")
            setProperty(key, value)
        }.storeToXML(output, null)
        return output.toString(Charsets.UTF_8)
    }

    private fun assertSettingsCanBeRepaired(damaged: String) {
        Files.writeString(file, damaged)
        assertSettingsCanBeRepaired { page, checkbox ->
            assertEquals(damaged, Files.readString(file))
            applyRepair(page, checkbox)
        }
    }

    private fun applyRepair(page: RocUpdateConfigurable, checkbox: JCheckBox) {
        checkbox.isSelected = true
        page.apply()
        assertTrue(checkbox.isSelected)
        assertEquals(RocUpdateSettings.Snapshot(), RocUpdateSettings(file).snapshot())
    }

    private fun assertSettingsCanBeRepaired(verify: (RocUpdateConfigurable, JCheckBox) -> Unit) {
        val warnings = mutableListOf<Throwable?>()
        recordWarnings(RocUpdateSettings::class.java, warnings) {
            withSettingsPage(settings) { page, checkbox ->
                assertFalse(checkbox.isSelected)
                assertFalse(page.isModified)
                assertEquals(RocUpdateSettings.Snapshot(false, null), settings.snapshot())
                checker().runCheck()
                assertEquals(0, requests)
                assertEquals(1, warnings.size)
                verify(page, checkbox)
            }
        }
    }

    fun testFailedOptOutLogsAndShowsError() {
        checker().runCheck()
        val offer = offers.single()
        Files.delete(file)
        Files.createDirectory(file)
        Files.createFile(file.resolve("keep"))
        performAction(offer, "Do Not Check Again")
        assertTrue(offer.isExpired)
        assertTrue(settings.enabled)
        assertInstanceOf(failures.single(), IOException::class.java)
        assertEquals(2, offers.size)
        val error = offers.last()
        assertEquals(NotificationType.ERROR, error.type)
        assertEquals("Roc Installation", error.groupId)
        assertEquals(message("roc.update.save.failed"), error.content)
    }

    fun testFailedPageSaveRestoresCheckbox() {
        val unavailable = RocUpdateSettings(file.resolve("missing-parent.xml"))
        withSettingsPage(unavailable) { page, checkbox ->
            assertTrue(checkbox.isSelected)
            checkbox.isSelected = false
            val failure = org.junit.Assert.assertThrows(ConfigurationException::class.java, page::apply)
            assertEquals(message("roc.update.save.failed"), failure.messageHtml.toString())
            assertTrue(unavailable.enabled)
            assertTrue(checkbox.isSelected)
            assertFalse(page.isModified)
        }
    }

    fun testDefaultSettingsFileIsUnderIdeConfig() {
        val app = ApplicationManager.getApplication()
        assertInstanceOf(app.service<RocUpdateCheck>(), RocUpdateCheck::class.java)
        val storage = RocUpdateSettings::class.java.getDeclaredField("file").apply { isAccessible = true }
        assertEquals(PathManager.getConfigDir().resolve("roc-updates.xml"), storage.get(RocUpdateSettings()))
    }

    fun testDefaultRecordReaderAndLogSinkReportFailedTimeSave() {
        useInstallerWithRecord()
        val received = installationNotifications()
        val unavailable = RocUpdateSettings(file.resolve("updates.xml"))
        val warnings = mutableListOf<Throwable?>()
        recordWarnings(RocUpdateCheck::class.java, warnings) {
            RocUpdateCheck(scope, unavailable, newest = { error("Unexpected lookup") }).runCheck()
        }
        assertInstanceOf(warnings.single(), IOException::class.java)
        assertNull(unavailable.snapshot().lastCheck)
        assertEmpty(received)
    }

    fun testDefaultClockNotificationAndUpdateNow() {
        val app = ApplicationManager.getApplication()
        val installer = useInstallerWithRecord()
        val received = installationNotifications { notification ->
            if (notification.type == NotificationType.INFORMATION) {
                assertTrue(app.isDispatchThread)
                assertEquals(ModalityState.nonModal(), ModalityState.current())
            }
        }
        val before = Instant.now()
        RocUpdateCheck(scope, settings, newest = {
            assertFalse(app.isDispatchThread)
            val saved = RocUpdateSettings(file).snapshot().lastCheck!!
            assertTrue(saved >= before && saved <= Instant.now())
            release
        }).runCheck()
        val offer = received.single()
        val busy = CountDownLatch(1)
        val finish = CountDownLatch(1)
        val held = AppExecutorUtil.getAppExecutorService().submit {
            try {
                installer.install {
                    busy.countDown()
                    assertTrue(finish.await(10, SECONDS))
                    throw CancellationException()
                }
            } catch (_: CancellationException) {
                // The test releases the installer without downloading a release.
            }
        }
        try {
            assertEquals(NotificationType.INFORMATION, offer.type)
            assertTrue(busy.await(10, SECONDS))
            performAction(offer, "Update Now")
            PlatformTestUtil.waitWithEventsDispatching("Update Now did not queue the installer", { received.size == 2 }, 10)
            assertTrue(offer.isExpired)
            val error = received.last()
            assertEquals(NotificationType.ERROR, error.type)
            assertEquals("A Roc install is already in progress.", error.content)
        } finally {
            finish.countDown()
            PlatformTestUtil.waitForFuture(held, 10_000)
            received.forEach(Notification::expire)
        }
    }

    private fun useInstallerWithRecord(): RocInstaller {
        val app = ApplicationManager.getApplication()
        app.replaceService(RocUpdateCheck::class.java, checker(read = { null }), testRootDisposable)
        val storage = Files.createDirectory(file.parent.resolve("installs"))
        val folder = Files.createDirectory(storage.resolve("release-old-00000000-0000-4000-8000-000000000000"))
        val executable = Files.copy(active.executable, folder.resolve("roc.exe"))
        assertTrue(executable.toFile().setExecutable(true))
        Properties().apply {
            setProperty("tag", active.tag)
            setProperty("publishedAt", active.publishedAt.toString())
            setProperty("executable", storage.relativize(executable).joinToString("/"))
        }.let { fields -> Files.newOutputStream(storage.resolve("active.properties")).use { fields.store(it, null) } }
        return RocInstaller(storage, { _, _ -> error("Unexpected download") }).also {
            app.replaceService(RocInstaller::class.java, it, testRootDisposable)
        }
    }

    private fun performAction(offer: Notification, name: String) {
        val action = offer.actions.single { it.templatePresentation.text == name } as NotificationAction
        val event = AnActionEvent.createEvent(action, DataContext.EMPTY_CONTEXT, null, "test", ActionUiKind.NONE, null)
        action.actionPerformed(event, offer)
    }

    private fun installationNotifications(onReceive: (Notification) -> Unit = {}): List<Notification> {
        val received = CopyOnWriteArrayList<Notification>()
        ApplicationManager.getApplication().messageBus.connect(testRootDisposable).subscribe(Notifications.TOPIC, object : Notifications {
            override fun notify(notification: Notification) {
                if (notification.groupId == "Roc Installation") {
                    onReceive(notification)
                    received.add(notification)
                }
            }
        })
        return received
    }

    private fun recordWarnings(type: Class<*>, warnings: MutableList<Throwable?>, action: () -> Unit) {
        LoggedErrorProcessor.executeWith<RuntimeException>(object : LoggedErrorProcessor() {
            override fun processWarn(category: String, message: String, t: Throwable?): Boolean {
                if (category.removePrefix("#") == type.name) warnings.add(t)
                return super.processWarn(category, message, t)
            }
        }, action)
    }

    private fun withSettingsPage(settings: RocUpdateSettings, run: (RocUpdateConfigurable, JCheckBox) -> Unit) {
        val page = RocUpdateConfigurable(settings)
        try {
            val checkbox = UIUtil.findComponentsOfType(page.createComponent(), JCheckBox::class.java).single()
            page.reset()
            run(page, checkbox)
        } finally {
            page.disposeUIResources()
        }
    }

    fun testStateReloadsDefaultAndBothSavedValues() {
        assertEquals(RocUpdateSettings.Snapshot(), RocUpdateSettings(file).snapshot())
        settings.saveCheckTime(now)
        assertEquals(RocUpdateSettings.Snapshot(true, now), RocUpdateSettings(file).snapshot())
        settings.enabled = false
        assertEquals(RocUpdateSettings.Snapshot(false, now), RocUpdateSettings(file).snapshot())
    }

    private fun RocUpdateCheck.runCheck() {
        val result = AppExecutorUtil.getAppExecutorService().submit<Result<Unit>> {
            runCatching { runBlocking { check() } }
        }
        PlatformTestUtil.waitForFuture(result, 10_000).getOrThrow()
    }

    private fun checker(
        read: () -> DownloadedRoc? = { active },
        lookup: () -> RocRelease = { release },
        save: (Instant) -> Unit = settings::saveCheckTime,
        notify: (Notification) -> Unit = offers::add,
    ) = RocUpdateCheck(
        scope, settings, read, { now },
        newest = {
            requests++
            lookup()
        },
        saveCheckTime = save,
        notify = notify,
        queueInstall = { installs++ },
        warn = { _, error -> failures.add(error) },
    )
}
