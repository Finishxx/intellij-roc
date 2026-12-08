package org.roc.community.roc.reference

internal const val TEST_ROOT = "roc-lang/test"
internal const val PACKAGES_ROOT = "packages"
private val rootKeys = listOf(TEST_ROOT, PACKAGES_ROOT)

internal enum class BinaryKind { CLEAN, MIGRATION, SYNTAX_REJECTION, OTHER_FAILURE }

internal data class BinaryResult(
    val exit: Int? = null,
    val stderr: String = "",
    val hasStdout: Boolean = false,
    val failure: String? = null,
)

private val loneCr = Regex("\\r(?!\\n)")
private val parserDiagnostic = Regex("\\t([a-z][a-z0-9_]*), at token [A-Za-z][A-Za-z0-9_]* at [0-9]+:[0-9]+")
private val tokenizerHeading = Regex("── ✗ (.+) ─+")
// The formatter renders the tokenizer titles from Roc's src/parse/AST.zig in lowercase.
private val tokenizerTitles = setOf(
    "misplaced carriage return",
    "ascii control character",
    "leading zero",
    "uppercase base",
    "invalid unicode escape sequence",
    "invalid escape sequence",
    "unclosed string",
    "nonprintable unicode in string literal",
    "invalid utf-8",
    "bidirectional control in source",
    "additional tokenization errors",
    "utf-8 byte order mark",
    "stray dollar sign",
    "single quote too long",
    "single quote empty",
    "unclosed single quote",
)

internal fun classify(input: String, result: BinaryResult): BinaryKind {
    if (result.failure != null) return BinaryKind.OTHER_FAILURE
    return when (result.exit) {
        0 -> if (result.stderr.isNotEmpty() || loneCr.containsMatchIn(input)) BinaryKind.MIGRATION else BinaryKind.CLEAN
        1 -> if (!result.hasStdout && hasSyntaxDiagnostics(result.stderr)) BinaryKind.SYNTAX_REJECTION
             else BinaryKind.OTHER_FAILURE
        else -> BinaryKind.OTHER_FAILURE
    }
}

private fun hasSyntaxDiagnostics(stderr: String): Boolean {
    val lines = stderr.removeSuffix("\n").lines()
    val header = lines.indexOfLast { it == "Errors:" }
    if (header < 0) return false
    // Tokenizer reports can precede an empty parser section.
    val hasTokenizerReport = header > 2 && tokenizerHeading.matches(lines.first()) &&
        lines[1].isEmpty() && lines.subList(2, header).any(String::isNotBlank) &&
        lines.subList(0, header).mapNotNull(tokenizerHeading::matchEntire)
            .all { it.groupValues[1] in tokenizerTitles }
    if (header > 0 && !hasTokenizerReport) return false
    return if (header == lines.lastIndex) hasTokenizerReport
    else lines.subList(header + 1, lines.size).all(parserDiagnostic::matches)
}

internal fun StringBuilder.appendReadyEntries(lines: List<String>) {
    appendLine("Unlisted plugin errors (ready entries): ${lines.size}")
    lines.forEach { appendLine(it) }
}

internal data class KnownDifferences(val entries: Map<String, String>, val errors: List<String>)

internal fun parseKnownDifferences(lines: List<String>): KnownDifferences {
    val entries = linkedMapOf<String, String>()
    val errors = mutableListOf<String>()
    lines.forEachIndexed { index, line ->
        val parts = line.split('\t')
        val key = parts.first()
        val relative = rootKeys.firstOrNull { key.startsWith("$it/") }?.let { key.removePrefix("$it/") }
        val validPath = relative != null && relative.endsWith(".roc") &&
            relative.split('/').none { it.isBlank() || it == "." || it == ".." } &&
            relative.none { it.isISOControl() || it == '\\' || it == ':' }
        when {
            parts.size != 2 || !validPath || parts[1].isBlank() || parts[1].any { it.isISOControl() } ->
                errors += "Malformed entry at line ${index + 1}. Use a root-relative .roc key, a tab and a reason."
            entries.putIfAbsent(key, parts[1]) != null -> errors += "Duplicate entry at line ${index + 1}: $key"
        }
    }
    return KnownDifferences(entries, errors)
}

internal data class FileResult(val kind: BinaryKind, val pluginError: String?, val binaryFailure: String? = null)
internal enum class Difference { UNLISTED, KNOWN, STALE, SKIPPED }

internal fun compareDifferences(
    known: Set<String>,
    observed: Map<String, FileResult>,
    completedRoots: Set<String>,
): Map<Difference, List<String>> =
    (known + observed.keys).sorted().mapNotNull { key ->
        val result = observed[key]
        val mismatch = result?.kind == BinaryKind.CLEAN && result.pluginError != null
        val root = rootKeys.first { key.startsWith("$it/") }
        when {
            key !in known && mismatch -> Difference.UNLISTED
            key !in known -> null
            mismatch -> Difference.KNOWN
            result == null && root !in completedRoots -> Difference.SKIPPED
            else -> Difference.STALE
        }?.let { it to key }
    }.groupBy({ it.first }, { it.second })
