package org.roc.community.roc.parser

import com.intellij.lang.LanguageBraceMatching
import com.intellij.openapi.Disposable
import org.roc.community.roc.RocLanguage
import org.roc.community.roc.editing.RocBraceMatcher

internal fun registerRocBraceMatcher(parentDisposable: Disposable) {
    // ParsingTestCase uses a mock application without the plugin.xml brace matcher registration.
    LanguageBraceMatching.INSTANCE.addExplicitExtension(RocLanguage, RocBraceMatcher(), parentDisposable)
}
