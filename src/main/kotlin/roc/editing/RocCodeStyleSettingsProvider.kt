package org.roc.community.roc.editing

import com.intellij.application.options.CodeStyleAbstractConfigurable
import com.intellij.application.options.IndentOptionsEditor
import com.intellij.application.options.TabbedLanguageCodeStylePanel
import com.intellij.psi.codeStyle.CodeStyleSettings
import com.intellij.psi.codeStyle.CommonCodeStyleSettings
import com.intellij.psi.codeStyle.CommonCodeStyleSettings.IndentOptions
import com.intellij.psi.codeStyle.LanguageCodeStyleSettingsProvider
import org.roc.community.roc.RocLanguage

class RocCodeStyleSettingsProvider : LanguageCodeStyleSettingsProvider() {
    override fun getLanguage() = RocLanguage

    override fun customizeDefaults(commonSettings: CommonCodeStyleSettings, indentOptions: IndentOptions) {
        indentOptions.USE_TAB_CHARACTER = true
        indentOptions.TAB_SIZE = 4
        indentOptions.INDENT_SIZE = 4
    }

    override fun getIndentOptionsEditor() = IndentOptionsEditor()

    override fun getCodeSample(settingsType: SettingsType) = "identity = |x| {\n\tx\n}"

    override fun createConfigurable(baseSettings: CodeStyleSettings, modelSettings: CodeStyleSettings) =
        object : CodeStyleAbstractConfigurable(baseSettings, modelSettings, RocLanguage.displayName) {
            override fun createPanel(settings: CodeStyleSettings) =
                object : TabbedLanguageCodeStylePanel(RocLanguage, baseSettings, settings) {
                    override fun initTabs(settings: CodeStyleSettings) = addIndentOptionsTab(settings)
                }
        }
}
