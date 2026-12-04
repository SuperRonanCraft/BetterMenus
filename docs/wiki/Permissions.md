## Built-in permissions

| Permission | Default | Purpose |
| --- | --- | --- |
| `bettermenus.use` | Everyone | Base command and help. |
| `bettermenus.open` | Everyone | Open a menu for yourself. |
| `bettermenus.list` | Operators | List accessible menus. |
| `bettermenus.open.others` | Operators | Open menus for another player. |
| `bettermenus.reload` | Operators | Reload plugin files. |
| `bettermenus.editor` | Operators | Editor upload and workspace sync. |
| `bettermenus.menu.example` | Everyone | Access the bundled example. |
| `bettermenus.admin` | Operators | Includes all command permissions above. |

`bettermenus.admin` does not bypass custom menu or action permissions.

## Restrict a menu
Add a permission at the top level of its YAML:

```yaml
permission: bettermenus.menu.travel
```

Grant the node using your permissions plugin. With no menu permission (or an empty string), there is no extra menu-specific restriction.

Command access and menu access are separate. A player needs `bettermenus.open` and any permission configured on the requested menu. Administrative opens check the target player's menu access too.

## Restrict individual actions
Add `permission` to the specific action object. This checks access when the action executes; it does not hide the item. See [Actions](Actions).
