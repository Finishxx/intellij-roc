package org.roc.community.roc.run

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.panel
import org.roc.community.roc.RocMessageBundle.message
import org.roc.community.roc.util.RocFileUtil

internal class RocRunSettingsEditor(project: Project) : SettingsEditor<RocRunConfiguration>() {
    private lateinit var command: ComboBox<RocCommand>
    private lateinit var filePath: TextFieldWithBrowseButton
    private lateinit var extraArguments: JBTextField
    private lateinit var workingDirectory: TextFieldWithBrowseButton

    private val form = panel {
        row(message("roc.run.command")) {
            comboBox(RocCommand.entries).also { command = it.component }
        }
        row(message("roc.run.file")) {
            val descriptor = FileChooserDescriptorFactory.singleFile().withFileFilter(RocFileUtil::isRocFile)
            textFieldWithBrowseButton(descriptor, project).align(AlignX.FILL).also { filePath = it.component }
        }
        row(message("roc.run.arguments")) {
            textField().align(AlignX.FILL).also { extraArguments = it.component }
        }
        row(message("roc.run.working.directory")) {
            textFieldWithBrowseButton(FileChooserDescriptorFactory.singleDir(), project)
                .align(AlignX.FILL).also { workingDirectory = it.component }
        }
    }

    override fun createEditor() = form

    override fun resetEditorFrom(configuration: RocRunConfiguration) {
        command.selectedItem = configuration.command
        filePath.text = configuration.filePath
        extraArguments.text = configuration.extraArguments
        workingDirectory.text = configuration.workingDirectory
    }

    override fun applyEditorTo(configuration: RocRunConfiguration) {
        configuration.command = command.selectedItem as RocCommand
        configuration.filePath = filePath.text
        configuration.extraArguments = extraArguments.text
        configuration.workingDirectory = workingDirectory.text
    }
}
