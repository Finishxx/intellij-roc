package org.roc.community.roc.formatting

import com.intellij.codeInsight.actions.onSave.FormatOnSaveOptions
import com.intellij.formatting.service.FormattingNotificationService
import com.intellij.ide.actionsOnSave.impl.ActionsOnSaveFileDocumentManagerListener.DocumentUpdatingActionOnSave
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.EDT
import com.intellij.openapi.application.readAction
import com.intellij.openapi.application.writeIntentReadAction
import com.intellij.openapi.command.writeCommandAction
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.ex.DocumentEx
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.text.StringUtilRt
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import org.roc.community.roc.RocFileType
import org.roc.community.roc.RocMessageBundle
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.settings.reportRocExecutableFailure
import java.io.IOException
import java.time.Duration

class RocFormatOnSave internal constructor(
    internal val timeout: Duration,
    private val headless: Boolean = ApplicationManager.getApplication().isHeadlessEnvironment,
    private val resolveExecutable: (RocSettings) -> String = RocSettings::resolveRocExecutable,
) : DocumentUpdatingActionOnSave() {
    constructor() : this(ROC_FORMAT_TIMEOUT)

    override val presentableName: String get() = RocMessageBundle.message("roc.format.name")

    override fun isEnabledForProject(project: Project): Boolean {
        val options = FormatOnSaveOptions.getInstance(project)
        return options.isRunOnSaveEnabled && options.isFileTypeSelected(RocFileType)
    }

    override suspend fun updateDocument(project: Project, document: Document) {
        if (document !is DocumentEx) return
        val input = readAction {
            val file = PsiDocumentManager.getInstance(project).getPsiFile(document) ?: return@readAction null
            if (!file.isValid || !canFormatRoc(file)) return@readAction null
            val binding = FileDocumentManager.getInstance().getFile(document) ?: return@readAction null
            Input(file, binding, document.text, document.modificationSequence)
        } ?: return
        val context = currentCoroutineContext()
        val settings = project.service<RocSettings>()
        try {
            val process = RocFormatProcess({ resolveExecutable(settings) }, input.text, timeout)
            val output = StringUtilRt.convertLineSeparators(runInterruptible(Dispatchers.IO) { process.await() })
            if (output == input.text) return
            writeCommandAction(project, presentableName) {
                context.ensureActive()
                if (project.isDisposed || !input.isBoundToValidFile(document)) return@writeCommandAction
                if (document.modificationSequence != input.sequence) return@writeCommandAction
                if (!document.isWritable || document.guardedBlocks.isNotEmpty()) {
                    throw IOException(RocMessageBundle.message("roc.format.read.only"))
                }
                document.setText(output)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e is RocFormatExitException && e.exitCode == 1) return
            withContext(Dispatchers.EDT) {
                writeIntentReadAction {
                    context.ensureActive()
                    if (!project.isDisposed && input.isBoundToValidFile(document)) {
                        FormattingNotificationService.getInstance(project).reportError(
                            ROC_FORMAT_NOTIFICATION_GROUP,
                            presentableName,
                            formatterError(e, headless),
                        )
                        reportRocExecutableFailure(project, e)
                    }
                }
            }
        }
    }

    private data class Input(
        val file: PsiFile,
        val binding: VirtualFile,
        val text: String,
        val sequence: Int,
    ) {
        fun isBoundToValidFile(document: DocumentEx): Boolean =
            file.isValid && binding.isValid &&
                FileDocumentManager.getInstance().getFile(document) == binding
    }
}
