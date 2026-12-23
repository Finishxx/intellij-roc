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

If **Automatic** mode uses a downloaded release, an update changes which release it uses.
An update does not change a **Fixed path** setting, which names a Roc executable.
Check fixed paths before you delete a release folder.

# Contributing

If you are missing some feature or see a bug, feel free to create an issue!

Code contributions are always welcome - just create a merge request. There is a
lot of low-hanging fruit,
see [Custom Language Support](https://plugins.jetbrains.com/docs/intellij/custom-language-support.html?from=jetbrains.org)
and [Custom Language Support Tutorial](https://plugins.jetbrains.com/docs/intellij/custom-language-support-tutorial.html?from=jetbrains.org)



