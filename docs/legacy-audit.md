# Legacy audit

Audited clean `master` at `b0617b2` before implementation.

## Build and ownership
Root `acm-parent` aggregates `api`, `abstraction`, `1_14_4_R1`, `1_15_R1`; Java 8.
The API module depends on the abstraction and 1.15 wrapper. Inherited dependencies mix
Spigot/Bukkit 1.15.2, full Spigot 1.13.1, and abstraction API 1.8. Version modules
require full Spigot server artifacts. PlaceholderAPI 2.10.2 is compile-scoped,
Vault 1.7 is provided, AdvancedCustomItemAPI 1.5.0 is mandatory. HTTP repositories
and duplicate API dependencies impede reproducible builds. Root resource filtering
points at resources-filtered, while actual resources live in api/src/main/resources.
No tests, CI workflow, README or license file exists. Preserve SuperRonanCraft
attribution; do not invent a license or assume redistribution terms.

## Implementation inventory
- Entry: `me.SuperRonanCraft.AdvancedCustomMenu.Main`, JavaPlugin singleton;
  starts metrics/updater, dependency managers, YAML loading and events.
- `LoadMenus` recursively reads menus; filenames identify menus. Reload clears live
  state before validation. `FileManager` rewrites defaults and updates.yml.
- `Inventories` / `MenuHandler` / `Item` render per-player inventories, animated
  titles/items, random/first-empty slots, priorities and multiple inventory types.
- AdvancedCustomItemAPI handles item parsing, placeholders, NBT, arguments and
  player state. Item strings combine material/data/quantity; slots are one-based.
- `PlayerInfo` holds several Player-keyed maps and timer IDs. Close cleanup is
  incomplete; broad null catches mask invalid configuration and event failures.
- Click handling cancels only after testing current items; empty slots and drag
  handling lack comprehensive protection. Ownership uses stored inventory references.
- Commands include help/list/open/reload, item editing/creation and updater commands.
  Custom menu aliases use reflective CommandMap access; duplicate experimental
  registration implementations remain.
- `Handler`, `ViewHandler`, `MenuClickHandler` implement permissions, world, balance,
  points, inventory/experience costs, arguments, delays and click/shift restrictions.
- `Commands` parses string prefixes for player/console/op commands, navigation,
  titles, tellraw, action bars and proxy messaging. Temporary operator execution is
  inappropriate for the replacement. Delays persist in properties files.
- Vault, PlaceholderAPI and PlayerPoints wrappers are coupled to static managers.
- `ACMVersionMatcher`, wrapper modules and reflective TellRaw/ActionBar implementations
  use server internals for titles/packets now available through public APIs.
- Resources include config, creation, updates, five languages and Example/Tech menus.
  Legacy capitalization, polymorphic values and embedded mini-languages are unsuitable
  for a visual editor without a dedicated migration stage.

## Decisions
Retain Maven, author attribution, repository history and all original resource
examples (under docs/legacy-resources). Reuse the concepts of named items, ordered
click behavior, individual menu files and player-specific inventories.
Rewrite lifecycle, loading, registry, rendering, events, commands and action dispatch
because their static/global coupling and mandatory item API exceed the milestone.
Remove the four old runtime modules, NMS/reflection, metrics/updater, editor GUIs,
join items, animations, economy/points and legacy command mini-language from the build.
Original source remains retrievable at the audited Git revision. No runtime user
configuration directories are touched. Optional integrations and migration are deferred.
