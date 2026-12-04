# Configuration version 1

All files use UTF-8 YAML and `schema-version: 1`. Unknown menu properties, duplicate
YAML keys, implicit type coercion and unsupported versions are rejected. Collections
use ordinary objects/lists suitable for JSON; aliases and arbitrary YAML object tags
are disallowed. Each document is capped at one million code points.

`config.yml` contains `schema-version` and `language` (a filename inside `lang/`,
such as `en.yml`). The language file contains the version plus all message keys in
the bundled `lang/en.yml`. General messages use MiniMessage; `<value>` is inserted as
plain text. Missing required general messages reject reload.

Command help follows BetterRTP's convention: `Help.Prefix`, `Help.Main`, and one
entry per command (`Help.Help`, `Help.List`, `Help.Open`, `Help.OpenOthers`,
`Help.Reload`). A separate `Usage` section contains `Help`, `List`, `Open`,
`OpenOthers` and `Reload` entries for incorrect command arguments. Both sections use
`&` color codes and `%command%`, replaced with the alias actually typed (e.g. `bm`
or `bettermenus`). Argument syntax such as `<menu>` is literal text in these sections.
Help displays only permitted subcommands; `OpenOthers` additionally requires
`bettermenus.open.others`. Root `/bm` and `/bm help` share the same help output.

Missing Help/Usage entries fall back to bundled English defaults in memory, so older
language files keep loading without being overwritten. Add the sections from the
bundled `lang/en.yml` to customize them. The previous lowercase `help` string is
superseded by these entries. Invalid configured values still reject reload.

Menus are individual `.yml` or `.yaml` files directly inside `menus/`. The filename
is diagnostic context; `id` is the stable unique identifier. No recursive folder
loading is implemented. An empty directory deliberately loads zero menus.

```yaml
schema-version: 1
id: travel
title: '<aqua>Travel</aqua>'
size: 27
permission: bettermenus.menu.travel
items:
  greeting:
    slots: [0, 8]
    material: BOOK
    amount: 1
    name: '<green>Hello</green>'
    lore: ['<gray>Click me</gray>']
    actions:
      left:
        - type: message
          value: '<gold>Welcome!</gold>'
          permission: bettermenus.action.greeting
        - type: close-menu
```

| Property | Contract/default |
| --- | --- |
| id / item keys | Lowercase letters, digits, `_`, `-`; first character letter or digit |
| title | Required MiniMessage string |
| size | Required integer: 9, 18, 27, 36, 45 or 54 |
| permission | Optional string; empty means no additional menu permission |
| items | Required object; may be empty |
| slots | Nonempty integer list, **zero-based**, 0 through size−1; no overlap/repetition |
| material | Required public API material name (e.g. STONE); must be a non-air item |
| amount | Integer, default 1; 1–64 and no greater than the material's stack limit |
| name / lore | Optional MiniMessage string / list of strings; defaults empty |
| actions | Optional object; keys left, right, shift-left, shift-right |

Each click maps to an ordered list of at most 32 objects with `type`, optional
`value` (default empty), and optional `permission` (default empty). Unknown action
properties/types fail validation. Action permissions are checked immediately before
execution in addition to menu permission; denial stops the sequence.

| Action type | Value and behavior |
| --- | --- |
| message | Nonblank MiniMessage text; continues |
| player-command | Nonblank literal command without leading slash or control characters; player authority; failure stops |
| open-menu | Existing stable menu ID; target permission checked; terminates sequence |
| close-menu | No value (or empty string); terminates sequence |

Command text has no dynamic placeholders or player arguments. `%player_name%` and
similar tokens remain literal. Configuration authors are trusted administrators.
Shift clicks can invoke explicitly configured actions but never transfer inventory
items. Number-key, offhand and double-click interactions are cancelled without actions.

Validation reports filenames, menu IDs and item/property paths where available.
Fix the reported error then run `/bm reload`. All files are validated before the
active registry is replaced; invalid reloads keep the previous configuration.
Glint, flags, model data, components, custom command aliases, conditions, refresh,
pagination and optional plugin placeholders are future features, not valid v1 fields.


## Visual editor contract

The browser editor targets this menu format. The plugin-owned structural JSON Schema
is packaged as `META-INF/bettermenus-menu.schema.json`. It describes individual menu
objects; the runtime parser additionally checks slot bounds relative to menu size,
overlap across items, material support/stack limits and navigation across menus.
The webapp exposes a reviewed copy at `/schemas/bettermenus/menu-v1.schema.json`.
Update the source here before synchronizing the webapp copy.

The initial editor at `/editor/bettermenus` imports and downloads individual menu
files. Copy downloads into `plugins/BetterMenus/menus/` and use `/bm reload`.
The plugin remains fully offline and has no editor upload/sync commands yet.
