# Intellij-roc

At the moment in the early stages of development.

Supports:

- syntax highlighting
- Roc language server features through the Language Server Protocol (LSP).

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

# Contributing

If you are missing some feature or see a bug, feel free to create an issue!

Code contributions are always welcome - just create a merge request. There is a
lot of low-hanging fruit,
see [Custom Language Support](https://plugins.jetbrains.com/docs/intellij/custom-language-support.html?from=jetbrains.org)
and [Custom Language Support Tutorial](https://plugins.jetbrains.com/docs/intellij/custom-language-support-tutorial.html?from=jetbrains.org)



