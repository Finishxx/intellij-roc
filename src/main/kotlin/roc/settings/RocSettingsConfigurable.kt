package org.roc.community.roc.settings

import com.intellij.openapi.components.service
import com.intellij.openapi.options.BoundSearchableConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.DocumentAdapter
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
import javax.swing.JTextField
import javax.swing.event.DocumentEvent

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

    private val choices = mutableMapOf<RocExecutableDiscovery, JRadioButton>()
    private var pathField: JTextField? = null
    private var syncing = false
    private var choiceEdited = false
    private var pathEdited = false

    private val choice get() = choices.entries.firstOrNull { it.value.isSelected }?.key

    override fun isModified(): Boolean {
        val saved = settings.snapshot()
        return (choiceEdited && choice != saved.rocExecutableDiscovery) ||
            (pathEdited && pathField?.text != saved.rocExecutablePath.orEmpty()) || super.isModified()
    }

    override fun reset() {
        draft.copyFrom(settings.snapshot())
        showSavedExecutable()
        super.reset()
    }

    override fun apply() {
        super.apply()
        settings.update {
            lspEnabled = draft.lspEnabled
            serverArguments = draft.serverArguments
            serverDebugFlags = draft.serverDebugFlags.toMutableSet()
            if (choiceEdited) rocExecutableDiscovery = checkNotNull(choice)
            if (pathEdited) rocExecutablePath = checkNotNull(pathField).text
        }
        showSavedExecutable()
        info?.refresh()
    }

    private fun showSavedExecutable() {
        val saved = settings.snapshot()
        choiceEdited = false
        pathEdited = false
        syncing = true
        try {
            choices[saved.rocExecutableDiscovery]?.isSelected = true
            pathField?.text = saved.rocExecutablePath.orEmpty()
        } finally {
            syncing = false
        }
    }

    override fun disposeUIResources() {
        super.disposeUIResources()
        info = null
        choices.clear()
        pathField = null
        choiceEdited = false
        pathEdited = false
    }

    override fun createPanel(): DialogPanel {
        val info = RocSettingsInfo(settings, checkNotNull(disposable), executor, readVersion, {
            if (!choiceEdited && !pathEdited) showSavedExecutable()
        }, {
            choices.getValue(RocExecutableDiscovery.DOWNLOADED).isSelected = true
        })
        this.info = info
        return buildPanel(info).also { showSavedExecutable() }
    }

    private fun buildPanel(info: RocSettingsInfo) = panel {
        row {
            checkBox(RocMessageBundle.message("settings.roc.lsp.enabled"))
                .bindSelected(draft::lspEnabled)
        }
        buttonsGroup {
            row {
                for (choice in listOf(RocExecutableDiscovery.DOWNLOADED, RocExecutableDiscovery.PATH, RocExecutableDiscovery.SETTINGS)) {
                    val button = radioButton(choice.label).component
                    choices[choice] = button
                    button.addItemListener {
                        if (!syncing && it.stateChange == ItemEvent.SELECTED) {
                            choiceEdited = true
                            info.choiceChanged()
                        }
                    }
                }
            }
        }
        row("Executable path:") {
            pathField = textFieldWithBrowseButton().component.textField.also { field ->
                field.document.addDocumentListener(object : DocumentAdapter() {
                    override fun textChanged(e: DocumentEvent) {
                        if (!syncing) pathEdited = true
                    }
                })
            }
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