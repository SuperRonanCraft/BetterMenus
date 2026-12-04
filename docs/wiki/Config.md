## Main configuration
`plugins/BetterMenus/config.yml` selects the language file:

```yaml
schema-version: 1
language: en.yml
```

The language filename is resolved inside `plugins/BetterMenus/lang/`. To use a translation, copy the bundled language file, translate its messages, and select the new filename here. See [Language](Language).

## Menu files
Place individual `.yml` or `.yaml` files directly in `plugins/BetterMenus/menus/`. Subfolders are not loaded. Each file describes one menu with a unique `id`. An empty menus folder loads zero menus.

Use spaces for YAML indentation. Keep `schema-version: 1`. Unknown properties, duplicate YAML keys, unsupported types, and invalid menu references are rejected.

## Apply changes
Run `/bm reload`. All files are checked before the active configuration is replaced.

* If validation fails, the previous working configuration and menus remain active. Fix the console error and reload again.
* If validation succeeds, existing menu sessions are invalidated and their views close on the owning player's next tick. Open the menu again to test the new layout.

For editor backups and workspace replacement, see [Online Editor](Online-Editor).
