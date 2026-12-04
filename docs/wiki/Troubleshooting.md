## A menu does not appear
Check that the file is directly inside `plugins/BetterMenus/menus/`, uses `.yml` or `.yaml`, and has a unique `id`. Run `/bm reload` and read the console result. `/bm open` uses the menu's `id`, not its filename.

## Reload fails or changes do not apply
The previous configuration stays active when validation fails. Fix the reported filename, menu, item, or property and reload again. Common causes include duplicate slots, one-based slot numbering, unsupported materials, unknown fields, and links to missing menus.

## Permission denied
Check both the command permission and the menu's optional permission. An administrator opening a menu for another player does not bypass that player's menu access. Action permissions and permissions required by another plugin's command are separate.

## A command button does nothing
Use `player-command` with no leading slash. Confirm that the command works when the same player types it. Check the configured click type: a `right` action does not run on a left click. Placeholder tokens are not expanded.

## Editor upload or sync fails
Check outbound HTTPS connectivity to MineCentral and the workspace limits in [Online Editor](Online-Editor). Generate a fresh code if it expired or was already used. If server files changed after upload, create a fresh session with `/bm editor`.

## Restore a backup
Stop the server and preserve a copy of the current `menus/` directory. Copy the desired backed-up menu files from `editor-backups/` into `menus/`, removing unwanted newer menu YAML files from that directory. Restart and test the restored menus. Keep backups until you have verified the result.

## Folia and newer server versions
Folia loading is experimental. Use a test server and full restarts, and verify menus with players in different regions. Commands executed by menu buttons also depend on the target plugin's compatibility. The metadata flag alone is not a guarantee of Folia support. BetterMenus 0.1.0 targets Paper 1.21.11; do not assume compatibility with every newer version.

## Report a problem
[Open an issue](https://github.com/SuperRonanCraft/BetterMenus/issues) with your plugin version, server software/version, console errors, and a minimal menu that reproduces the issue. Remove private editor links, sync tokens, and other secrets before sharing logs.
