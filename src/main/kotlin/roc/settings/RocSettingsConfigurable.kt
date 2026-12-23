package org.roc.community.roc.settings

import com.intellij.openapi.components.service
import com.intellij.openapi.options.BoundSearchableConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.bind
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel
import org.roc.community.roc.RocMessageBundle

class RocSettingsConfigurable(private val project: Project) : BoundSearchableConfigurable(
    RocMessageBundle.message("settings.roc.name"),
    RocMessageBundle.message("settings.roc.name"),
    _id = "Settings.Roc"
) {


    private val settings: RocSettings
        get() = project.service<RocSettings>()

    private val draft by lazy { settings.snapshot() }

    override fun reset() {
        draft.copyFrom(settings.snapshot())
        super.reset()
    }

    override fun apply() {
        super.apply()
        settings.update { copyFrom(draft) }
    }

    override fun createPanel(): DialogPanel = panel {
        row {
            checkBox(RocMessageBundle.message("settings.roc.lsp.enabled"))
                .bindSelected(draft::lspEnabled)
        }
        buttonsGroup {
            row {
                radioButton("From settings", RocExecutableDiscovery.SETTINGS)
                radioButton("From PATH", RocExecutableDiscovery.PATH)
            }
        }.bind(draft::rocExecutableDiscovery)
        row("Executable path:") {
            textFieldWithBrowseButton()
                .bindText({ draft.rocExecutablePath.orEmpty() }, { draft.rocExecutablePath = it })
        }
        row(RocMessageBundle.message("settings.roc.server.arguments")) {
            textField().bindText(draft::serverArguments)
        }
        group(RocMessageBundle.message("settings.roc.server.debug.flags")) {
            for (flag in RocServerDebugFlag.entries) {
                row {
                    checkBox(flag.argument).bindSelected(
                        { flag.argument in draft.serverDebugFlags },
                        { if (it) draft.serverDebugFlags.add(flag.argument) else draft.serverDebugFlags.remove(flag.argument) },
                    )
                }
            }
            row {
                comment(RocMessageBundle.message("settings.roc.server.debug.warning"))
            }
        }
    }
}