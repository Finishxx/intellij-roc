package org.roc.community.roc.install

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import java.io.IOException
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.Locale

internal open class RocReleaseFailure(message: String, cause: Throwable? = null) : IOException(message, cause) {
    class UnsupportedPlatform(os: String, arch: String) : RocReleaseFailure(
        "Roc downloads do not support $os ($arch). See https://www.roc-lang.org/install"
    )
}

internal enum class RocReleasePlatform(private val assetTarget: String, private val extension: String = "tar.gz") {
    MAC_ARM64("macos_apple_silicon"),
    MAC_X64("macos_x86_64"),
    LINUX_ARM64("linux_arm64"),
    LINUX_X64("linux_x86_64"),
    WINDOWS_X64("windows_x86_64", "zip");

    fun assetName(tag: String) = "roc-$assetTarget-$tag.$extension"

    companion object {
        fun detect(os: String = System.getProperty("os.name"), arch: String = System.getProperty("os.arch")): RocReleasePlatform {
            val name = os.lowercase(Locale.ROOT)
            val cpu = arch.lowercase(Locale.ROOT)
            return when {
                name.startsWith("mac") && cpu in arm64 -> MAC_ARM64
                name.startsWith("mac") && cpu in x64 -> MAC_X64
                name == "linux" && cpu in arm64 -> LINUX_ARM64
                name == "linux" && cpu in x64 -> LINUX_X64
                name.startsWith("windows") && cpu in x64 -> WINDOWS_X64
                else -> throw RocReleaseFailure.UnsupportedPlatform(os, arch)
            }
        }

        private val arm64 = setOf("aarch64", "arm64")
        private val x64 = setOf("amd64", "x86_64", "x64")
    }
}

internal data class RocReleaseAsset(val name: String, val url: String, val digest: String?)

internal data class RocRelease(
    val tag: String,
    val publishedAt: Instant,
    val prerelease: Boolean,
    val asset: RocReleaseAsset,
) {
    companion object {
        private val cutoff = Instant.parse("2026-11-21T19:38:08Z")
        // A stable release takes priority over a prerelease, even if it is older.
        val preference = compareBy<RocRelease> { it.prerelease }.thenByDescending { it.publishedAt }

        fun fromGitHub(item: JsonElement, platform: RocReleasePlatform): RocRelease? {
            val release = item as? JsonObject ?: invalidField("release")
            if (release.requiredBoolean("draft")) return null
            val date = release.optionalString("published_at") ?: return null
            val publishedAt = try {
                Instant.parse(date)
            } catch (e: DateTimeParseException) {
                throw RocReleaseFailure("GitHub returned an invalid Roc release publication date.", e)
            }
            if (publishedAt < cutoff) return null
            val tag = release.requiredString("tag_name")
            val assetName = platform.assetName(tag)
            val assets = release.get("assets") as? JsonArray ?: invalidField("assets")
            val asset = assets.asSequence().map { it as? JsonObject ?: invalidField("asset") }
                .firstOrNull { it.requiredString("name") == assetName } ?: return null
            return RocRelease(
                tag,
                publishedAt,
                release.requiredBoolean("prerelease"),
                RocReleaseAsset(
                    assetName,
                    asset.requiredString("browser_download_url"),
                    asset.optionalString("digest"),
                ),
            )
        }

        private fun JsonObject.requiredBoolean(field: String): Boolean =
            (get(field) as? JsonPrimitive)?.takeIf { it.isBoolean }?.asBoolean ?: invalidField(field)

        private fun JsonObject.requiredString(field: String): String = optionalString(field) ?: invalidField(field)

        private fun JsonObject.optionalString(field: String): String? {
            val value = get(field)
            if (value == null || value.isJsonNull) return null
            return (value as? JsonPrimitive)?.takeIf { it.isString }?.asString ?: invalidField(field)
        }

        private fun invalidField(field: String): Nothing =
            throw RocReleaseFailure("GitHub returned invalid Roc release data for '$field'.")
    }
}
