package org.roc.community.roc.reference

import com.intellij.psi.PsiErrorElement
import com.intellij.psi.SingleRootFileViewProvider
import com.intellij.psi.SyntaxTraverser
import com.intellij.testFramework.LightVirtualFile
import com.intellij.testFramework.ParsingTestCase
import org.junit.After
import org.junit.AfterClass
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.roc.community.roc.RocLanguage
import org.roc.community.roc.parser.RocParserDefinition
import java.io.IOException
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

@RunWith(JUnit4::class)
class RocBinaryCheck : ParsingTestCase("", "roc", RocParserDefinition()) {
    override fun getTestDataPath(): String = "" // The check reads no test data from the fixture.

    @Before
    public override fun setUp() = super.setUp()

    @After
    public override fun tearDown() = super.tearDown()

    @Test
    fun compilerTests() = checkRoot(TEST_ROOT, configuredPath("rocTestRoot"))

    @Test
    fun cachedPackages() = checkRoot(PACKAGES_ROOT, configuredPath("rocPackagesRoot"))

    private fun checkRoot(prefix: String, configuredRoot: Path) {
        val binary = configuredPath("rocBinary")
        if (Files.notExists(binary)) skip(prefix, "missing binary: $binary")
        if (Files.notExists(configuredRoot)) skip(prefix, "missing root: $configuredRoot")
        val root = configuredRoot.toRealPath()
        check(Files.isDirectory(root)) { "Not a directory: $root" }

        Files.walk(root).use { paths ->
            paths.filter { it.fileName.toString().endsWith(".roc") && Files.isRegularFile(it) }.sorted().forEach { path ->
                val key = "$prefix/${root.relativize(path).joinToString("/")}"
                val bytes = Files.readAllBytes(path)
                val text = bytes.decodeToString()
                val run = format(binary, bytes)
                val kind = classify(text, run)
                observed[key] = FileResult(kind, firstPluginError(path, text), if (kind == BinaryKind.OTHER_FAILURE) {
                    run.failure ?: "unexpected result: exit ${run.exit}, stdout present: ${run.hasStdout}, stderr present: ${run.stderr.isNotEmpty()}"
                } else null)
            }
        }
        completedRoots += prefix
    }

    private fun skip(prefix: String, reason: String) {
        val message = "$prefix: $reason"
        skips += message
        assumeTrue(message, false)
    }

    private fun firstPluginError(path: Path, text: String): String? {
        val input = LightVirtualFile(path.fileName.toString(), RocLanguage, text)
        SingleRootFileViewProvider.doNotCheckFileSizeLimit(input)
        val file = checkNotNull(createFile(input)) { "No Roc PSI for: $path" }
        check(file.node.elementType == RocParserDefinition.FILE && file.textLength == text.length) {
            "Expected a whole Roc file: $path"
        }
        var first: PsiErrorElement? = null
        for (error in SyntaxTraverser.psiTraverser(file).filter(PsiErrorElement::class.java)) {
            if (first == null) first = error
        }
        return first?.let {
            val line = Regex("\\r\\n|\\r|\\n").findAll(text.substring(0, it.textOffset)).count() + 1
            // Grammar-Kit diagnostics can quote the source token.
            val description = it.errorDescription.replace(Regex("[\\p{Cntrl}]+"), " ")
                .substringBefore(", got '").replace(Regex("^'.*' unexpected$"), "Unexpected token")
            "line $line: $description"
        }
    }

    companion object {
        private val observed = sortedMapOf<String, FileResult>()
        private val completedRoots = mutableSetOf<String>()
        private val skips = mutableListOf<String>()

        @JvmStatic
        @AfterClass
        fun report() {
            val known = parseKnownDifferences(Files.readAllLines(configuredPath("rocKnownDifferences")))
            val differences = compareDifferences(known.entries.keys, observed, completedRoots)
            fun list(kind: Difference) = differences[kind].orEmpty()
            fun entry(key: String) = "$key\t${observed.getValue(key).pluginError}"
            val summary = buildString {
                fun section(title: String, lines: Collection<String>) {
                    appendLine("$title: ${lines.size}")
                    lines.forEach { appendLine("  $it") }
                }

                appendLine("Roc binary check: ${observed.size} files, ${known.entries.size} known-difference entries")
                val byKind = observed.entries.groupBy { it.value.kind }
                appendLine("Clean acceptance: ${byKind[BinaryKind.CLEAN].orEmpty().size}")
                section("Migrations", byKind[BinaryKind.MIGRATION].orEmpty().map { it.key })
                val (bothReject, pluginAccepts) = byKind[BinaryKind.SYNTAX_REJECTION].orEmpty()
                    .partition { it.value.pluginError != null }
                appendLine("Syntax rejections: ${bothReject.size + pluginAccepts.size}")
                section("  Plugin accepts", pluginAccepts.map { it.key })
                section("  Plugin reports errors", bothReject.map { "${it.key}: ${it.value.pluginError}" })
                section("Other failures", byKind[BinaryKind.OTHER_FAILURE].orEmpty().map { "${it.key}: ${it.value.binaryFailure}" })
                section("Known differences", list(Difference.KNOWN).map(::entry))
                appendReadyEntries(list(Difference.UNLISTED).map(::entry))
                section("Stale entries (delete these entries)", list(Difference.STALE))
                section("Entries with skipped roots", list(Difference.SKIPPED))
                section("Skipped inputs", skips)
                section("List errors", known.errors)
            }
            val report = configuredPath("rocCheckReport")
            Files.createDirectories(report.parent)
            Files.writeString(report, summary)
            print(summary)
            check(known.errors.isEmpty() && list(Difference.UNLISTED).isEmpty() && list(Difference.STALE).isEmpty()) {
                "Roc binary check found invalid, unlisted or stale entries. See $report"
            }
        }

        private fun configuredPath(key: String) = Path.of(System.getProperty(key))
    }
}

private const val TIMEOUT_SECONDS = 10L

private fun format(binary: Path, bytes: ByteArray): BinaryResult {
    val process = try {
        ProcessBuilder(binary.toString(), "fmt", "--stdin").start()
    } catch (e: IOException) {
        return BinaryResult(failure = "process start failed: ${e.message}")
    }

    val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS)
    fun remaining() = (deadline - System.nanoTime()).coerceAtLeast(0)
    fun <T> io(action: () -> T) = FutureTask(action).also { Thread.startVirtualThread(it) }

    val stdin = io { process.outputStream.use { it.write(bytes) } }
    val stderr = io { process.errorStream.bufferedReader(Charsets.UTF_8).use { it.readText() } }
    val stdout = io {
        process.inputStream.use {
            val present = it.read() != -1
            if (present) it.transferTo(OutputStream.nullOutputStream())
            present
        }
    }

    return try {
        if (!process.waitFor(remaining(), TimeUnit.NANOSECONDS)) throw TimeoutException()
        stdin.get(remaining(), TimeUnit.NANOSECONDS)
        BinaryResult(process.exitValue(), stderr.get(remaining(), TimeUnit.NANOSECONDS), stdout.get(remaining(), TimeUnit.NANOSECONDS))
    } catch (_: TimeoutException) {
        BinaryResult(failure = "timed out after $TIMEOUT_SECONDS seconds")
    } catch (e: ExecutionException) {
        BinaryResult(failure = "process I/O failed: ${e.cause?.message}")
    } finally {
        listOf(stdin, stderr, stdout).forEach { it.cancel(true) }
        // Signal only the started process without waiting for any blocked stream operations.
        if (process.isAlive) process.toHandle().destroyForcibly()
    }
}
