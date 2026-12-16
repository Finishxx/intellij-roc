import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.tasks.GenerateLexerTask
import org.jetbrains.intellij.platform.gradle.tasks.GenerateParserTask

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.changelog")
    id("org.jetbrains.intellij.platform")
    id("org.jetbrains.intellij.platform.grammarkit")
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
        // Guard the right operands in the Grammar-Kit expression engine without changing priority.
        val source = parserFile.readText()
        val rhs = Regex("""result_ = (expr\(builder_, level_, [0-7]\);)\n(        exit_section_\(builder_, level_, marker_, BINARY_EXPR, result_, true, null\);)""")
        check(rhs.findAll(source).map { it.groupValues[1] }.toList() ==
            listOf(0, 0, 1, 3, 4, 5, 6, 7).map { "expr(builder_, level_, $it);" }) {
            "Unexpected Grammar-Kit binary operand sites in $parserFile"
        }
        val guardedOperands = rhs.replace(source) {
            """boolean operandAllowed_ = binaryOperandAllowed(builder_);
        result_ = !operandAllowed_ || ${it.groupValues[1]}
${it.groupValues[2]}
        if (!operandAllowed_) break;"""
        }
        // Keep the pinned section recovery unless an operand stop ends the header.
        val headerTail = """    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, KW_EXPOSES)) && result_;
    result_ = pinned_ && report_error_(builder_, exposes(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, KW_PACKAGES)) && result_;
    result_ = pinned_ && report_error_(builder_, platformPackages(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, consumeToken(builder_, KW_PROVIDES)) && result_;
    result_ = pinned_ && report_error_(builder_, platformProvides(builder_, level_ + 1)) && result_;
    result_ = pinned_ && report_error_(builder_, platformHeader_10(builder_, level_ + 1)) && result_;
    result_ = pinned_ && platformHeader_11(builder_, level_ + 1) && result_;"""
        val tailStart = guardedOperands.indexOf(headerTail)
        check(tailStart >= 0 && tailStart == guardedOperands.lastIndexOf(headerTail)) {
            "Unexpected Grammar-Kit platform header tail in $parserFile"
        }
        val guardedTail = """    if (pinned_ && !missingOperandPart(builder_, level_, "exposes, packages, and provides sections")) {
${headerTail.prependIndent("  ")}
    }"""
        parserFile.writeText(guardedOperands.replaceRange(tailStart, tailStart + headerTail.length, guardedTail))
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