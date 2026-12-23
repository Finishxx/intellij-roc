# Roc for IntelliJ

An IntelliJ plugin for the [Roc](https://www.roc-lang.org) programming language.

## About this project

- **The plugin is mostly a language server client.**
  Code intelligence comes from the language server inside the `roc` compiler.
  The plugin talks to the server through the Language Server Protocol (LSP).
- **The plugin has its own parser, but the parser is largely unused.**
  Syntax highlighting, folding and typing help use only the tokens from the lexer.
  Future language features can use the parser.
- **Feature parity with the VS Code extension is the minimum.**
  The plugin should support at least every feature of [roc-vscode](https://github.com/roc-lang/roc-vscode).
- **The code is vibe coded.**
  AI agents write it with [ytdb-slate](https://github.com/JetBrains/ytdb-slate), an extension for the [pi](https://pi.dev) coding agent.

## Features

### From the Roc language server

- Errors and warnings in the editor
- Code completion
- Quick documentation
- Go to definition and find usages
- Rename
- Highlighting of other uses of the name at the cursor
- Semantic highlighting, for example for functions, parameters and tags
- Inlay hints
- Structure view, breadcrumbs and sticky lines
- Extend selection
- Intention actions: add the inferred type to a definition, or generate an `expect` test

The server starts only in trusted projects.

### From the plugin

- Syntax highlighting with configurable colors, including Roc code in doc comments
- Roc code blocks in Markdown files
- Recognition of `.roc` files and of scripts with `roc` in the `#!` line
- Automatic indentation, matching brackets and quotes, and `##` on the next doc comment line
- Line comments and code folding
- Formatting with `roc fmt`, also on save if you enable it in **Settings → Tools → Actions on Save**
- Run configurations for `roc run`, `roc test`, `roc check` and `roc build`
- **Run** and **Test Roc File** in the context menu of a Roc file
- **Tools → Install or Update Roc**, which downloads an official Roc release
- A weekly check for a newer release, if you installed Roc with the plugin
- Settings for the Roc executable, the server arguments and the server debug flags

## Getting started

You need an IntelliJ-based IDE, version 2026.1 or later, with LSP support.
Android Studio and open-source builds of IntelliJ IDEA do not have LSP support.

1. Clone this repository.
2. Run `./gradlew runIde` to start an IDE with the plugin.
3. Open a project with a `.roc` file and trust the project.
4. If `roc` is not on your `PATH`, select **Download Roc** in the notification.

## Language server logs

In **Settings → Appearance & Behavior → Notifications**, find **LSP log: info, trace**.
Select **Show in tool window** to read server messages in **Notifications**.

To record protocol messages, find **Registry** with **Find Action**.
Enable `lsp.communication.standard.log.file` and restart the server from the **Language Services** status control.
Find **Show Log** with **Find Action** to open the IDE log location.
Open the `language-services` folder there.

Under **Settings → Languages & Frameworks → Roc**, select one or more **Server debug flags**.
Roc writes `lsp-debug-*.log` in its cache folder.
Roc uses `ROC_CACHE_DIR` if set.
Otherwise, Roc uses the system cache location, for example `~/.cache/roc` on Linux.
Search the server log for `roc-lsp logging to` to find the full path.

Keep the logs private. The `--debug-transport` flag writes full file contents to the log.

## Downloaded Roc releases

IntelliJ stores its caches in the system directory.
The plugin stores downloaded Roc releases in the `roc-installations` folder there.
Use **Find Action** to open **Special Files and Folders**, which lists the system directory.

Each update adds one release folder.
The plugin never deletes old releases.
You can delete old release folders by hand.
Before you delete a release folder, stop Roc.
In IntelliJ, close the projects that run Roc or close IntelliJ.
If you run Roc from a terminal or another editor, stop Roc there too.

Choose a Roc executable under **Settings → Languages & Frameworks → Roc**.

- **Downloaded Roc** uses the release installed by **Install or Update Roc**. An update changes the release this choice uses.
- **PATH** searches the folders listed in the system variable `PATH`. The plugin uses this choice if the project has no saved choice.
- **Fixed path** uses the path you enter. A leading `~` before a path separator or on its own means your home folder. A leading `${userHome}` also means your home folder. A relative path starts at the project folder. The plugin reports an error if the path does not point to an executable file. IntelliJ must trust the project before the plugin checks or uses that path.

If Roc is missing or the fixed path is invalid, the plugin offers **Download Roc**, **Select Executable**, and **Install Instructions**. The plugin shows this notification at most once per project until saved Roc settings change.

Each choice uses only its own source.
Check fixed paths and `PATH` before you delete old release folders.

## Contributing

Contributions are welcome, including contributions written with AI tools.

- Found a bug or a missing feature? [Create an issue](https://github.com/Finishxx/intellij-roc/issues).
- Want to change the code? Open a pull request. Run `./gradlew check` first.

A good first task is a feature that `roc-vscode` has and this plugin does not have yet.
The [IntelliJ custom language guide](https://plugins.jetbrains.com/docs/intellij/custom-language-support.html) explains how language plugins work.
