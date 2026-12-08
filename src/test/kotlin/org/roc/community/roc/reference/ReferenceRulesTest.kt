package org.roc.community.roc.reference

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.roc.community.roc.reference.BinaryKind.*

class ReferenceRulesTest {
    private val syntax = "Errors:\n\texpr_unexpected_token, at token EndOfFile at 2:1\n"
    private val key = "$TEST_ROOT/nested/sample.roc"
    private val entry = "$key\tline 1: Expected expression"
    private val mismatch = FileResult(CLEAN, "line 1: Expected expression")

    @Test
    fun cleanAcceptanceWithFormattedOutput() =
        assertEquals(CLEAN, classify("x = 1\r\n", BinaryResult(0, hasStdout = true)))

    @Test
    fun migrationWithMessage() =
        assertEquals(MIGRATION, classify("x = 1\n", BinaryResult(0, "Migrated syntax\n")))

    @Test
    fun migrationWithLoneCarriageReturn() {
        for (text in listOf("x = 1\ry = 2\r\n", "x = 1\r")) {
            assertEquals(MIGRATION, classify(text, BinaryResult(0)))
        }
    }

    @Test
    fun syntaxRejectionWithParserDiagnostic() {
        assertEquals(SYNTAX_REJECTION, classify("x =\n", BinaryResult(1, syntax)))
        val report = tokenizerReport("unclosed string")
        assertEquals(SYNTAX_REJECTION, classify("x = \"", BinaryResult(1, report + syntax)))
    }

    @Test
    fun syntaxRejectionWithOnlyUnclosedStringDiagnostic() {
        val input = "x = \"\n"
        val stderr = tokenizerReport("unclosed string") + "Errors:\n"
        assertEquals(SYNTAX_REJECTION, classify(input, BinaryResult(1, stderr)))
    }

    @Test
    fun syntaxRejectionWithOnlyInvalidEscapeDiagnostic() {
        val input = "x = \"\\z\"\n"
        val stderr = tokenizerReport("invalid escape sequence") + "Errors:\n"
        assertEquals(SYNTAX_REJECTION, classify(input, BinaryResult(1, stderr)))
    }

    @Test
    fun syntaxRejectionWithMultipleTokenizerTitles() {
        val reports = tokenizerReport("utf-8 byte order mark") + tokenizerReport("unclosed string")
        assertEquals(SYNTAX_REJECTION, classify("", BinaryResult(1, reports + "Errors:\n")))
    }

    @Test
    fun formatterIoFailureIsNotATokenizerDiagnostic() {
        val report = "── ✗ formatter I/O failure ───\n\nread failed: EIO\n\n"
        assertEquals(OTHER_FAILURE, classify("", BinaryResult(1, report + "Errors:\n")))
        val mixedReports = tokenizerReport("unclosed string") + report + "Errors:\n"
        assertEquals(OTHER_FAILURE, classify("", BinaryResult(1, mixedReports)))
    }

    @Test
    fun tokenizerOnlyRejectionRequiresExitOneEmptyStdoutAndFinalErrorsHeader() {
        val report = tokenizerReport("unclosed string")
        val stderr = report + "Errors:\n"
        assertEquals(OTHER_FAILURE, classify("", BinaryResult(2, stderr)))
        assertEquals(OTHER_FAILURE, classify("", BinaryResult(1, stderr, hasStdout = true)))
        assertEquals(OTHER_FAILURE, classify("", BinaryResult(1, report)))
        assertEquals(OTHER_FAILURE, classify("", BinaryResult(1, stderr + "panic\n")))
    }

    private fun tokenizerReport(title: String) = "── ✗ $title ───\n\nDiagnostic detail.\n\n"

    @Test
    fun processFailuresCannotBeAcceptanceMigrationOrSyntaxRejection() {
        val failures = listOf(
            BinaryResult(139, syntax),
            BinaryResult(0, failure = "timed out"),
            BinaryResult(failure = "process start failed"),
            BinaryResult(1),
        )
        for (result in failures) {
            assertEquals(result.toString(), OTHER_FAILURE, classify("x = 1\r", result))
        }
    }

    @Test
    fun unexpectedOutputAtExitOne() {
        val invalid = listOf("Errors:\n", "Errors:\n\tpanic\n", "panic\n$syntax", "${syntax}panic\n",
            "── ✗ unclosed string ───\n\nErrors:\n")
        for (stderr in invalid) {
            assertEquals(OTHER_FAILURE, classify("", BinaryResult(1, stderr)))
        }
        assertEquals(OTHER_FAILURE, classify("", BinaryResult(1, syntax, hasStdout = true)))
    }

    @Test
    fun parsesOneKeyAndReasonPerLine() {
        val known = parseKnownDifferences(listOf(entry, "packages/hash/file name.roc\tPending grammar work"))
        assertEquals(mapOf(key to "line 1: Expected expression", "packages/hash/file name.roc" to "Pending grammar work"),
            known.entries)
        assertTrue(known.errors.isEmpty())
    }

    @Test
    fun readyEntryParsesWithoutEditing() {
        val report = buildString { appendReadyEntries(listOf(entry)) }
        val known = parseKnownDifferences(listOf(report.lineSequence().elementAt(1)))
        assertEquals(mapOf(key to mismatch.pluginError), known.entries)
        assertTrue(known.errors.isEmpty())
    }

    @Test
    fun duplicateEntry() {
        val known = parseKnownDifferences(listOf(entry, "$key\tAnother reason"))
        assertEquals(listOf("Duplicate entry at line 2: $key"), known.errors)
    }

    @Test
    fun malformedEntries() {
        val lines = listOf("", "/$key\treason", "$key\t ", "$key\tone\ttwo", "$key reason",
            "packages/../file.roc\treason", "packages//file.roc\treason", "packages/a\\file.roc\treason",
            "$TEST_ROOT/file.txt\treason", "some-other-root/file.roc\treason")
        val known = parseKnownDifferences(lines)
        assertTrue(known.entries.isEmpty())
        assertEquals(lines.size, known.errors.size)
    }

    @Test
    fun cleanAcceptanceWithPluginErrorNeedsAnEntry() {
        val observed = mapOf(key to mismatch)
        assertEquals(listOf(key), compareDifferences(emptySet(), observed, setOf(TEST_ROOT))[Difference.UNLISTED])
        assertEquals(listOf(key), compareDifferences(setOf(key), observed, setOf(TEST_ROOT))[Difference.KNOWN])
    }

    @Test
    fun cleanAcceptanceWithoutPluginErrorNeedsNoEntry() {
        val observed = mapOf(key to FileResult(CLEAN, null))
        assertTrue(compareDifferences(emptySet(), observed, setOf(TEST_ROOT)).isEmpty())
    }

    @Test
    fun entryIsStaleWithoutACleanAcceptanceAndPluginError() {
        val results = listOf(null, FileResult(CLEAN, null)) + BinaryKind.entries.filter { it != CLEAN }.map {
            FileResult(it, mismatch.pluginError)
        }
        for (result in results) {
            val observed = result?.let { mapOf(key to it) }.orEmpty()
            assertEquals(listOf(key), compareDifferences(setOf(key), observed, setOf(TEST_ROOT))[Difference.STALE])
        }
    }

    @Test
    fun skippedRootDoesNotMakeEntryStale() =
        assertEquals(mapOf(Difference.SKIPPED to listOf(key)),
            compareDifferences(setOf(key), emptyMap(), setOf(PACKAGES_ROOT)))

    @Test
    fun noncleanBinaryResultsNeverRequireEntries() {
        for (kind in BinaryKind.entries.filter { it != CLEAN }) {
            assertTrue(compareDifferences(emptySet(), mapOf(key to FileResult(kind, "error")), setOf(TEST_ROOT)).isEmpty())
            assertTrue(compareDifferences(emptySet(), mapOf(key to FileResult(kind, null)), setOf(TEST_ROOT)).isEmpty())
        }
    }
}
