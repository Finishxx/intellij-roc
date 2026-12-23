import org.jetbrains.changelog.Changelog
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.tasks.GenerateLexerTask
import org.jetbrains.intellij.platform.gradle.tasks.GenerateParserTask

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.intellij.platform")
    id("org.jetbrains.intellij.platform.grammarkit")
}

intellijPlatform {
    pluginConfiguration {
        changeNotes = provider {
            changelog.renderItem(
                changelog.get(version.get()).withHeader(false).withEmptySections(false),
                Changelog.OutputType.HTML,
            )
        }
    }
    signing {
        certificateChainFile = layout.projectDirectory.file(providers.environmentVariable("CERTIFICATE_CHAIN_FILE"))
        privateKeyFile = layout.projectDirectory.file(providers.environmentVariable("PRIVATE_KEY_FILE"))
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }
}

val generatedSources = layout.projectDirectory.dir("src/main/gen")
val generatedRocPackage = "org/roc/community/roc"

sourceSets.getByName("main") {
    java {
        srcDir(generatedSources)
    }
}

dependencies {
    testImplementation(libs.junit)

    intellijPlatform {
        intellijIdea("2026.1.3")
        bundledPlugin("org.intellij.plugins.markdown")
        testFramework(TestFrameworkType.Platform)
    }
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-engine:1.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.12.2")
}

val rocLexer = tasks.register<GenerateLexerTask>("rocLexer") {
    sourceFile = layout.projectDirectory.file("src/main/kotlin/roc/lexer/Roc.flex")
    targetRootOutputDir = generatedSources
    classpath(configurations.named("intellijPlatformJFlex"))
    purgeOldFiles = false

    val lexerFile = generatedSources.file("$generatedRocPackage/lexer/RocLexer.java").asFile
    doFirst {
        // JFlex backs up the old Java file when it overwrites one.
        check(!lexerFile.exists() || lexerFile.delete()) { "Cannot replace $lexerFile" }
    }
    doLast {
        // Keep the source header independent of the checkout path.
        val original = lexerFile.readText()
        val normalized = original.replaceFirst(Regex("(?m)^// source: .+$"), "// source: Roc.flex")
        if (normalized != original) lexerFile.writeText(normalized)
    }
}

@Suppress("DEPRECATION")
val rocParser = tasks.named<GenerateParserTask>("generateParser") {
    sourceFile = layout.projectDirectory.file("src/main/kotlin/roc/parser/Roc.bnf")
    targetRootOutputDir = generatedSources
    pathToParser = "$generatedRocPackage/parser/RocParser.java"
    pathToPsiRoot = "$generatedRocPackage/psi"
    purgeOldFiles = false

    val outputRoot = generatedSources.asFile
    val parserFile = outputRoot.resolve(pathToParser.get())
    val psiRoot = outputRoot.resolve(pathToPsiRoot.get())
    doFirst {
        // Require an empty parser and PSI output scope before generating.
        for (oldOutput in listOf(parserFile, psiRoot)) {
            check(oldOutput.deleteRecursively()) { "Cannot clear parser output: $oldOutput" }
        }
    }
    doLast {
        check(parserFile.isFile && psiRoot.resolve("RocTypes.java").isFile) { "Missing generated parser or PSI output" }
        // Grammar-Kit's PrintWriter can suppress write errors. Check for the top-level closing brace.
        val javaFiles = psiRoot.walkTopDown().filter { it.isFile && it.extension == "java" } + parserFile
        for (file in javaFiles) {
            check(file.readText().trimEnd().endsWith("\n}")) { "Incomplete generated source: $file" }
        }
    }
}

// Both tasks declare the shared source root as an output.
listOf(rocLexer, rocParser).forEach {
    it.configure {
        outputs.upToDateWhen { false }
        outputs.doNotCacheIf("The generated source root is shared") { true }
    }
}

tasks.compileKotlin {
    dependsOn(rocLexer, rocParser)
}

tasks.compileJava {
    dependsOn(rocLexer, rocParser)
}

val rocBinaryCheckClass = "org.roc.community.roc.reference.RocBinaryCheck"

tasks.test {
    filter.excludeTestsMatching(rocBinaryCheckClass)
}

intellijPlatformTesting.testIde.register("rocBinaryCheck") {
    testFramework(TestFrameworkType.Platform)
    task {
        description = "Compare the Roc parser with the local nightly on local Roc source files."
        filter.includeTestsMatching(rocBinaryCheckClass)

        val cache = providers.environmentVariable("XDG_CACHE_HOME").filter { it.isNotBlank() }
            .orElse(providers.systemProperty("user.home").map { "$it/.cache" })
        val paths = mapOf(
            "rocBinary" to "roc_nightly/roc",
            "rocTestRoot" to "roc-lang/test",
            "rocPackagesRoot" to "${cache.get()}/roc/packages",
            "rocKnownDifferences" to "src/test/reference/known-differences.tsv",
        )
        for ((key, defaultPath) in paths) {
            systemProperty(key, file(providers.gradleProperty(key).getOrElse(defaultPath)).absolutePath)
        }
        systemProperty("rocCheckReport", layout.buildDirectory.file("reports/roc-binary-check.txt").get().asFile)
        testLogging {
            events("skipped", "failed")
            showStandardStreams = true
        }
    }
}