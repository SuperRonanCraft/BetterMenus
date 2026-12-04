## Menu fields

| Field | Meaning |
| --- | --- |
| `schema-version` | Required; use `1`. |
| `id` | Required unique lowercase menu identifier. |
| `title` | Required menu title, using MiniMessage formatting. |
| `size` | Required: `9`, `18`, `27`, `36`, `45`, or `54` slots. |
| `permission` | Optional extra permission required to open this menu. |
| `items` | Required mapping of item identifiers to item definitions; `{}` is allowed. |

Menu IDs and item identifiers use lowercase letters, digits, underscores, and hyphens. The first character must be a letter or digit.

## Item fields

| Field | Meaning |
| --- | --- |
| `slots` | Required nonempty list of distinct, zero-based slot numbers. |
| `material` | Required non-air item material, such as `BOOK`, `COMPASS`, or `BARRIER`. |
| `amount` | Defaults to `1`; must be within 1–64 and the material's stack limit. |
| `name` | Optional display name using MiniMessage. |
| `lore` | Optional list of MiniMessage text lines. |
| `actions` | Optional click mappings; see [Actions](Actions). |

## Slot numbering
Count left to right, starting at **0**, not 1. For a three-row menu:

```text
 0  1  2  3  4  5  6  7  8
 9 10 11 12 13 14 15 16 17
18 19 20 21 22 23 24 25 26
```

The final slot is `size - 1`. Items cannot share a slot. Repeating one item across several slots is supported through its `slots` list.

## Text formatting
Use MiniMessage tags in menu titles, item names, lore, and message actions:

```yaml
name: '<gold><bold>Server Help</bold></gold>'
lore:
  - '<gray>Left-click to open help.</gray>'
  - '<aqua>Ask a staff member if you need assistance.</aqua>'
```

`&` color codes are used in command help, not in these menu fields. PlaceholderAPI tokens such as `%player_name%` are not expanded in this version.

## Supported scope
Version 1 does not support item glint settings, custom model data, animations, automatic pagination, visibility conditions, economy costs, refresh intervals, or custom command aliases. Do not add those properties to a menu file.
