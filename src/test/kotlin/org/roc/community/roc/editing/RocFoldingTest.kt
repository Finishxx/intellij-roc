package org.roc.community.roc.editing

import com.intellij.codeInsight.folding.CodeFoldingManager
import com.intellij.lang.folding.LanguageFolding
import com.intellij.testFramework.DumbModeTestUtils
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RocFoldingTest : BasePlatformTestCase() {
    fun testMultilineBlocksAndCommentRunsFold() {
        val file = myFixture.configureByText("fold.roc", """
            # First
            ## Second
            # Third

            # Alone

            a = {
                x: [
                    f(
                        1,
                        2,
                    ),
                    (3),
                ],
            }
            b = {}
            c = []
            d = 3 # Inline
            # Alone again
            e = "${'$'}{1}"
        """.trimIndent())
        val editor = myFixture.editor
        CodeFoldingManager.getInstance(project).updateFoldRegions(editor)
        val regions = editor.foldingModel.allFoldRegions
        assertTrue(regions.all { it.isExpanded })
        assertEquals(
            listOf(
                "#..." to "# First\n## Second\n# Third",
                "{...}" to "{\n    x: [\n        f(\n            1,\n            2,\n        ),\n        (3),\n    ],\n}",
                "[...]" to "[\n        f(\n            1,\n            2,\n        ),\n        (3),\n    ]",
                "(...)" to "(\n            1,\n            2,\n        )",
            ),
            regions.sortedBy { it.startOffset }.map {
                it.placeholderText to file.text.substring(it.startOffset, it.endOffset)
            },
        )
    }

    fun testMultilineBlockFoldsInDumbMode() {
        val file = myFixture.configureByText("fold.roc", "a = {\n  x: 1,\n}")
        val document = myFixture.editor.document
        DumbModeTestUtils.runInDumbModeSynchronously(project) {
            val builder = LanguageFolding.INSTANCE.forLanguage(file.language)
            val folds = LanguageFolding.buildFoldingDescriptors(builder, file, document, false)
            assertEquals(listOf("{\n  x: 1,\n}"), folds.map { it.range.substring(file.text) })
        }
    }

    fun testStrayParenthesisDoesNotRemoveRecordFold() =
        assertSingleBlockFold("{\n  x = f(1))\n  y = 2\n}", "{...}")

    fun testStrayBracketDoesNotRemoveParenthesisFold() =
        assertSingleBlockFold("(\n  1]\n)", "(...)")

    fun testStrayBraceDoesNotRemoveListFold() =
        assertSingleBlockFold("[\n  1}\n]", "[...]")

    fun testUnclosedOpenerDoesNotRemoveRecordFold() =
        assertSingleBlockFold("{\n  x: [1,\n}", "{...}")

    private fun assertSingleBlockFold(block: String, placeholder: String) {
        val file = myFixture.configureByText("fold.roc", "a = $block\n")
        val editor = myFixture.editor
        CodeFoldingManager.getInstance(project).updateFoldRegions(editor)
        assertEquals(listOf(placeholder to block), editor.foldingModel.allFoldRegions.map {
            it.placeholderText to file.text.substring(it.startOffset, it.endOffset)
        })
    }

    fun testDelimitersInCommentsAndStringsDoNotFold() {
        myFixture.configureByText("fold.roc", "a = \"{\"\nb = \"}\"\nc = 3 # [\nd = 4 # ]")
        val editor = myFixture.editor
        CodeFoldingManager.getInstance(project).updateFoldRegions(editor)
        assertEmpty(editor.foldingModel.allFoldRegions.toList())
    }
}
