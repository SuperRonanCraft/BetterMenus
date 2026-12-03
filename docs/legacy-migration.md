# Legacy migration considerations

BetterMenus uses its own `plugins/BetterMenus/` data folder. It neither reads nor
rewrites `plugins/AdvancedCustomMenu/`. Back up old data before testing. Run one menu
plugin at a time during migration testing to avoid overlapping commands/features.
There is no automatic converter in this milestone.

The original resource tree is preserved verbatim in `docs/legacy-resources/`,
including Example/Tech menus, config, creation, updates and all five language files.
The old Java modules remain available through Git at `b0617b2`.

Future migration must explicitly translate:

- Filename-based IDs to stable lowercase IDs with collision detection.
- One-based Slot/Slots and random/empty/fill expressions to explicit zero-based lists.
- Rows to size; legacy color codes to MiniMessage with escaping.
- Item/data/amount strings and legacy materials to modern material/component values.
- Frames, priorities and view handlers to variants/refresh/visibility conditions.
- Click-handler command prefixes to structured ordered actions with permission checks.
- Vault/points/items/experience costs only when supported and dependencies present.
- Custom aliases, arguments and cooldown persistence only with explicit semantics.

Never translate operator elevation into an equivalent action. Flag unsupported
features rather than silently discarding them. Produce a dry-run report and separate
output directory before allowing an administrator to activate migrated menus.
