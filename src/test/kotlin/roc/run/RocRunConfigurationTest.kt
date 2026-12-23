package org.roc.community.roc.run

import com.intellij.execution.ExecutionException
import com.intellij.execution.RunManager
import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.actions.ExecutorAction
import com.intellij.execution.configurations.ConfigurationTypeUtil
import com.intellij.execution.configurations.RunProfile
import com.intellij.execution.configurations.RunnerSettings
import com.intellij.execution.configurations.RuntimeConfigurationError
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.execution.process.CapturingProcessAdapter
import com.intellij.execution.process.ProcessNotCreatedException
import com.intellij.execution.process.ProcessOutput
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.execution.runners.ExecutionEnvironmentBuilder
import com.intellij.execution.runners.ProgramRunner
import com.intellij.ide.trustedProjects.TrustedProjects
import com.intellij.notification.Notification
import com.intellij.notification.Notifications
import com.intellij.openapi.Disposable
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionPlaces
import com.intellij.openapi.actionSystem.ActionUiKind
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.openapi.components.service
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.util.SystemInfoRt
import com.intellij.openapi.util.registry.Registry
import com.intellij.psi.PsiFile
import com.intellij.testFramework.ExtensionTestUtil
import com.intellij.testFramework.JUnit38AssumeSupportRunner
import com.intellij.testFramework.LoggedErrorProcessor
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.testFramework.fixtures.impl.TempDirTestFixtureImpl
import com.intellij.testFramework.replaceService
import org.jdom.Element
import org.junit.Assume.assumeTrue
import org.junit.runner.RunWith
import org.roc.community.roc.settings.RocExecutableDiscovery
import org.roc.community.roc.settings.RocHelpTestProbe
import org.roc.community.roc.settings.RocSettings
import org.roc.community.roc.settings.RocSettingsState
import org.roc.community.roc.settings.withControlledRocPath
import java.nio.file.Files
import java.nio.file.Path

@RunWith(JUnit38AssumeSupportRunner::class)
class RocRunConfigurationTest : BasePlatformTestCase() {
    private val notificationText = """<b>x</b> & "q""""
    private val escapedNotificationText = "&lt;b&gt;x&lt;/b&gt; &amp; &quot;q&quot;"
    private val settings get() = project.service<RocSettings>()
    private lateinit var fixedExecutable: String
    private val executor get() = DefaultRunExecutor.getRunExecutorInstance()
    private val factory get() =
        ConfigurationTypeUtil.findConfigurationType(RocRunConfigurationType::class.java).configurationFactories.single()

    override fun createTempDirTestFixture() = TempDirTestFixtureImpl()

    override fun setUp() {
        super.setUp()
        val originalService = settings
        val previousSettings = originalService.snapshot()
        val wasTrusted = TrustedProjects.isProjectTrusted(project)
        disposeOnTearDown(Disposable {
            originalService.loadState(previousSettings)
            TrustedProjects.setProjectTrusted(project, wasTrusted)
        })
        val executable = myFixture.tempDirFixture.createFile("test roc executable.exe").toNioPath().toFile()
        assertTrue(executable.setExecutable(true))
        fixedExecutable = executable.path
        settings.update {
            lspEnabled = false
            rocExecutableDiscovery = RocExecutableDiscovery.SETTINGS
            rocExecutablePath = fixedExecutable
        }
        TrustedProjects.setProjectTrusted(project, true)
    }

    fun testManualDefaults() {
        assertEquals("Roc", factory.type.displayName)
        val configuration = manualConfiguration()
        assertEquals(RocCommand.RUN, configuration.command)
        assertEquals("main.roc", configuration.filePath)
        assertEquals("", configuration.extraArguments)
        assertEquals(project.basePath, configuration.workingDirectory)
    }

    fun testRunTestAndCurrentFileAcceptRocAndHashbangFiles() {
        val files = listOf(
            myFixture.addFileToProject("src/main.roc", "f = 1"),
            myFixture.addFileToProject("src/script", "#!/usr/bin/env roc\nf = 1"),
        )
        for (file in files) {
            val context = ConfigurationContext(file)
            val contextConfigurations = context.configurationsFromContext.orEmpty().map { it.configuration }
            val run = contextConfigurations.filterIsInstance<RocRunConfiguration>().single()
            checkFileConfiguration(file, run, RocCommand.RUN)

            val currentFileConfigurations = ExecutorAction.getRunConfigsForCurrentFile(file, true).map { it.configuration }
            val currentFileRun = currentFileConfigurations.filterIsInstance<RocRunConfiguration>().single()
            checkFileConfiguration(file, currentFileRun, RocCommand.RUN)

            assertTrue(isTestActionVisible(file))
            val test = RocTestConfigurationProducer().findOrCreateConfigurationFromContext(context)!!.configuration
            checkFileConfiguration(file, test as RocRunConfiguration, RocCommand.TEST)
        }
    }

    fun testRunTestAndCurrentFileRejectNonRocFiles() {
        val file = myFixture.addFileToProject("other-script", "#!/usr/bin/env bash\necho example")
        assertTrue(ConfigurationContext(file).configurationsFromContext.orEmpty().none {
            it.configuration is RocRunConfiguration
        })
        assertTrue(ExecutorAction.getRunConfigsForCurrentFile(file, true).none {
            it.configuration is RocRunConfiguration
        })
        assertFalse(isTestActionVisible(file))
        assertNull(RocTestConfigurationProducer().findOrCreateConfigurationFromContext(ConfigurationContext(file)))
    }

    fun testTestActionRemainsVisibleAfterCreatingARunConfiguration() {
        val file = myFixture.addFileToProject("main.roc", "f = 1")
        val runManager = RunManager.getInstance(project)
        val run = RocRunConfigurationProducer().createConfigurationFromContext(ConfigurationContext(file))!!
        runManager.addConfiguration(run.configurationSettings)
        try {
            assertTrue(isTestActionVisible(file))
        } finally {
            runManager.removeConfiguration(run.configurationSettings)
        }
    }

    fun testSettingsEditorRoundTrip() {
        val original = manualConfiguration().apply {
            command = RocCommand.BUILD
            filePath = "/folder with spaces/app.roc"
            extraArguments = """--flag "two words" """
            workingDirectory = "/work folder"
        }
        val restored = manualConfiguration()
        val editor = original.configurationEditor
        try {
            editor.resetFrom(original)
            editor.applyTo(restored)
            assertEquals(original.command, restored.command)
            assertEquals(original.filePath, restored.filePath)
            assertEquals(original.extraArguments, restored.extraArguments)
            assertEquals(original.workingDirectory, restored.workingDirectory)
        } finally {
            Disposer.dispose(editor)
        }
    }

    fun testTestActionRegistersAndSelectsATemporaryConfiguration() {
        checkTestActionRun(selectFromContext = true, fileName = "selected-test.roc")
    }

    fun testTestActionPreservesSelectionWhenContextSelectionIsOff() {
        checkTestActionRun(selectFromContext = false, fileName = "unselected-test.roc")
    }

    fun testTestActionDoesNothingForNonRocFiles() {
        val file = myFixture.addFileToProject("other.txt", "f = 1")
        val runManager = RunManager.getInstance(project)
        val before = runManager.allSettings.toList()
        val selection = runManager.selectedConfiguration
        val runner = recordActionExecution()
        val (action, event) = testActionEvent(file)

        action.update(event)
        assertFalse(event.presentation.isEnabledAndVisible)
        action.actionPerformed(event)

        assertEquals(before, runManager.allSettings)
        assertSame(selection, runManager.selectedConfiguration)
        assertNull(runner.environment)
    }

    fun testContextMatchesTheFileAndCommand() {
        val file = myFixture.addFileToProject("src/main.roc", "f = 1")
        val context = ConfigurationContext(file)
        val run = RocRunConfigurationProducer()
        val test = RocTestConfigurationProducer()
        val configuration = run.createConfigurationFromContext(context)!!.configuration as RocRunConfiguration
        assertTrue(run.isConfigurationFromContext(configuration, context))
        assertFalse(test.isConfigurationFromContext(configuration, context))
        val otherContext = ConfigurationContext(myFixture.addFileToProject("other/main.roc", "f = 1"))
        assertFalse(run.isConfigurationFromContext(configuration, otherContext))
    }

    fun testContextMatchesRelativeFile() {
        val file = myFixture.addFileToProject("src/main.roc", "f = 1")
        val configuration = configurationFor(file).apply { filePath = "main.roc" }
        assertTrue(RocRunConfigurationProducer().isConfigurationFromContext(configuration, ConfigurationContext(file)))
    }

    fun testContextAndCommandLineNormalizeFilePath() {
        val file = myFixture.addFileToProject("src/main.roc", "f = 1")
        val configuration = configurationFor(file).apply { filePath = "../src/./main.roc" }
        val producer = RocRunConfigurationProducer()
        assertTrue(producer.isConfigurationFromContext(configuration, ConfigurationContext(file)))
        assertEquals(file.virtualFile.toNioPath().toString(), state(configuration).createCommandLine().getCommandLineList(null)[2])
    }

    fun testContextDoesNotMatchADifferentRelativeFile() {
        val file = myFixture.addFileToProject("src/main.roc", "f = 1")
        myFixture.addFileToProject("other/main.roc", "f = 2")
        val configuration = configurationFor(file).apply { filePath = "../other/main.roc" }
        assertFalse(RocRunConfigurationProducer().isConfigurationFromContext(configuration, ConfigurationContext(file)))
    }

    fun testCommandLineKeepsFileAndArgumentsSeparate() {
        val script = myFixture.addFileToProject("folder with spaces/my script", "#!/usr/bin/env roc\nf = 1")
        val configuration = configurationFor(script)
        configuration.extraArguments = """ --flag  "two words" 'three words' "" "a|b" """
        for (command in RocCommand.entries) {
            configuration.command = command
            val line = state(configuration).createCommandLine()
            assertEquals(
                listOf(
                    fixedExecutable, command.argument, script.virtualFile.toNioPath().toString(),
                    "--flag", "two words", "three words", "", "a|b",
                ),
                line.getCommandLineList(null),
            )
            assertEquals(script.virtualFile.parent.toNioPath(), line.workingDirectory)
        }
    }

    fun testLaunchPassesTheArgumentsAndWorkingDirectoryToTheProcess() {
        assumeTrue(SystemInfoRt.isUnix)
        val executable = myFixture.tempDirFixture.createFile(
            "test roc executable",
            "#!/bin/sh\nprintf '%s\\n' \"\$@\"\npwd -P\n",
        ).toNioPath().toFile()
        assertTrue(executable.setExecutable(true))
        settings.rocExecutablePath = executable.path

        val file = myFixture.addFileToProject("work folder/main.roc", "f = 1")
        val configuration = configurationFor(file).apply {
            command = RocCommand.TEST
            extraArguments = """--flag "two words" """
        }
        val environment = ExecutionEnvironmentBuilder.create(executor, configuration).build()
        val result = configuration.getState(executor, environment).execute(executor, environment.runner)
        val process = result.processHandler
        val output = ProcessOutput()
        process.addProcessListener(CapturingProcessAdapter(output))
        process.startNotify()
        try {
            assertTrue("The Roc test process did not exit", process.waitFor(10_000))
            assertEquals(0, output.exitCode)
            assertEquals(
                listOf("test", file.virtualFile.path, "--flag", "two words",
                    file.virtualFile.parent.toNioPath().toRealPath().toString()),
                output.stdoutLines,
            )
        } finally {
            if (!process.isProcessTerminated) process.destroyProcess()
            result.executionConsole?.let(Disposer::dispose)
        }
    }

    fun testRelativeFileUsesWorkingDirectory() {
        val file = myFixture.addFileToProject("nested/main.roc", "f = 1")
        val configuration = configurationFor(file)
        configuration.filePath = "main.roc"
        val line = state(configuration).createCommandLine()
        assertEquals(
            listOf(fixedExecutable, "run", file.virtualFile.toNioPath().toString()),
            line.getCommandLineList(null),
        )
    }

    fun testUntrustedProjectFailsConfigurationCheck() {
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1"))
        configuration.checkConfiguration()
        TrustedProjects.setProjectTrusted(project, false)

        val error = org.junit.Assert.assertThrows(RuntimeConfigurationError::class.java, configuration::checkConfiguration)
        assertEquals("Trust the project before running Roc.", (error as Exception).message)
    }

    fun testUntrustedProjectRefusesStateAndAnAlreadyCreatedStateCannotExecute() {
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1"))
        val environment = ExecutionEnvironmentBuilder.create(executor, configuration).build()
        val state = configuration.getState(executor, environment)
        TrustedProjects.setProjectTrusted(project, false)

        assertEquals("Trust the project before running Roc.", expectExecutionFailure {
            configuration.getState(executor, environment)
        })
        assertEquals("Trust the project before running Roc.", expectExecutionFailure {
            state.execute(executor, environment.runner)
        })
    }

    fun testMissingRocReportsResolverReason() {
        val help = RocHelpTestProbe(project, testRootDisposable)
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1"))
        val isolatedSettings = RocSettings(project, downloadedRoc = { null }, findOnPath = { null })
        isolatedSettings.loadState(RocSettingsState().apply { lspEnabled = false })
        project.replaceService(RocSettings::class.java, isolatedSettings, testRootDisposable)
        assertEquals("Could not start Roc: roc not found on PATH", expectExecutionFailure {
            state(configuration).createCommandLine()
        })
        val environment = ExecutionEnvironmentBuilder.create(executor, configuration).build()
        assertEquals("Could not start Roc: roc not found on PATH", expectExecutionFailure {
            state(configuration).execute(executor, environment.runner)
        })
        help.finish()
        assertEquals("roc not found on PATH", help.notifications.single().content)
    }

    fun testRunDoesNotFallBackToPath() {
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1"))
        withControlledRocPath(Path.of(myFixture.tempDirFixture.tempDirPath, "run-path"), testRootDisposable) { path ->
            val candidate = path.createExecutable()
            val isolatedSettings = RocSettings(project, downloadedRoc = { null }, findOnPath = { candidate.toString() })
            isolatedSettings.loadState(RocSettingsState().apply {
                lspEnabled = false
                rocExecutableDiscovery = RocExecutableDiscovery.DOWNLOADED
            })
            project.replaceService(RocSettings::class.java, isolatedSettings, testRootDisposable)
            val environment = ExecutionEnvironmentBuilder.create(executor, configuration).build()
            assertEquals("Could not start Roc: No downloaded Roc is installed.", expectExecutionFailure {
                configuration.getState(executor, environment).execute(executor, environment.runner)
            })
        }
    }

    fun testResolverErrorEscapesInsertedText() {
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1"))
        val isolatedSettings = RocSettings(project, downloadedRoc = { null }, findOnPath = { error(notificationText) })
        isolatedSettings.loadState(RocSettingsState().apply { lspEnabled = false })
        project.replaceService(RocSettings::class.java, isolatedSettings, testRootDisposable)

        assertEquals("Could not start Roc: $escapedNotificationText", expectExecutionFailure {
            state(configuration).createCommandLine()
        })
    }

    fun testRunUsesDefaultPathLookup() {
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1"))
        settings.rocExecutableDiscovery = RocExecutableDiscovery.PATH
        withControlledRocPath(Path.of(myFixture.tempDirFixture.tempDirPath, "empty-path"), testRootDisposable) { path ->
            assertEquals("Could not start Roc: roc not found on PATH", expectExecutionFailure {
                state(configuration).createCommandLine()
            })
            assertEquals(path.createExecutable().toString(), state(configuration).createCommandLine().exePath)
        }
    }

    fun testMissingFileAndWorkingDirectoryReportTheirPaths() {
        val file = myFixture.addFileToProject("main.roc", "f = 1")
        val configuration = configurationFor(file)
        configuration.filePath = "missing.roc"
        assertEquals("The Roc file does not exist or is not a regular file: missing.roc", expectExecutionFailure {
            state(configuration).createCommandLine()
        })

        configuration.filePath = file.virtualFile.path
        configuration.workingDirectory = file.virtualFile.path + "-missing"
        assertEquals(
            "The Roc working directory does not exist or is not a directory: ${configuration.workingDirectory}",
            expectExecutionFailure { state(configuration).createCommandLine() },
        )
    }

    fun testManualConfigurationRejectsANonRocFile() {
        val file = myFixture.addFileToProject("script.txt", "#!/usr/bin/env roc\nf = 1")
        val configuration = configurationFor(file)
        assertEquals("The file is not a Roc file: ${configuration.filePath}", expectExecutionFailure {
            state(configuration).createCommandLine()
        })
    }

    fun testInvalidWorkingDirectoryErrorEscapesInsertedText() {
        val configuration = manualConfiguration().apply { workingDirectory = "$notificationText\u0000" }
        assertEquals(
            "The Roc working directory does not exist or is not a directory: $escapedNotificationText\u0000",
            expectExecutionFailure { state(configuration).createCommandLine() },
        )
    }

    fun testInvalidFilePathErrorEscapesInsertedText() {
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1")).apply {
            filePath = "$notificationText\u0000"
        }
        assertEquals(
            "The Roc file does not exist or is not a regular file: $escapedNotificationText\u0000",
            expectExecutionFailure { state(configuration).createCommandLine() },
        )
    }

    fun testMissingWorkingDirectoryErrorEscapesInsertedText() {
        assumeTrue(SystemInfoRt.isUnix)
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1")).apply {
            workingDirectory = notificationText
        }
        assertEquals(
            "The Roc working directory does not exist or is not a directory: $escapedNotificationText",
            expectExecutionFailure { state(configuration).createCommandLine() },
        )
    }

    fun testMissingFileErrorEscapesInsertedText() {
        assumeTrue(SystemInfoRt.isUnix)
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1")).apply {
            filePath = notificationText
        }
        assertEquals(
            "The Roc file does not exist or is not a regular file: $escapedNotificationText",
            expectExecutionFailure { state(configuration).createCommandLine() },
        )
    }

    fun testNonRocFileErrorEscapesInsertedText() {
        assumeTrue(SystemInfoRt.isUnix)
        val file = myFixture.addFileToProject("$notificationText.txt", "not Roc")
        val configuration = configurationFor(file).apply {
            workingDirectory = file.virtualFile.parent.parent.path
            filePath = "$notificationText.txt"
        }
        assertEquals(
            "The file is not a Roc file: $escapedNotificationText.txt",
            expectExecutionFailure { state(configuration).createCommandLine() },
        )
    }

    fun testProcessStartErrorEscapesInsertedText() {
        assumeTrue(SystemInfoRt.isUnix)
        val help = RocHelpTestProbe(project, testRootDisposable)
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1"))
        val executable = Path.of(myFixture.tempDirFixture.tempDirPath, notificationText, "roc")
        Files.createDirectories(executable.parent)
        Files.writeString(executable, "#!/no/such/interpreter\n")
        assertTrue(executable.toFile().setExecutable(true))
        settings.rocExecutablePath = executable.toString()
        val environment = ExecutionEnvironmentBuilder.create(executor, configuration).build()

        val failure = org.junit.Assert.assertThrows(ProcessNotCreatedException::class.java) {
            state(configuration).execute(executor, environment.runner)
        }
        assertTrue(failure.message, failure.message.orEmpty().contains("$escapedNotificationText/roc"))
        help.finish()
        assertEmpty(help.notifications)
    }

    fun testProcessStartErrorEscapesRemovedWorkingDirectory() {
        assumeTrue(SystemInfoRt.isUnix)
        val file = myFixture.addFileToProject("main.roc", "f = 1")
        val directory = Path.of(myFixture.tempDirFixture.tempDirPath, notificationText)
        Files.createDirectories(directory)
        val configuration = configurationFor(file).apply { workingDirectory = directory.toString() }
        val isolatedSettings = RocSettings(project, downloadedRoc = { null }, findOnPath = {
            Files.delete(directory)
            "unused-roc"
        })
        isolatedSettings.loadState(RocSettingsState().apply { lspEnabled = false })
        project.replaceService(RocSettings::class.java, isolatedSettings, testRootDisposable)
        val environment = ExecutionEnvironmentBuilder.create(executor, configuration).build()

        val failure = expectExecutionFailure { state(configuration).execute(executor, environment.runner) }.orEmpty()
        assertTrue(failure, failure.contains(escapedNotificationText))
    }

    fun testRunFailureNotificationEscapesInsertedText() {
        val configuration = configurationFor(myFixture.addFileToProject("main.roc", "f = 1"))
        configuration.name = "Failed Roc run"
        val resolverFailure = IllegalStateException(notificationText)
        val isolatedSettings = RocSettings(project, downloadedRoc = { null }, findOnPath = { throw resolverFailure })
        isolatedSettings.loadState(RocSettingsState().apply { lspEnabled = false })
        project.replaceService(RocSettings::class.java, isolatedSettings, testRootDisposable)
        val received = mutableListOf<Notification>()
        project.messageBus.connect(testRootDisposable).subscribe(Notifications.TOPIC, object : Notifications {
            override fun notify(notification: Notification) {
                if (notification.groupId == "Execution") received.add(notification)
            }
        })

        val environment = ExecutionEnvironmentBuilder.create(executor, configuration).build()
        LoggedErrorProcessor.executeWith<RuntimeException>(object : LoggedErrorProcessor() {
            override fun processError(category: String, message: String, details: Array<String>, t: Throwable?) =
                if (t is ExecutionException && t.cause === resolverFailure) Action.NONE
                else super.processError(category, message, details, t)
        }) {
            environment.runner.execute(environment)
            PlatformTestUtil.waitWithEventsDispatching("Roc did not report the run failure", { received.isNotEmpty() }, 10)
        }
        val notification = received.single()
        try {
            assertTrue(notification.title, notification.title.contains(configuration.name))
            assertEquals("Could not start Roc: $escapedNotificationText", notification.content)
        } finally {
            notification.expire()
        }
    }

    fun testPersistenceRoundTrip() {
        val original = manualConfiguration().apply {
            command = RocCommand.BUILD
            filePath = "/folder with spaces/app.roc"
            extraArguments = """--flag "two words" """
            workingDirectory = "/work folder"
        }
        val element = Element("configuration")
        original.writeExternal(element)
        val restored = manualConfiguration().apply { readExternal(element) }

        assertEquals(original.command, restored.command)
        assertEquals(original.filePath, restored.filePath)
        assertEquals(original.extraArguments, restored.extraArguments)
        assertEquals(original.workingDirectory, restored.workingDirectory)
    }

    private fun checkFileConfiguration(file: PsiFile, configuration: RocRunConfiguration, command: RocCommand) {
        assertEquals(command, configuration.command)
        assertEquals(file.virtualFile.path, configuration.filePath)
        assertEquals(file.virtualFile.parent.path, configuration.workingDirectory)
        assertEquals("", configuration.extraArguments)
        assertTrue(configuration.name.contains(command.argument))
    }

    private fun checkTestActionRun(selectFromContext: Boolean, fileName: String) {
        Registry.get("select.run.configuration.from.context").setValue(selectFromContext, testRootDisposable)
        val file = myFixture.addFileToProject(fileName, "f = 1")
        val runManager = RunManager.getInstance(project)
        val selection = runManager.selectedConfiguration
        val runner = recordActionExecution()
        val (action, event) = testActionEvent(file)
        action.update(event)
        assertTrue(event.presentation.isEnabledAndVisible)

        action.actionPerformed(event)
        PlatformTestUtil.waitWithEventsDispatching("Test Roc File did not request a run", { runner.environment != null }, 10)

        val launch = runner.environment!!
        val launchedSettings = checkNotNull(launch.runnerAndConfigurationSettings)
        try {
            assertTrue(runManager.hasSettings(launchedSettings))
            assertTrue(launchedSettings.isTemporary)
            checkFileConfiguration(file, launchedSettings.configuration as RocRunConfiguration, RocCommand.TEST)
            assertSame(if (selectFromContext) launchedSettings else selection, runManager.selectedConfiguration)
        } finally {
            if (runManager.hasSettings(launchedSettings)) runManager.removeConfiguration(launchedSettings)
            runManager.selectedConfiguration = selection
        }
    }

    private fun recordActionExecution() = RecordingRunner().also {
        ExtensionTestUtil.maskExtensions(ProgramRunner.PROGRAM_RUNNER_EP, listOf(it), testRootDisposable)
    }

    private class RecordingRunner : ProgramRunner<RunnerSettings> {
        var environment: ExecutionEnvironment? = null
            private set

        override fun getRunnerId() = "RocTestRecordingRunner"

        override fun canRun(executorId: String, profile: RunProfile) =
            executorId == DefaultRunExecutor.EXECUTOR_ID && profile is RocRunConfiguration

        override fun execute(environment: ExecutionEnvironment) {
            this.environment = environment
        }
    }

    private fun isTestActionVisible(file: PsiFile): Boolean {
        val (action, event) = testActionEvent(file)
        action.update(event)
        return event.presentation.isEnabledAndVisible
    }

    private fun testActionEvent(file: PsiFile): Pair<AnAction, AnActionEvent> {
        val action = ActionManager.getInstance().getAction("Roc.TestFile")
        val context = SimpleDataContext.builder()
            .add(CommonDataKeys.PROJECT, project)
            .add(CommonDataKeys.PSI_FILE, file)
            .add(CommonDataKeys.VIRTUAL_FILE, file.virtualFile)
            .build()
        val event = AnActionEvent.createEvent(action, context, null, ActionPlaces.PROJECT_VIEW_POPUP, ActionUiKind.POPUP, null)
        return action to event
    }

    private fun manualConfiguration() =
        RunManager.getInstance(project).createConfiguration("Example", factory).configuration as RocRunConfiguration

    private fun configurationFor(file: PsiFile) = manualConfiguration().apply {
        filePath = file.virtualFile.path
        workingDirectory = file.virtualFile.parent.path
    }

    private fun state(configuration: RocRunConfiguration): RocRunProfileState =
        configuration.getState(executor, ExecutionEnvironmentBuilder.create(executor, configuration).build())

    private fun expectExecutionFailure(action: () -> Unit): String? =
        org.junit.Assert.assertThrows(ExecutionException::class.java, action).message
}
