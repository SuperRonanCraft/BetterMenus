# Changelog

## 0.1.0 — 2026-12-04

- Publish new Maven release versions from master through GitHub Actions and the signed MineCentral release importer.

- Add `/bm editor` and `/bm editorsync <token>` with private uploads, single-use workspace sync, conflict checks, validation, backups and interrupted-swap recovery.

- Added the plugin-owned version-1 menu JSON Schema for the MineCentral visual editor.

- Matched BetterRTP command help conventions: permission-filtered Help entries,
  command-specific Usage entries, & colors and the actual `%command%` alias.
- Existing language files receive missing Help/Usage defaults in memory without
  being rewritten; custom section values are validated during reload.

- Enabled `folia-supported: true` for experimental loading on a Folia test server;
  live Folia compatibility remains unverified.
- Fixed Folia startup/disable failures from BukkitScheduler.cancelTasks by using
  the public entity scheduler and tracked task cancellation on Paper and Folia.
- Scheduled menu opens, action callbacks and reload closures on player owner threads;
  added concurrent session storage, snapshot visibility and stale-session guards.
- Added scheduler retirement/cancellation, reload race and cross-player command tests.
- Log original startup/reload exceptions with full stack traces. Folia hot-unload
  remains unsupported; use full server restarts for testing.

## 0.1.0-SNAPSHOT — BetterMenus foundation

- Revived AdvancedCustomMenu as BetterMenus; preserved author, history and examples.
- Replaced legacy modules and mandatory item API with a Java 21/Paper 1.21.11 module.
- Added versioned menu/config/language loading, strict validation and safe reloads.
- Added chest rendering, owned player sessions, click/drag protection and cleanup.
- Added structured message/player-command/open-menu/close-menu actions and permissions.
- Added `/bettermenus` (`/bm`) help/list/open/reload commands and example menu.
- Removed runtime NMS/reflection, update checks, metrics and unrelated legacy features.
- Added automated parsing/action/event tests and development/migration documentation.
- Live-server compatibility and newer Paper/Folia verification remain outstanding.
