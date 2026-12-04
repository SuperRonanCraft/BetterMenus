## From AdvancedCustomMenu to BetterMenus
BetterMenus is a revival with a new configuration format. It uses `plugins/BetterMenus/` and does not read or overwrite `plugins/AdvancedCustomMenu/`. There is no automatic converter in version 0.1.0.

1. Back up your legacy plugin JAR and data folder.
2. Test BetterMenus on a separate server, running one menu plugin at a time.
3. Rebuild one menu using [Creating Menus](Creating-Menus) or the [Online Editor](Online-Editor).
4. Test permissions, every click action, and navigation as an ordinary player.
5. Migrate remaining menus before replacing your production setup.

## Important differences

| Legacy concept | BetterMenus version 1 |
| --- | --- |
| Filename-based menu identity | Explicit unique lowercase `id`. |
| One-based slots | Explicit zero-based `slots` lists. |
| Row count | `size` in slots: 9 through 54, in multiples of 9. |
| Legacy color codes in menu text | MiniMessage tags. |
| Command handler prefixes | Structured `message`, `player-command`, `open-menu`, and `close-menu` actions. |
| Random/fill/empty slot expressions | List each intended slot explicitly. |

Legacy animations, frames, economy costs, custom aliases, conditions, and placeholders do not have equivalent support in the initial release. Preserve the originals and redesign menus around supported features. Never replace a legacy elevated command with automatic operator permissions.

Historical resources remain in the [legacy resource archive](https://github.com/SuperRonanCraft/BetterMenus/tree/master/docs/legacy-resources).
