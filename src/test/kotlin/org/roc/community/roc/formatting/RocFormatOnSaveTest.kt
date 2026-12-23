package org.roc.community.roc.formatting

import com.intellij.application.options.CodeStyle
import com.intellij.application.options.codeStyle.excludedFiles.GlobPatternDescriptor
import com.intellij.codeInsight.actions.VcsFacade
import com.intellij.codeInsight.actions.onSave.FormatOnSaveOptions
import com.intellij.configurationStore.ComponentSerializationUtil
import com.intellij.formatting.FormattingContext
import com.intellij.formatting.service.FormattingNotificationService
import com.intellij.ide.actionsOnSave.impl.ActionsOnSaveFileDocumentManagerListener.ActionOnSave
import com.intellij.ide.actionsOnSave.impl.ActionsOnSaveFileDocumentManagerListener.DocumentUpdatingActionOnSave
import com.intellij.ide.actionsOnSave.impl.ActionsOnSaveManager
import com.intellij.lang.LanguageFormatting
import com.intellij.lang.LanguageFormattingRestriction
import com.intellij.openapi.Disposable
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.IdeActions
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.command.CommandEvent
import com.intellij.openapi.command.CommandListener
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.command.writeCommandAction
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.ex.DocumentEx
import com.intellij.openapi.extensions.ExtensionPointName
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ModuleRootModificationUtil
import com.intellij.openapi.roots.ProjectFileIndex
import com.intellij.openapi.util.SystemInfoRt
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiFile
import com.intellij.psi.codeStyle.ChangedRangesInfo
import com.intellij.testFramework.ExtensionTestUtil
import com.intellij.testFramework.JUnit38AssumeSupportRunner
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.impl.TempDirTestFixtureImpl
import com.intellij.testFramework.replaceService
import com.intellij.util.concurrency.AppExecutorUtil
import kotlinx.coroutines.runBlocking
import org.jdom.Element
import org.junit.Assume.assumeTrue
import org.junit.runner.RunWith
import org.roc.community.roc.RocFileType
import org.roc.community.roc.settings.RocExecutableDiscovery
import org.roc.community.roc.settings.RocHelpTestProbe
import org.roc.community.roc.settings.RocSettings
import java.io.File
import java.nio.file.Files
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Future
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.function.Consumer

@RunWith(JUnit38AssumeSupportRunner::class)
class RocFormatOnSaveTest : BasePlatformTestCase() {
    private val app get() = ApplicationManager.getApplication()
    private val documents get() = FileDocumentManager.getInstance()
    private val document get() = myFixture.editor.document as DocumentEx
    private val file get() = myFixture.file.virtualFile
    private val settings get() = project.service<RocSettings>()
    private val options get() = FormatOnSaveOptions.getInstance(project)
    private val errors = CopyOnWriteArrayList<String>()
    private val saveActions = ExtensionPointName.create<ActionOnSave>("com.intellij.actionOnSave")
    private val runLog get() = scratch("runs")
    private val inputs get() = if (runLog.exists()) runLog.readLines() else emptyList()

    override fun createTempDirTestFixture() = TempDirTestFixtureImpl()

    override fun setUp() {
        super.setUp()
        val (lsp, discovery, path) = Triple(settings.lspEnabled, settings.rocExecutableDiscovery, settings.rocExecutablePath)
        @Suppress("UNCHECKED_CAST")
        val component = options as PersistentStateComponent<Any>
        val state = component.state!!
        disposeOnTearDown(Disposable {
            settings.lspEnabled = lsp
            settings.rocExecutableDiscovery = discovery
            settings.rocExecutablePath = path
            component.loadState(state)
        })
        settings.lspEnabled = false
        settings.rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
        configureOptions()
        project.replaceService(FormattingNotificationService::class.java, object : FormattingNotificationService {
            override fun reportError(groupId: String, displayId: String?, title: String, message: String, vararg actions: AnAction) {
                errors.add(message)
            }

            override fun reportErrorAndNavigate(groupId: String, displayId: String?, title: String, message: String, context: FormattingContext, offset: Int) {
                errors.add(message)
            }
        }, testRootDisposable)
    }

    fun testOneSaveFormatsOnceAndWritesToDisk() {
        configureFile()
        executable()
        save()
        assertSaved("f = 2")
        assertEquals(listOf("f=2"), inputs)
        assertEmpty(errors)
    }

    fun testSelectedRocHashbangFileFormatsOnSave() {
        val header = "#!/usr/bin/env roc\n"
        configureFile("roc-script", header + "f=1", header + "f=2")
        executable("printf '#!/usr/bin/env roc\\nf = 2'")
        save()
        assertSaved(header + "f = 2")
        assertEquals(listOf("#!/usr/bin/env roc", "f=2"), inputs)
        assertEmpty(errors)
    }

    fun testNonRocHashbangFileDoesNotFormatOnSave() {
        val header = "#!/usr/bin/env bash\n"
        configureFile("bash-script", header + "n=1", header + "n=2")
        executable("exit 7")
        save()
        assertSaved(header + "n=2")
        assertEmpty(inputs)
        assertEmpty(errors)
    }

    fun testRocHashbangFileDoesNotFormatOnSaveWithoutRocSelection() {
        configureOptions(rocSelected = false)
        val header = "#!/usr/bin/env roc\n"
        configureFile("roc-script", header + "f=1", header + "f=2")
        executable("exit 7")
        save()
        assertSaved(header + "f=2")
        assertEmpty(inputs)
        assertEmpty(errors)
    }

    fun testCheckboxOffDoesNotFormat() = disabledSave(enabled = false, rocSelected = true)

    fun testRocNotSelectedDoesNotFormat() = disabledSave(enabled = true, rocSelected = false)

    fun testChangedLinesFormatsWholeFile() {
        configureOptions(changedLines = true)
        app.replaceService(VcsFacade::class.java, object : VcsFacade() {
            override fun hasActiveVcss(project: Project): Boolean = true
            override fun getChangedRangesInfo(file: PsiFile) = ChangedRangesInfo(listOf(TextRange(0, 3)), emptyList())
        }, testRootDisposable)
        configureFile(initial = "f=1\ng=3", dirty = "f=2\ng=3")
        executable("printf 'f = 2\ng = 3'")
        save()
        assertSaved("f = 2\ng = 3")
        assertEquals(listOf("f=2", "g=3"), inputs)
        assertEmpty(errors)
    }

    fun testExitOneIsSilentOnSave() {
        configureFile()
        executable("echo 'expected expression' >&2\nexit 1")
        save()
        assertSaved("f=2")
        assertEquals(listOf("f=2"), inputs)
        assertEmpty(errors)
    }

    fun testExitOneIsSilentWithNonUtf8ErrorText() {
        configureFile()
        executable("printf '\\377' >&2\nexit 1")
        save()
        assertSaved("f=2")
        assertEquals(listOf("f=2"), inputs)
        assertEmpty(errors)
    }

    fun testOtherExitReportsOneError() {
        configureFile()
        executable("printf 'f = 2'\nexit 7")
        save()
        assertSaved("f=2")
        assertEquals(listOf("f=2"), inputs)
        assertError("code 7")
    }

    fun testNotificationEscapesFormatterError() {
        replaceSaveAction(RocFormatOnSave(ROC_FORMAT_TIMEOUT, headless = false))
        configureFile()
        executable("printf '%s' '<b>x</b> & \"q\"' >&2\nexit 7")
        save()
        assertSaved("f=2")
        assertEquals(
            listOf("Could not format Roc code: roc fmt exited with code 7. &lt;b&gt;x&lt;/b&gt; &amp; &quot;q&quot;"),
            errors,
        )
    }

    fun testOtherExitReportsOneErrorAfterAnotherSaveActionEditsDocument() {
        configureFile()
        val target = document
        val otherFile = myFixture.addFileToProject("source/other.txt", "before").virtualFile
        val other = documents.getDocument(otherFile)!!
        val started = scratch("started")
        val release = scratch("release")
        executable(
            """
            cd "${'$'}{0%/*}" || exit 3
            : > started
            while [ ! -f release ]; do sleep 0.02; done
            printf 'f = 2'
            exit 7
            """.trimIndent()
        )
        val edited = CompletableFuture<Unit>()
        saveActions.point.registerExtension(object : DocumentUpdatingActionOnSave() {
            override val presentableName = "Edit Roc document"

            override fun isEnabledForProject(project: Project): Boolean = project == this@RocFormatOnSaveTest.project

            override suspend fun updateDocument(project: Project, document: Document) {
                if (document !== other) return
                writeCommandAction(project, presentableName) { target.insertString(target.textLength, "3") }
                edited.complete(Unit)
            }
        }, testRootDisposable)

        try {
            documents.saveAllDocuments()
            PlatformTestUtil.waitWithEventsDispatching("Formatter did not start", started::exists, 10)
            edit(other, "after")
            documents.saveAllDocuments()
            await(edited)
        } finally {
            release.createNewFile()
            awaitSave()
        }
        assertSaved("f=23")
        assertEquals("after", diskText(otherFile))
        assertEquals(listOf("f=2"), inputs)
        assertError("code 7")
    }

    fun testMissingExecutableReportsOneError() {
        val help = RocHelpTestProbe(project, testRootDisposable)
        configureFile()
        val missing = scratch("missing")
        assertFalse(missing.exists())
        settings.rocExecutablePath = missing.path
        save()
        assertSaved("f=2")
        assertError("Fixed path does not name an executable file: ${missing.path}")
        help.finish()
        assertSize(1, help.notifications)
    }

    fun testFormatterLaunchFailureDoesNotOfferRocHelp() {
        val help = RocHelpTestProbe(project, testRootDisposable)
        configureFile()
        val script = File(executable())
        script.writeText("#!/no-such-roc-test-interpreter\n")
        assertEquals(script.path, settings.resolveRocExecutable())
        save()
        assertSaved("f=2")
        assertError("Cannot run program")
        help.finish()
        assertEmpty(help.notifications)
    }

    fun testTimeoutReportsOneError() {
        configureFile()
        // The resolver cannot finish by the zero time limit, even if its worker starts first.
        val release = CountDownLatch(1)
        replaceSaveAction(RocFormatOnSave(Duration.ZERO) {
            release.await()
            error("The resolver must not finish before the timeout")
        })
        try {
            save()
            assertSaved("f=2")
            assertError("did not finish")
        } finally {
            release.countDown()
        }
    }

    fun testRegisteredSaveActionUsesTenSecondTimeout() {
        val action = saveActions.extensionList.filterIsInstance<RocFormatOnSave>().single()
        assertEquals(Duration.ofSeconds(10), action.timeout)
    }

    fun testRegisteredSaveActionWaitsWithTenSecondProcessDeadline() {
        configureFile()
        val waits = CopyOnWriteArrayList<Duration>()
        val taskFactory = RocFormatTaskFactory {
            object : FutureTask<String>({ "f = 2" }) {
                // Record the arguments to the timed wait without waiting for the worker.
                override fun get(timeout: Long, unit: TimeUnit): String {
                    waits.add(Duration.of(timeout, unit.toChronoUnit()))
                    return "f = 2"
                }
            }
        }
        app.replaceService(RocFormatTaskFactory::class.java, taskFactory, testRootDisposable)

        save()

        assertEquals(listOf(Duration.ofSeconds(10)), waits)
        assertSaved("f = 2")
        assertEmpty(errors)
    }

    fun testTypingThenUndoDropsOutputWithoutPlatformCancellation() {
        configureFile()
        val path = executable()
        val started = CompletableFuture<Unit>()
        val release = CountDownLatch(1)
        val action = RocFormatOnSave(Duration.ofMinutes(1)) {
            started.complete(Unit)
            release.await()
            path
        }
        // Invoke the adapter directly so the platform cannot cancel it on typing.
        val target = document
        val pending = background { action.updateDocument(project, target) }
        try {
            await(started)
            val stamp = document.modificationStamp
            val sequence = document.modificationSequence
            myFixture.type('3')
            myFixture.performEditorAction(IdeActions.ACTION_UNDO)
            assertEquals("f=2", document.text)
            assertEquals(stamp, document.modificationStamp)
            assertTrue(document.modificationSequence > sequence)
        } finally {
            release.countDown()
            await(pending)
        }
        assertEquals(listOf("f=2"), inputs)
        assertEquals("f=2", document.text)
        assertEmpty(errors)
    }

    fun testEditAtStartOfWriteCommandDropsOutput() {
        configureFile()
        executable()
        val target = document
        val commandName = RocFormatOnSave().presentableName
        var edited = false
        app.messageBus.connect(testRootDisposable).subscribe(CommandListener.TOPIC, object : CommandListener {
            override fun commandStarted(event: CommandEvent) {
                if (event.project != project || event.commandName != commandName || edited) return
                edited = true
                // The formatter has finished, but its write action has not started.
                app.runWriteAction { target.insertString(target.textLength, "3") }
            }
        })
        save()
        assertTrue("The edit must run at the start of the formatter command", edited)
        assertSaved("f=23")
        assertEquals(listOf("f=2"), inputs)
        assertEmpty(errors)
    }

    fun testTypingCancelsPendingSave() {
        configureFile()
        val started = CompletableFuture<Unit>()
        val interrupted = CompletableFuture<Unit>()
        val release = CountDownLatch(1)
        replaceSaveAction(RocFormatOnSave(Duration.ofMinutes(1)) {
            started.complete(Unit)
            try {
                release.await()
                error("Typing did not cancel the resolver")
            } catch (e: InterruptedException) {
                interrupted.complete(Unit)
                throw e
            }
        })
        try {
            documents.saveAllDocuments()
            await(started)
            myFixture.type('3')
            await(interrupted)
        } finally {
            release.countDown()
            awaitSave()
        }
        assertEquals("f=23", document.text)
        assertEquals("f=2", diskText(file))
        assertTrue(documents.isDocumentUnsaved(document))
        assertEmpty(errors)
    }

    fun testExcludedFileDoesNotFormat() {
        configureFile()
        executable()
        CodeStyle.doWithTemporarySettings(project, CodeStyle.getSettings(project), Consumer {
            it.excludedFiles.setDescriptors(listOf(GlobPatternDescriptor("test.roc")))
            save()
        })
        assertSaved("f=2")
        assertEmpty(inputs)
        assertEmpty(errors)
    }

    fun testStandardSaveSkipsRocAndManualReformatWorks() {
        configureFile()
        executable()
        save()
        assertSaved("f = 2")
        assertEquals(listOf("f=2"), inputs)
        assertFalse(LanguageFormatting.INSTANCE.isAutoFormatAllowed(myFixture.file))

        edit(document, "f=2")
        myFixture.performEditorAction(IdeActions.ACTION_EDITOR_REFORMAT)
        assertEquals("f = 2", document.text)
        assertEquals(listOf("f=2", "f=2"), inputs)
        assertEmpty(errors)
    }

    fun testRegisteredRestrictionAllowsManualFormatting() {
        val restriction = LanguageFormattingRestriction.EP_NAME.extensionList.filterIsInstance<RocFormattingRestriction>().single()
        val rocFile = myFixture.addFileToProject("source/test.roc", "f=1")
        val plainFile = myFixture.addFileToProject("source/test.txt", "text")
        assertFalse(restriction.isAutoFormatAllowed(rocFile))
        assertTrue(restriction.isFormatterAllowed(rocFile))
        assertTrue(restriction.isAutoFormatAllowed(plainFile))
        assertTrue(restriction.isFormatterAllowed(plainFile))
    }

    fun testNonRocDoesNotRunFormatterAndFinalTextReachesDisk() {
        configureFile("test.txt")
        executable("exit 7")
        assertTrue(LanguageFormatting.INSTANCE.isAutoFormatAllowed(myFixture.file))
        observePlainSave()
        assertEmpty(inputs)
        assertEmpty(errors)
    }

    fun testCheckboxOffKeepsSynchronousFinalWrite() {
        configureOptions(enabled = false)
        configureFile("test.txt")
        assertEquals("final text", observePlainSave())
        assertEmpty(errors)
    }

    fun testRocNotSelectedKeepsSynchronousFinalWrite() {
        configureOptions(rocSelected = false)
        configureFile("test.txt")
        assertEquals("final text", observePlainSave())
        assertEmpty(errors)
    }

    private fun observePlainSave(): String {
        val target = document
        val path = file
        val observed = CompletableFuture<String>()
        saveActions.point.registerExtension(object : ActionOnSave() {
            override fun isEnabledForProject(project: Project): Boolean = project == this@RocFormatOnSaveTest.project

            override fun processDocuments(project: Project, documents: Array<Document>) {
                if (target !in documents) return
                edit(target, "final text")
                // The synchronous path writes before returning to the editor event queue.
                app.invokeLater { observed.complete(diskText(path)) }
            }
        }, testRootDisposable)
        save()
        assertSaved("final text")
        return await(observed)
    }

    private fun disabledSave(enabled: Boolean, rocSelected: Boolean) {
        configureOptions(enabled, rocSelected)
        configureFile()
        executable()
        save()
        assertSaved("f=2")
        assertEmpty(inputs)
        assertEmpty(errors)
    }

    private fun configureOptions(enabled: Boolean = true, rocSelected: Boolean = true, changedLines: Boolean = false) {
        val state = Element("state")
        fun option(name: String, value: String) = Element("option").setAttribute("name", name).setAttribute("value", value)
        state.addContent(option("myRunOnSave", enabled.toString()))
        state.addContent(option("myAllFileTypesSelected", "false"))
        state.addContent(option("myFormatOnlyChangedLines", changedLines.toString()))
        val selection = Element("set")
        if (rocSelected) selection.addContent(Element("option").setAttribute("value", RocFileType.name))
        state.addContent(Element("option").setAttribute("name", "mySelectedFileTypes").addContent(selection))
        ComponentSerializationUtil.loadComponentState(options, state)
        assertEquals(enabled, options.isRunOnSaveEnabled)
        assertEquals(rocSelected, options.isFileTypeSelected(RocFileType))
        assertEquals(changedLines, options.isFormatOnlyChangedLines)
    }

    private fun configureFile(name: String = "test.roc", initial: String = "f=1", dirty: String = "f=2") {
        val saved = myFixture.addFileToProject("source/$name", initial).virtualFile
        val index = ProjectFileIndex.getInstance(project)
        if (!index.isInContent(saved)) ModuleRootModificationUtil.addContentRoot(module, saved.parent)
        assertTrue(index.isInContent(saved))
        myFixture.configureFromExistingVirtualFile(saved)
        edit(document, dirty)
        myFixture.editor.caretModel.moveToOffset(dirty.length)
        assertEquals(initial, diskText(saved))
        assertTrue(documents.isDocumentUnsaved(document))
    }

    private fun replaceSaveAction(replacement: RocFormatOnSave) {
        val actions = saveActions.extensionList
        assertSize(1, actions.filterIsInstance<RocFormatOnSave>())
        ExtensionTestUtil.maskExtensions(saveActions, actions.map { if (it is RocFormatOnSave) replacement else it }, testRootDisposable)
    }

    private fun save() {
        documents.saveAllDocuments()
        awaitSave()
    }

    private fun awaitSave() = await(background { ActionsOnSaveManager.getInstance(project).awaitPendingActions() })

    private fun <T> background(block: suspend () -> T): Future<T> =
        AppExecutorUtil.getAppExecutorService().submit<T> { runBlocking { block() } }

    private fun <T> await(future: Future<T>): T = PlatformTestUtil.waitForFuture(future, TimeUnit.MINUTES.toMillis(1))

    private fun assertSaved(text: String) {
        assertEquals(text, document.text)
        assertEquals(text, diskText(file))
        assertFalse(documents.isDocumentUnsaved(document))
    }

    private fun assertError(fragment: String) {
        assertSize(1, errors)
        assertTrue(errors.single(), errors.single().contains(fragment))
    }

    private fun diskText(file: VirtualFile): String = Files.readString(file.toNioPath())

    private fun edit(document: Document, text: String) = WriteCommandAction.runWriteCommandAction(project) { document.setText(text) }

    private fun scratch(name: String): File = File(myFixture.tempDirFixture.tempDirPath, name)

    private fun executable(body: String = "printf 'f = 2'"): String {
        assumeTrue("Fake Roc executables require an executable /bin/sh", !SystemInfoRt.isWindows && File("/bin/sh").canExecute())
        val log = "'${runLog.path.replace("'", "'\"'\"'")}'"
        val script = scratch("roc-fmt").apply {
            writeText("#!/bin/sh\ntest \"$*\" = 'fmt --stdin' || exit 3\ncat >> $log\nprintf '\\n' >> $log\n$body\n")
            assertTrue(setExecutable(true))
        }
        settings.rocExecutablePath = script.path
        return script.path
    }
}
