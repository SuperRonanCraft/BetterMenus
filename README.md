# BetterMenus

A lightweight inventory menu plugin for the MineCentral ecosystem, revived
from AdvancedCustomMenu by SuperRonanCraft. This first milestone supports chest
menus, MiniMessage formatting, structured actions, permissions and validated reloads.
Normal menu operation requires no account, network connection or other plugin.
Optional editor commands contact MineCentral only when invoked.

## User wiki

Start with the [BetterMenus wiki](https://github.com/SuperRonanCraft/BetterMenus/wiki)
for installation, menu creation, commands, permissions, and online editor syncing.
The editable wiki source is maintained in [docs/wiki](docs/wiki/Home.md).

## Build and install

Build with JDK 21+ and Maven 3.9+: `mvn -B -ntp clean verify`.
Copy `target/BetterMenus-0.1.0-SNAPSHOT.jar` into a **Paper 1.21.11** server's
`plugins/` directory, then start the server with Java 21. First start creates
`plugins/BetterMenus/config.yml`, `lang/en.yml` and `menus/example.yml`.
Use a test server first. This repository has automated and mocked-event tests;
no live-server compatibility certification is implied.

Paper 26.1+ requires Java 25; compatibility with those versions remains unverified.
Spigot and Folia are not supported in this milestone. The `folia-supported: true`
metadata flag permits experimental loading on a Folia test server. Player actions,
command opens and reload closures now use the public entity scheduler on both Paper
and Folia. Live Folia compatibility remains unverified; use full server restarts,
not plugin hot-unload/reload tools. See the
[Paper requirements](https://docs.papermc.io/paper/getting-started/).

## Usage

- `/bm` or `/bettermenus help`: help (`bettermenus.use`, default everyone).
- `/bm list`: accessible menu IDs (`bettermenus.list`, default op).
- `/bm open example`: open a menu (`bettermenus.open`, default everyone).
- `/bm open example PlayerName`: also requires `bettermenus.open.others` (default op).
- `/bm reload`: validate and apply all files (`bettermenus.reload`, default op).
- `/bm editor`: upload menus and open a private online editor (`bettermenus.editor`, default op).
- `/bm editorsync <token>`: apply the saved workspace with validation and backups (same permission).

Online sync replaces all menu YAML files, including removed menus. Uploaded server
files must still match their baseline. Backups are stored in `editor-backups/`;
config.yml and language files are preserved. See [editor setup and limits](docs/configuration.md#visual-editor-contract).

Help text is customized through `Help` and `Usage` in `lang/en.yml`, using BetterRTP-style
`&` colors and `%command%`. Help only lists commands the sender can use.

`bettermenus.admin` grants command administration, but does not bypass menu access.
The target player's menu permission is checked even for administrative opens.
The example grants `bettermenus.menu.example` to everyone. Custom menu permissions
must be assigned through your server's permissions system.

Edit individual YAML files in `plugins/BetterMenus/menus/`, then `/bm reload`.
Invalid reloads retain the active configuration and open sessions; successful
reloads invalidate current menus immediately, close them on each player’s next tick,
and cancel queued actions.

## Verification on a server

1. With no optional plugins, open the example as an ordinary player; test message,
   `/help`, reopening and closing buttons.
2. Try taking items via empty slots, shift-click, hotbar keys, offhand swap, dragging,
   double-click, outside clicks and creative mode. No menu items should escape.
3. Deny a menu/action permission; check self-open, admin-target open and action denial.
4. Introduce an invalid slot or YAML syntax error and reload: old menus must still work.
   Fix it and reload: old inventories should close and new definitions should apply.
5. Queue a click then close/disconnect; confirm no delayed action executes. Stop/restart
   the server with menus open and verify inventories and logs remain clean.

See [configuration](docs/configuration.md), [architecture](docs/architecture.md),
[roadmap](docs/roadmap.md), [legacy audit](docs/legacy-audit.md) and
[migration notes](docs/legacy-migration.md). Original resources are preserved in
`docs/legacy-resources/`; old server data is never migrated or overwritten automatically.

No license file existed in the legacy repository. Existing author attribution is
preserved; licensing needs an owner decision before distribution terms are declared.

## Experimental Folia verification

On the test Folia server, replace the previous JAR and restart fully. Confirm startup
and shutdown have no Bukkit scheduler exceptions. Test `/bm open example`, all click
actions, `/bm reload`, and console/admin opens targeting a player in a distant region.
Reload while menus are open in different regions: old actions must stop immediately,
and each old view should close on its owner's next tick without closing a newer menu.
Player commands also depend on the destination command/plugin being Folia compatible.
Normal server stop disconnects Folia players before plugin disable. Live plugin
unloading with players still connected is unsupported: disable cannot safely schedule
cross-region inventory closure after the plugin has been marked disabled.

## Automatic releases

Push a new non-SNAPSHOT Maven version to `master` to build, test and publish a
GitHub Release for MineCentral. See [release setup](docs/releases.md) for webhook
configuration and private-repository access. Snapshot pushes run verification only.
