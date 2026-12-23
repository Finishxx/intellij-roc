package org.roc.community.roc.settings

import com.intellij.openapi.components.BaseState

enum class RocExecutableDiscovery {
    PATH,
    SETTINGS,
}

internal enum class RocServerDebugFlag(val argument: String) {
    TRANSPORT("--debug-transport"),
    BUILD("--debug-build"),
    SYNTAX("--debug-syntax"),
    SERVER("--debug-server"),
}

internal const val DEFAULT_SERVER_ARGUMENTS = "experimental-lsp"

class RocSettingsState : BaseState() {
    var lspEnabled: Boolean by property(true)
    var rocExecutableDiscovery: RocExecutableDiscovery by enum(RocExecutableDiscovery.PATH)
    var rocExecutablePath: String? by string("")
    var serverArguments: String by property(DEFAULT_SERVER_ARGUMENTS) { it == DEFAULT_SERVER_ARGUMENTS }
    var serverDebugFlags: MutableSet<String> by stringSet()
}