package org.roc.community.roc.run

import com.intellij.execution.ExecutionException
import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.actions.LazyRunConfigurationProducer
import com.intellij.execution.configurations.ConfigurationTypeUtil
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.Ref
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import org.roc.community.roc.util.RocFileUtil

internal class RocRunConfigurationProducer : RocFileConfigurationProducer(RocCommand.RUN)
internal class RocTestConfigurationProducer : RocFileConfigurationProducer(RocCommand.TEST)

internal abstract class RocFileConfigurationProducer(private val command: RocCommand) :
    LazyRunConfigurationProducer<RocRunConfiguration>(), DumbAware {

    override fun getConfigurationFactory() =
        ConfigurationTypeUtil.findConfigurationType(RocRunConfigurationType::class.java).configurationFactories.single()

    override fun setupConfigurationFromContext(
        configuration: RocRunConfiguration,
        context: ConfigurationContext,
        sourceElement: Ref<PsiElement>,
    ): Boolean {
        val psiFile = rocFile(context) ?: return false
        val file = psiFile.virtualFile
        val folder = file.parent ?: return false
        configuration.command = command
        configuration.filePath = file.path
        configuration.workingDirectory = folder.path
        configuration.extraArguments = ""
        configuration.setGeneratedName()
        sourceElement.set(psiFile)
        return true
    }

    override fun isConfigurationFromContext(configuration: RocRunConfiguration, context: ConfigurationContext): Boolean {
        if (configuration.command != command) return false
        val file = rocFile(context)?.virtualFile ?: return false
        val configuredPath = try {
            configuration.resolveRocFile()
        } catch (_: ExecutionException) {
            return false
        }
        return configuredPath == file.toNioPath().toAbsolutePath().normalize()
    }

    fun rocFile(context: ConfigurationContext): PsiFile? {
        if (context.containsMultipleSelection()) return null
        val psiFile = context.psiLocation?.containingFile ?: return null
        val file = psiFile.virtualFile ?: return null
        return psiFile.takeIf { file.isInLocalFileSystem && RocFileUtil.isRocFile(file) }
    }
}
