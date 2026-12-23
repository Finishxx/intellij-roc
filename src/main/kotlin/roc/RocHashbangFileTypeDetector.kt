package org.roc.community.roc

import com.intellij.openapi.fileTypes.FileTypeRegistry
import com.intellij.openapi.util.io.ByteSequence
import com.intellij.openapi.vfs.VirtualFile
import java.io.IOException

class RocHashbangFileTypeDetector : FileTypeRegistry.FileTypeDetector {
    override fun detect(file: VirtualFile, firstBytes: ByteSequence, firstCharsIfText: CharSequence?): RocFileType? {
        val text = firstCharsIfText ?: return null
        if (!text.startsWith("#!")) return null

        val lineEnd = text.indexOfAny(charArrayOf('\r', '\n'), startIndex = 2)
        val line = when {
            lineEnd >= 0 -> text.subSequence(0, lineEnd)
            firstBytes.length() >= file.length -> text
            else -> readFirstLine(file) ?: return null
        }
        return RocFileType.takeIf { line.startsWith("#!") && rocWord.containsMatchIn(line) }
    }

    private fun readFirstLine(file: VirtualFile): String? =
        try {
            file.inputStream.bufferedReader(file.charset).use { it.readLine()?.removePrefix("\uFEFF") }
        } catch (_: IOException) {
            null
        }

    private companion object {
        val rocWord = Regex("""(?U)\broc\b""")
    }
}
