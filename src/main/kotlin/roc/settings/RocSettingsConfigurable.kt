package org.roc.community.roc.settings

import com.intellij.openapi.components.service
import com.intellij.openapi.options.BoundSearchableConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.bind
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel
import com.intellij.util.concurrency.AppExecutorUtil
import org.roc.community.roc.RocMessageBundle
import org.roc.community.roc.install.RocInstallCommand
import org.roc.community.roc.lsp.readRocVersion
import java.awt.event.ItemEvent
import java.util.concurrent.Executor
import javax.swing.JRadioButton

class RocSettingsConfigurable internal constructor(
    private val project: Project,
    private val queueInstall: (Any) -> Unit,
    private val readVersion: (String) -> String?,
    private val executor: Executor = AppExecutorUtil.getAppExecutorService(),
) : BoundSearchableConfigurable(
    RocMessageBundle.message("settings.roc.name"),
    RocMessageBundle.message("settings.roc.name"),
    _id = "Settings.Roc"
) {
    constructor(project: Project) : this(project, RocInstallCommand::queue, ::readRocVersion)

    private var info: RocSettingsInfo? = null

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
        info?.refresh()
    }

    override fun disposeUIResources() {
        super.disposeUIResources()
        info = null
    }

    override fun createPanel(): DialogPanel {
        lateinit var downloadedChoice: JRadioButton
        val info = RocSettingsInfo(settings, checkNotNull(disposable), executor, readVersion) { downloadedChoice.isSelected = true }
        this.info = info
        return buildPanel(info) { downloadedChoice = it }
    }

    private fun buildPanel(info: RocSettingsInfo, downloadedChoice: (JRadioButton) -> Unit) = panel {
        row {
            checkBox(RocMessageBundle.message("settings.roc.lsp.enabled"))
                .bindSelected(draft::lspEnabled)
        }
        buttonsGroup {
            row {
                for (choice in listOf(RocExecutableDiscovery.DOWNLOADED, RocExecutableDiscovery.PATH, RocExecutableDiscovery.SETTINGS)) {
                    val button = radioButton(choice.label, choice).component
                    if (choice == RocExecutableDiscovery.DOWNLOADED) downloadedChoice(button)
                    button.addItemListener { if (it.stateChange == ItemEvent.SELECTED) info.choiceChanged() }
                }
            }
        }.bind(draft::rocExecutableDiscovery)
        row("Executable path:") {
            textFieldWithBrowseButton()
                .bindText({ draft.rocExecutablePath.orEmpty() }, { draft.rocExecutablePath = it })
        }
        row(RocMessageBundle.message("settings.roc.in.use")) { cell(info.inUse) }
        row(RocMessageBundle.message("settings.roc.downloaded")) {
            cell(info.downloaded)
            button(RocMessageBundle.message("action.Roc.InstallOrUpdate.text")) { info.startInstall(queueInstall) }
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