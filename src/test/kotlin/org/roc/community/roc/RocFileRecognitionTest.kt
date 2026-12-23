package org.roc.community.roc

import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.fileTypes.PlainTextFileType
import com.intellij.openapi.fileTypes.UnknownFileType
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.platform.lsp.api.LspServerDescriptor
import com.intellij.platform.lsp.api.LspServerSupportProvider
import com.intellij.platform.lsp.api.customization.LspFoldingRangeDisabled
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.impl.TempDirTestFixtureImpl
import org.roc.community.roc.colors.RocColor
import org.roc.community.roc.colors.RocHighlighter
import org.roc.community.roc.formatting.RocFormattingRestriction
import org.roc.community.roc.formatting.RocFormattingService
import org.roc.community.roc.lsp.RocLspServerSupportProvider
import org.roc.community.roc.lsp.RocServerDescriptor
import org.roc.community.roc.lsp.canStartRocServer
import org.roc.community.roc.psi.RocTypes
import org.roc.community.roc.util.RocFileUtil

class RocFileRecognitionTest : BasePlatformTestCase() {
    override fun createTempDirTestFixture() = TempDirTestFixtureImpl()

    fun testAllFeaturesRecognizeTheSameHashbangFiles() {
        val roc = myFixture.addFileToProject("roc-script", "#!/usr/bin/env roc\nf = 1\n")
        val bash = myFixture.addFileToProject("bash-script", "#!/usr/bin/env bash\nf=1\n")
        val descriptor = RocServerDescriptor(project)
        val provider = RocLspServerSupportProvider()
        val formatter = RocFormattingService()
        val restriction = RocFormattingRestriction()
        assertTrue(canStartRocServer(project))
        var starts = 0
        val starter = object : LspServerSupportProvider.LspServerStarter {
            override fun ensureServerStarted(descriptor: LspServerDescriptor) {
                assertSame(LspFoldingRangeDisabled, descriptor.lspCustomization.foldingRangeCustomizer)
                starts++
            }
        }

        for ((file, expectedRoc) in listOf(roc to true, bash to false)) {
            val virtualFile = file.virtualFile
            assertEquals(expectedRoc, virtualFile.fileType == RocFileType)
            assertEquals(expectedRoc, RocFileUtil.isRocFile(virtualFile))
            val highlighter = SyntaxHighlighterFactory.getSyntaxHighlighter(file.language, project, virtualFile)
            assertEquals(expectedRoc, highlighter is RocHighlighter)
            assertEquals(expectedRoc, descriptor.isSupportedFile(virtualFile))
            assertEquals(expectedRoc, formatter.canFormat(file))
            assertEquals(!expectedRoc, restriction.isAutoFormatAllowed(file))
            provider.fileOpened(project, virtualFile, starter)
            assertEquals(1, starts)
        }

        val highlighter = SyntaxHighlighterFactory.getSyntaxHighlighter(roc.language, project, roc.virtualFile)
        val lexer = highlighter.highlightingLexer
        lexer.start(roc.text)
        assertSame(RocTypes.COMMENT, lexer.tokenType)
        assertEquals("#!/usr/bin/env roc", roc.text.substring(lexer.tokenStart, lexer.tokenEnd))
        assertEquals(listOf(RocColor.COMMENT.textAttributesKey), highlighter.getTokenHighlights(lexer.tokenType!!).toList())
        assertInstanceOf(roc.findElementAt(0), PsiComment::class.java)
        assertEmpty(PsiTreeUtil.findChildrenOfType(roc, PsiErrorElement::class.java))
    }

    fun testLanguageIdForHashbangAndRocExtension() {
        val descriptor = RocServerDescriptor(project)
        val script = myFixture.addFileToProject("roc-script", "#!/usr/bin/env roc\nf = 1\n")
        val source = myFixture.addFileToProject("source.roc", "f = 1\n")
        assertEquals("roc", descriptor.getLanguageId(source.virtualFile))
        assertEquals("roc", descriptor.getLanguageId(script.virtualFile))
    }

    fun testHashbangMatchesWholeWordOnFirstLineOnly() {
        for ((index, text) in listOf(
            "#!/usr/local/bin/roc",
            "#!/usr/bin/env roc run\nf = 1",
            "#!/usr/bin/env roc\r\nf = 1",
            "#!/usr/bin/env roc\rf = 1",
            "#!" + " ".repeat(2048) + "roc",
        ).withIndex()) {
            assertTrue(text, RocFileUtil.isRocFile(myFixture.tempDirFixture.createFile("roc$index", text)))
        }
        for ((index, text) in listOf(
            "#!/usr/bin/rocket\n",
            "#!/usr/bin/xroc\n",
            "#!/usr/bin/roc_extra\n",
            "#!/usr/bin/env bash\nroc",
            "#!/usr/bin/env bash\rroc",
            "\n#!/usr/bin/env roc\n",
            " #!/usr/bin/env roc\n",
        ).withIndex()) {
            assertFalse(text, RocFileUtil.isRocFile(myFixture.tempDirFixture.createFile("other$index", text)))
        }
        assertTrue(RocFileUtil.isRocFile(myFixture.tempDirFixture.createFile("source.roc", "f = 1")))
    }

    fun testRegisteredExtensionTakesPriorityOverHashbang() {
        val manager = FileTypeManager.getInstance()
        val textFile = myFixture.tempDirFixture.createFile("script.txt", "#!/usr/bin/env roc\nf = 1")
        assertSame(PlainTextFileType.INSTANCE, textFile.fileType)
        assertFalse(RocFileUtil.isRocFile(textFile))

        val shellType = manager.getFileTypeByFileName("script.sh")
        val shellFile = myFixture.tempDirFixture.createFile("script.sh", "#!/usr/bin/env roc\nf = 1")
        val expected = if (shellType == UnknownFileType.INSTANCE) RocFileType else shellType
        assertSame(expected, shellFile.fileType)
        assertEquals(expected == RocFileType, RocFileUtil.isRocFile(shellFile))
    }
}
