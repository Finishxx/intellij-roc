package org.roc.community.roc.formatting

import com.intellij.application.options.CodeStyle
import com.intellij.formatting.FormattingContext
import com.intellij.formatting.service.AsyncDocumentFormattingService
import com.intellij.formatting.service.AsyncFormattingRequest
import com.intellij.formatting.service.FormattingService.Feature
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ReadAction
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.Document
import com.intellij.openapi.editor.ex.DocumentEx
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.util.text.StringUtil.escapeXmlEntities
import com.intellij.openapi.util.text.StringUtilRt
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiFile
import org.roc.community.roc.RocMessageBundle
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.settings.reportRocExecutableFailure
import org.roc.community.roc.util.RocFileUtil
import java.time.Duration
import java.util.concurrent.CancellationException

internal const val ROC_FORMAT_NOTIFICATION_GROUP = "Roc Formatter"

// The platform sends this message to standard error in headless mode and to a notification in the IDE.
internal fun formatterError(error: Throwable, headless: Boolean): String {
    val detail = error.message ?: error.javaClass.simpleName
    return RocMessageBundle.message("roc.format.failed", if (headless) detail else escapeXmlEntities(detail))
}

internal fun canFormatRoc(file: PsiFile): Boolean =
    RocFileUtil.isRocFile(file.viewProvider.virtualFile) && CodeStyle.isFormattingEnabled(file)

class RocFormattingService internal constructor(
    private val processTimeout: Duration,
    private val headless: Boolean = ApplicationManager.getApplication().isHeadlessEnvironment,
    private val resolveExecutable: (RocSettings) -> String = RocSettings::resolveRocExecutable,
) : AsyncDocumentFormattingService() {
    constructor() : this(ROC_FORMAT_TIMEOUT)

    override fun getFeatures(): Set<Feature> = emptySet()
    override fun canFormat(file: PsiFile): Boolean = canFormatRoc(file)
    override fun getName(): String = RocMessageBundle.message("roc.format.name")
    override fun getNotificationGroupId(): String = ROC_FORMAT_NOTIFICATION_GROUP
    override fun prepareForFormatting(document: Document, formattingContext: FormattingContext) = Unit

    // The platform watchdog includes time spent waiting for the editor write.
    // Only the process deadline should report a timeout.
    override fun getTimeout(): Duration = Duration.ofNanos(Long.MAX_VALUE)

    override fun createFormattingTask(request: AsyncFormattingRequest): FormattingTask? =
        ReadAction.computeBlocking<FormattingTask?, RuntimeException> {
            val file = request.context.containingFile
            val document = PsiDocumentManager.getInstance(file.project).getDocument(file) as? DocumentEx
                ?: return@computeBlocking null
            val input = document.text
            if (request.isQuickFormat || request.formattingRanges != listOf(TextRange(0, input.length))) return@computeBlocking null
            val sequence = document.modificationSequence
            val binding = FileDocumentManager.getInstance().getFile(document)
            val settings = file.project.service<RocSettings>()
            val process = RocFormatProcess({ resolveExecutable(settings) }, input, processTimeout)
            object : FormattingTask {
                @Volatile
                private var cancelled = false

                override fun cancel(): Boolean {
                    cancelled = true
                    process.cancel()
                    return true
                }

                override fun run() {
                    var completed = false
                    fun ready(text: String?) {
                        completed = true
                        request.onTextReady(text)
                    }
                    fun fail(message: String) {
                        completed = true
                        request.onError(name, message)
                    }
                    try {
                        val output = StringUtilRt.convertLineSeparators(process.await())
                        ReadAction.runBlocking<RuntimeException> {
                            when {
                                cancelled || !file.isValid || FileDocumentManager.getInstance().getFile(document) != binding ->
                                    ready(null)
                                !document.isWritable || document.guardedBlocks.isNotEmpty() ->
                                    fail(RocMessageBundle.message("roc.format.read.only"))
                                else -> ready(output.takeIf {
                                    it != input && document.modificationSequence == sequence
                                })
                            }
                        }
                    } catch (_: CancellationException) {
                        // A cancelled request does not report an error.
                    } catch (_: InterruptedException) {
                        Thread.currentThread().interrupt()
                    } catch (e: Throwable) {
                        if (!completed && !cancelled) {
                            fail(formatterError(e, headless))
                            reportRocExecutableFailure(file.project, e)
                        }
                        if (e !is Exception) throw e
                    } finally {
                        if (!completed) ready(null)
                    }
                }
            }
        }
}
