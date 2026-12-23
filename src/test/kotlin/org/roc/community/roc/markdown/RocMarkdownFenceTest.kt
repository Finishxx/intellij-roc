package org.roc.community.roc.markdown

import com.intellij.lang.injection.InjectedLanguageManager
import com.intellij.openapi.editor.ex.util.LayeredTextAttributes
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.roc.community.roc.RocLanguage
import org.roc.community.roc.colors.RocColor

class RocMarkdownFenceTest : BasePlatformTestCase() {
    fun testFenceUsesRocHighlighting() {
        val examples = listOf(
            "```roc", "```Roc", "~~~ROC", "~~~rOc extra words", "```ROC\textra",
        )
        for (opening in examples) {
            val code = "expect 42 == 42"
            val text = "$opening\n$code\n${opening.take(3)}\n"
            val file = myFixture.configureByText("notes.md", text)
            val offset = text.indexOf(code)
            val injected = InjectedLanguageManager.getInstance(project).findInjectedElementAt(file, offset)
            assertSame(opening, RocLanguage, injected?.language)
            assertTrue(opening, myFixture.doHighlighting().any {
                val attributes = it.getTextAttributes(file, null) as? LayeredTextAttributes
                it.startOffset == offset && it.endOffset == offset + "expect".length &&
                    attributes?.keys?.contains(RocColor.KEYWORD.textAttributesKey) == true
            })
        }
    }
}
