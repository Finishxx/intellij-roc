package org.roc.community.roc.formatting

import com.intellij.application.options.CodeStyle
import com.intellij.application.options.codeStyle.excludedFiles.GlobPatternDescriptor
import com.intellij.codeInsight.template.TemplateManager
import com.intellij.formatting.FormattingContext
import com.intellij.formatting.service.AsyncDocumentFormattingService
import com.intellij.formatting.service.AsyncFormattingRequest
import com.intellij.formatting.service.FormattingNotificationService
import com.intellij.formatting.service.structuredAsyncDocumentFormattingScope
import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.openapi.Disposable
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.IdeActions
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.EDT
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.ex.DocumentEx
import com.intellij.openapi.util.SystemInfoRt
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.vfs.VfsUtilCore
import com.intellij.testFramework.JUnit38AssumeSupportRunner
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.impl.TempDirTestFixtureImpl
import com.intellij.testFramework.replaceService
import com.intellij.util.concurrency.AppExecutorUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertThrows as expectThrows
import org.junit.Assume.assumeTrue
import org.junit.runner.RunWith
import org.roc.community.roc.lsp.RocServerDescriptor
import org.roc.community.roc.settings.RocExecutableDiscovery
import org.roc.community.roc.settings.RocHelpTestProbe
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.settings.RocSettingsState
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.time.Duration
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermission
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.function.Consumer

@RunWith(JUnit38AssumeSupportRunner::class)
class RocFormattingTest : BasePlatformTestCase() {
    private val errors = CopyOnWriteArrayList<String>()
    private lateinit var platformNotifications: FormattingNotificationService
    private val settings get() = project.service<RocSettings>()
    private val document get() = myFixture.editor.document
    private val context get() = FormattingContext.create(myFixture.file, CodeStyle.getSettings(myFixture.file))

    override fun createTempDirTestFixture() = TempDirTestFixtureImpl()

    override fun setUp() {
        super.setUp()
        val (enabled, discovery, path) = Triple(settings.lspEnabled, settings.rocExecutableDiscovery, settings.rocExecutablePath)
        disposeOnTearDown(Disposable {
            settings.lspEnabled = enabled
            settings.rocExecutableDiscovery = discovery
            settings.rocExecutablePath = path
        })
        settings.lspEnabled = false
        settings.rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
        platformNotifications = FormattingNotificationService.getInstance(project)
        project.replaceService(FormattingNotificationService::class.java, object : FormattingNotificationService {
            override fun reportError(groupId: String, displayId: String?, title: String, message: String, vararg actions: AnAction) {
                errors.add(message)
            }

            override fun reportErrorAndNavigate(groupId: String, displayId: String?, title: String, message: String, context: FormattingContext, offset: Int) {
                errors.add(message)
            }
        }, testRootDisposable)
    }

    fun testReformatReadsDirtyTextWithoutSaving() {
        configure()
        script("""
            test "$*" = "fmt --stdin" || exit 3
            test "$(cat)" = "f=12" || exit 4
            printf 'f = 12'
        """)
        myFixture.type('2')
        reformat()
        assertEquals("f = 12", document.text)
        assertEquals("f=1", VfsUtilCore.loadText(myFixture.file.virtualFile))
        assertEmpty(errors)
    }

    fun testSyntaxError() = fails("expected expression") { script("echo 'expected expression' >&2\nexit 1") }
    fun testMissingExecutable() {
        val help = RocHelpTestProbe(project, testRootDisposable)
        fails("Fixed path does not name an executable file:") { settings.rocExecutablePath = scratch("missing").path }
        await {
            help.finish()
            help.notifications.size == 1
        }
    }
    fun testFormatterLaunchFailureDoesNotOfferRocHelp() {
        val help = RocHelpTestProbe(project, testRootDisposable)
        fails("Cannot run program") {
            val script = script("exit 0")
            script.writeText("#!/no-such-roc-test-interpreter\n")
            assertEquals(script.path, settings.resolveRocExecutable())
        }
        help.finish()
        assertEmpty(help.notifications)
    }

    fun testNotRunnableExecutable() = fails("Fixed path does not name an executable file:") {
        val executable = script("exit 0").toPath()
        val permissions = Files.getPosixFilePermissions(executable)
        Files.setPosixFilePermissions(executable, permissions.filterNot {
            it in setOf(PosixFilePermission.OWNER_EXECUTE, PosixFilePermission.GROUP_EXECUTE, PosixFilePermission.OTHERS_EXECUTE)
        }.toSet())
        assertTrue(Files.isRegularFile(executable))
        assertFalse(Files.isExecutable(executable))
    }
    fun testNonzeroExitWithOutput() = fails("code 7") { script("printf 'f = 1'\nexit 7") }
    fun testNotificationEscapesFormatterError() {
        configure()
        script("printf '%s' '<b>x</b> & \"q\"' >&2\nexit 7")
        RocFormattingService(ROC_FORMAT_TIMEOUT, headless = false)
            .formatDocument(document, listOf(myFixture.file.textRange), context, false, false)
        assertEquals("f=1", document.text)
        assertEquals(
            listOf("Could not format Roc code: roc fmt exited with code 7. &lt;b&gt;x&lt;/b&gt; &amp; &quot;q&quot;"),
            errors,
        )
    }

    fun testHeadlessFormatterReportsRawError() {
        assertTrue(ApplicationManager.getApplication().isHeadlessEnvironment)
        configure()
        script("printf '%s' '<x> &' >&2\nexit 7")
        project.replaceService(FormattingNotificationService::class.java, platformNotifications, testRootDisposable)
        val output = ByteArrayOutputStream()
        val previous = System.err
        PrintStream(output, true, Charsets.UTF_8).use {
            try {
                System.setErr(it)
                reformat()
            } finally {
                System.setErr(previous)
            }
        }
        val text = output.toString(Charsets.UTF_8)
        assertTrue(text, text.contains("Could not format Roc code: roc fmt exited with code 7. <x> &"))
        assertFalse(text, text.contains("&lt;x&gt; &amp;"))
    }

    fun testFormatterDoesNotFallBackToPath() = fails("No downloaded Roc is installed.") {
        val isolated = RocSettings(project, downloadedRoc = { null }, findOnPath = { error("Unexpected PATH lookup") })
        isolated.loadState(RocSettingsState().apply {
            lspEnabled = false
            rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED
        })
        project.replaceService(RocSettings::class.java, isolated, testRootDisposable)
    }

    fun testUntrustedFormatterDoesNotStartFixedPath() {
        val trusted = TrustedProjects.isProjectTrusted(project)
        try {
            fails("Trust the project before using the fixed path.") {
                script("printf 'unexpected'")
                TrustedProjects.setProjectTrusted(project, false)
            }
        } finally {
            TrustedProjects.setProjectTrusted(project, trusted)
        }
    }

    fun testEmptyOutputForFileWithText() = fails("returned no text") { script("cat >/dev/null") }
    fun testWhitespaceOutputForFileWithText() = fails("returned no text") { script("cat >/dev/null\nprintf ' \\n'") }

    fun testServerCommandLine() {
        val executable = scratch("test path roc").apply {
            writeText("")
            assertTrue(setExecutable(true))
        }
        settings.rocExecutablePath = executable.path
        assertEquals(listOf(executable.path, "experimental-lsp"), RocServerDescriptor(project).createCommandLine().getCommandLineList(null))
    }

    fun testBlankFile() {
        configure("   ")
        script("cat >/dev/null")
        reformat()
        assertEquals("", document.text)
        assertEmpty(errors)
    }

    fun testWhitespaceOutputForBlankFile() {
        configure("   ")
        script("cat >/dev/null\nprintf '\\n'")
        reformat()
        assertEquals("\n", document.text)
        assertEmpty(errors)
    }

    fun testExcludedFile() {
        configure()
        script("exit 7")
        CodeStyle.doWithTemporarySettings(project, CodeStyle.getSettings(project), Consumer {
            it.excludedFiles.setDescriptors(listOf(GlobPatternDescriptor("test.roc")))
            assertFalse(RocFormattingService().canFormat(myFixture.file))
            reformat()
        })
        assertEquals("f=1", document.text)
        assertEmpty(errors)
    }

    fun testSelection() {
        configure("<selection>f</selection>=1")
        script("exit 7")
        reformat()
        assertEquals("f=1", document.text)
        assertEmpty(errors)
    }

    fun testWholeFileSelection() {
        configure("<selection>f=1</selection>")
        script("cat >/dev/null\nprintf 'f = 1'")
        reformat()
        assertEquals("f = 1", document.text)
        assertEmpty(errors)
    }

    fun testWholeFileLiveTemplate() {
        configure("")
        script("cat >/dev/null\nexit 7")
        val manager = TemplateManager.getInstance(project)
        val template = manager.createTemplate("", "").apply {
            addTextSegment("f=1")
            isToReformat = true
        }
        WriteCommandAction.runWriteCommandAction(project) { manager.startTemplate(myFixture.editor, template) }
        assertEquals("f=1", document.text)
        assertSize(1, errors)
    }

    fun testTypingDuringFormat() = stale("f=12") { myFixture.type('2') }
    fun testCancelledFormat() = stale("f=1") { assertTrue(it.cancel()) }

    fun testUndoDuringFormat() = stale("f=1", before = { myFixture.type('2') }) {
        myFixture.performEditorAction(IdeActions.ACTION_UNDO)
    }

    fun testRedoDuringFormat() = stale("f=12", before = {
        myFixture.type('2')
        myFixture.performEditorAction(IdeActions.ACTION_UNDO)
    }) { myFixture.performEditorAction(IdeActions.ACTION_REDO) }

    fun testTypingThenUndoDuringFormat() = stale("f=1") {
        val doc = document as DocumentEx
        val initialStamp = doc.modificationStamp
        val initialSequence = doc.modificationSequence
        myFixture.type('2')
        myFixture.performEditorAction(IdeActions.ACTION_UNDO)
        assertEquals(initialStamp, doc.modificationStamp)
        assertTrue(doc.modificationSequence > initialSequence)
    }

    fun testFailureDuringTyping() = stale("f=12", failure = "code 7") { myFixture.type('2') }

    fun testFailureDuringUndo() = stale("f=1", before = { myFixture.type('2') }, failure = "code 7") {
        myFixture.performEditorAction(IdeActions.ACTION_UNDO)
    }

    fun testDocumentBecomesReadOnly() {
        try {
            stale("f=1", applicationError = "read-only text") { document.setReadOnly(true) }
        } finally {
            document.setReadOnly(false)
        }
    }

    fun testDocumentGetsGuardedBlock() {
        try {
            stale("f=1", applicationError = "read-only text") { document.createGuardedBlock(0, 1) }
        } finally {
            (document as DocumentEx).guardedBlocks.toList().forEach(document::removeGuardedBlock)
        }
    }

    fun testTaskCompletesBeforeRethrowingError() {
        configure()
        val error = LinkageError("test error")
        val started = CountDownLatch(1)
        val edited = CountDownLatch(1)
        val service = RocFormattingService(Duration.ofSeconds(10)) {
            started.countDown()
            check(edited.await(5, TimeUnit.SECONDS))
            throw error
        }
        val request = TestRequest()
        val future = AppExecutorUtil.getAppExecutorService().submit(task(service, request))
        try {
            assertTrue(started.await(5, TimeUnit.SECONDS))
            myFixture.type('2')
        } finally {
            edited.countDown()
        }
        val thrown = expectThrows(ExecutionException::class.java) { future.get(5, TimeUnit.SECONDS) }
        assertSame(error, thrown.cause)
        assertEquals("f=12", document.text)
        assertTrue(errors.toString(), errors.single().contains("test error"))
        assertEquals("not called", request.output)
    }

    fun testTimeoutKeepsText() {
        configure()
        val started = scratch("started")
        script("cat >/dev/null\necho $$ > '${started.path}'\nexec sleep 30")
        try {
            directFormat(Duration.ofSeconds(2))
            val pid = processIds(started).single()
            await { !isAlive(pid) }
            PlatformTestUtil.dispatchAllEventsInIdeEventQueue()
            assertEquals("f=1", document.text)
            assertTrue(errors.single().contains("did not finish"))
        } finally {
            killMarkedProcesses(started)
        }
    }

    fun testTimeoutKillsFormatterAndItsChild() {
        configure()
        val started = runningScript()
        try {
            directFormat(Duration.ofSeconds(2))
            val (launcher, child) = processIds(started)
            await { !isAlive(launcher) && !isAlive(child) }
            assertEquals("f=1", document.text)
            assertTrue(errors.single().contains("did not finish"))
        } finally {
            killMarkedProcesses(started)
        }
    }

    fun testWrapperExitReportsEmptyOutputWithoutWaiting() = wrapperExit("", "f=1", "returned no text")

    fun testSuccessfulWrapperExitAppliesOutputWithoutWaiting() = wrapperExit("printf 'f = 1'", "f = 1")

    fun testSecondReformatCancelsFirstAndItsChild() {
        configure()
        val started = runningScript()
        try {
            asyncFormatting {
                reformat()
                val (launcher, child) = processIds(started)
                assertTrue(isAlive(launcher))
                assertTrue(isAlive(child))
                reformat()
                await { !isAlive(launcher) && !isAlive(child) }
            }
            await {
                PlatformTestUtil.dispatchAllEventsInIdeEventQueue()
                document.text == "f = 1"
            }
            assertEmpty(errors)
        } finally {
            killMarkedProcesses(started)
        }
    }

    fun testPlatformWatchdogDoesNotLimitEditorWrite() {
        assertEquals(Duration.ofNanos(Long.MAX_VALUE), AsyncDocumentFormattingService.getTimeout(RocFormattingService()))
    }

    fun testDelayedWriteDoesNotReportTimeout() {
        configure()
        val finished = scratch("finished")
        script("cat >/dev/null\nprintf 'f = 1'\ntouch '${finished.path}'")
        asyncFormatting {
            directFormat(Duration.ofSeconds(10))
            await { finished.exists() }
            Thread.sleep(1200)
            assertEquals("f=1", document.text)
        }
        assertEquals("f = 1", document.text)
        assertEmpty(errors)
    }

    private fun asyncFormatting(onEditorThread: () -> Unit) {
        val property = "intellij.async.formatting.ignoreHeadless"
        val previous = System.setProperty(property, "true")
        try {
            val future = AppExecutorUtil.getAppExecutorService().submit {
                runBlocking {
                    structuredAsyncDocumentFormattingScope {
                        withContext(Dispatchers.EDT) { onEditorThread() }
                    }
                }
            }
            PlatformTestUtil.waitForFuture(future, 10000)
        } finally {
            if (previous == null) System.clearProperty(property) else System.setProperty(property, previous)
        }
    }

    private fun runningScript(): File {
        val started = scratch("started")
        script("""
            cat >/dev/null
            if test -f '${started.path}'
            then
                printf 'f = 1'
                exit 0
            fi
            sleep 30 &
            echo "$$ $!" > '${started.path}'
            wait
        """)
        return started
    }

    private fun wrapperExit(printOutput: String, expected: String, failure: String? = null) {
        configure()
        val started = scratch("started")
        script("""
            cat >/dev/null
            $printOutput
            sleep 30 &
            echo "$$ $!" > '${started.path}'
            exit 0
        """)
        try {
            val start = System.nanoTime()
            reformat()
            assertEquals(expected, document.text)
            if (failure == null) assertEmpty(errors)
            else assertTrue(errors.toString(), errors.single().contains(failure))
            assertTrue("Formatting must finish well before its 10-second time limit",
                System.nanoTime() - start < TimeUnit.SECONDS.toNanos(5))
            val (launcher, _) = processIds(started)
            assertFalse(isAlive(launcher))
        } finally {
            killMarkedProcesses(started)
        }
    }

    private fun processIds(marker: File): List<Long> {
        await { marker.exists() && marker.length() > 0 }
        return marker.readText().trim().split(' ').map(String::toLong)
    }

    private fun isAlive(pid: Long) = ProcessHandle.of(pid).map { it.isAlive }.orElse(false)

    private fun killMarkedProcesses(marker: File) {
        if (marker.exists()) {
            marker.readText().trim().split(' ').mapNotNull(String::toLongOrNull).forEach {
                ProcessHandle.of(it).ifPresent { process -> process.destroyForcibly() }
            }
        }
    }

    private fun stale(
        expected: String,
        before: () -> Unit = {},
        failure: String? = null,
        applicationError: String? = null,
        during: (AsyncDocumentFormattingService.FormattingTask) -> Unit,
    ) {
        configure()
        before()
        val ready = scratch("ready")
        val release = scratch("release")
        script("""
            cat >/dev/null
            touch '${ready.path}'
            while test ! -f '${release.path}'
            do
                sleep 0.02
            done
            ${if (failure == null) "printf 'f = 42'" else "exit 7"}
        """)
        val request = TestRequest()
        val task = task(RocFormattingService(), request)
        val future = AppExecutorUtil.getAppExecutorService().submit(task)
        try {
            await { ready.exists() }
            during(task)
        } finally {
            release.createNewFile()
        }
        PlatformTestUtil.waitForFuture(future, 5000)
        assertEquals(expected, document.text)
        val message = failure ?: applicationError
        if (message == null) {
            assertNull(request.output)
            assertEmpty(errors)
        } else {
            assertTrue(errors.toString(), errors.single().contains(message))
            assertEquals("not called", request.output)
        }
    }

    private fun task(service: RocFormattingService, request: TestRequest) =
        AsyncDocumentFormattingService.createFormattingTask(service, request)!!

    private inner class TestRequest : AsyncFormattingRequest {
        var output: String? = "not called"
        override fun getContext() = this@RocFormattingTest.context
        override fun getDocumentText() = document.text
        override fun getFormattingRanges() = listOf(TextRange(0, document.textLength))
        override fun getIOFile(): File? = null
        override fun isQuickFormat() = false
        override fun canChangeWhitespaceOnly() = false
        override fun onTextReady(updatedText: String?) { output = updatedText }
        override fun onError(title: String, message: String) { errors.add(message) }
        override fun onError(title: String, message: String, offset: Int) { errors.add(message) }
    }

    private fun fails(message: String, setup: () -> Unit) {
        configure()
        setup()
        reformat()
        assertEquals("f=1", document.text)
        assertTrue(errors.toString(), errors.single().contains(message))
    }

    private fun directFormat(timeout: Duration) {
        RocFormattingService(timeout)
            .formatDocument(document, listOf(myFixture.file.textRange), context, false, false)
    }

    private fun configure(text: String = "f=1<caret>") = myFixture.configureByText("test.roc", text)
    private fun reformat() = myFixture.performEditorAction(IdeActions.ACTION_EDITOR_REFORMAT)
    private fun scratch(name: String): File = File(File(myFixture.tempDirFixture.tempDirPath), name)
    private fun script(body: String): File = scratch("roc-fmt").apply {
        assumeTrue("Fake Roc executables require an executable /bin/sh", !SystemInfoRt.isWindows && File("/bin/sh").canExecute())
        parentFile.mkdirs()
        writeText("#!/bin/sh\n" + body.trimIndent() + "\n")
        assertTrue(setExecutable(true))
        settings.rocExecutablePath = path
    }

    private fun await(condition: () -> Boolean) {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (!condition() && System.nanoTime() < deadline) Thread.sleep(10)
        assertTrue("Timed out waiting for the formatter", condition())
    }
}
