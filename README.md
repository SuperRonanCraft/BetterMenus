# BetterMenus

A lightweight, offline inventory menu plugin for the MineCentral ecosystem, revived
from AdvancedCustomMenu by SuperRonanCraft. This first milestone supports chest
menus, MiniMessage formatting, structured actions, permissions and validated reloads.
No account, network connection or other plugin is required at runtime.

## Build and install

Build with JDK 21+ and Maven 3.9+: `mvn -B -ntp clean verify`.
Copy `target/BetterMenus-0.1.0-SNAPSHOT.jar` into a **Paper 1.21.11** server's
`plugins/` directory, then start the server with Java 21. First start creates
`plugins/BetterMenus/config.yml`, `lang/en.yml` and `menus/example.yml`.
Use a test server first. This repository has automated and mocked-event tests;
no live-server compatibility certification is implied.

Paper 26.1+ requires Java 25; compatibility with those versions remains unverified.
Spigot and Folia are not supported in this milestone. See the
[Paper requirements](https://docs.papermc.io/paper/getting-started/).

## Usage

- `/bm` or `/bettermenus help`: help (`bettermenus.use`, default everyone).
- `/bm list`: accessible menu IDs (`bettermenus.list`, default op).
- `/bm open example`: open a menu (`bettermenus.open`, default everyone).
- `/bm open example PlayerName`: also requires `bettermenus.open.others` (default op).
- `/bm reload`: validate and apply all files (`bettermenus.reload`, default op).

`bettermenus.admin` grants command administration, but does not bypass menu access.
The target player's menu permission is checked even for administrative opens.
The example grants `bettermenus.menu.example` to everyone. Custom menu permissions
must be assigned through your server's permissions system.

Edit individual YAML files in `plugins/BetterMenus/menus/`, then `/bm reload`.
Invalid reloads retain the active configuration and open sessions; successful
reloads close current menus and cancel queued actions.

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
