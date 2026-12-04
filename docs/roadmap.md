# Roadmap

## Milestone 1 — implemented

- Legacy audit, resource preservation, BetterMenus branding and one Maven module.
- Java 21/Paper 1.21.11 foundation with no mandatory plugin dependencies.
- Lifecycle, configuration/language loading, versioned immutable menu definitions.
- Strict parsing, slot validation, material checks, atomic candidate validation.
- Registry, chest rendering, per-player sessions, click/drag protection.
- Extensible action registry: message, player-command, open-menu, close-menu.
- Menu/action permissions, administrative commands, `/bm`, functional example.
- Automated parser/registry/configuration and mocked inventory-event tests.

Release gate still outstanding: execute the README live-server checklist on Paper
1.21.11, then independently verify newer Paper versions. Do not claim Folia support.

## Recommended next milestone

First complete live-server verification and add a compatible server test harness for
rendering, cancelled opens, creative transactions and shutdown. Then implement a
separate typed condition registry with permission/world/level conditions and clearly
separated menu access, item visibility and action requirements. Add item flags/glint
and a machine-readable schema, keeping editor round-trip fidelity as a design check.

## Later

- Optional PlaceholderAPI; delayed feature-gated Vault integration.
- Context/arguments with safe command argument handling; custom menu commands.
- Pagination, dynamic rendering, refresh budgets and item variants/components.
- Complete live Folia verification of entity scheduling, reloads across regions and lifecycle.
- Explicit, previewable legacy migration and expanded localization.
- MineCentral browser visual editor: initial local YAML import/export implementation
  in BetterRTP-Webapp; live exported-menu verification and richer previews remain.

No web editor, telemetry, synchronization, database, premium system, economy actions
or DeluxeMenus migration is part of the initial milestone.
