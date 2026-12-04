## Edit your server's menus
1. Run `/bm editor` as an operator or with `bettermenus.editor`.
2. Open the private link returned by the plugin.
3. Choose a menu, arrange its items, and edit names, lore, slots, and click actions.
4. Use **Assign this item to slots** to place copies of one item in several slots. Finish assignment mode to return to normal editing.
5. Select **Get sync command** and copy the generated command.
6. Run `/bm editorsync <token>` on your server, then open the changed menus to test them.

Keep the private editor link and sync code private. Uploaded editor sessions last 24 hours. Sync codes expire after 15 minutes and are single-use, even if the plugin rejects the downloaded content during validation.

## Start without uploading
Open the [BetterMenus editor](https://www.minecentral.net/plugins/bettermenus/editor) directly to work with local menu files. Download the YAML and place it in `plugins/BetterMenus/menus/`, then run `/bm reload`.

If the browser offers a saved draft, restore it to resume your work or delete it to continue with a fresh workspace. A browser draft is not a server backup.

## What syncing changes
**Sync replaces the entire menu workspace**, including deleting menu YAML files removed in the editor. Make sure the editor contains every menu you intend to keep before applying it. This also applies to sync commands generated from a local workspace.

The plugin validates YAML, supported materials, slot placement, and menu links before activating changes. Existing menu files are backed up under `plugins/BetterMenus/editor-backups/`. `config.yml`, language files, and non-YAML files in the menus directory are preserved.

If server files changed since you uploaded them, syncing is rejected. Run `/bm editor` again to start from the latest server files. If a token was consumed, generate a new sync command after fixing the error.

## Limits
* Up to 32 menu files.
* Up to 128 KiB per file and 1 MiB per serialized workspace.
* Flat filenames containing letters, digits, underscores, or hyphens, followed by `.yml` or `.yaml`, up to 100 characters before the extension.
* No nested directories or symbolic links in the sync workspace.

Normal menu operation is offline. Only explicit editor commands contact MineCentral.
