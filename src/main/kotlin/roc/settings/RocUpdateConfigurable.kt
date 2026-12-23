package org.roc.community.roc.settings

import com.intellij.openapi.components.service
import com.intellij.openapi.options.BoundSearchableConfigurable
import com.intellij.openapi.options.ConfigurationException
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.panel
import org.roc.community.roc.RocMessageBundle.message
import java.io.IOException

internal class RocUpdateConfigurable(private val settings: RocUpdateSettings) :
    BoundSearchableConfigurable(message("roc.settings.name"), message("roc.settings.name"), _id = "Settings.Roc.Updates") {
    constructor() : this(service<RocUpdateSettings>())

    private var draft = settings.enabled

    override fun createPanel() = panel {
        row { checkBox(message("roc.update.check")).bindSelected(::draft) }
    }

    override fun apply() {
        val changed = isModified
        super.apply()
        if (changed) {
            try {
                settings.enabled = draft
            } catch (e: IOException) {
                reset()
                throw ConfigurationException(message("roc.update.save.failed"), e, displayName)
            }
        }
        reset()
    }

    override fun reset() {
        draft = settings.enabled
        super.reset()
    }
}
