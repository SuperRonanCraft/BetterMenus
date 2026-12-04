## Click types
Each item can define separate ordered action lists under `left`, `right`, `shift-left`, and `shift-right`. A click list supports at most 32 actions.

```yaml
actions:
  left:
    - type: message
      value: '<green>Opening help...</green>'
    - type: player-command
      value: help
  right:
    - type: close-menu
```

## Action reference

| Type | Value | Behavior |
| --- | --- | --- |
| `message` | Nonblank MiniMessage text | Sends a message, then continues. |
| `player-command` | Command without the leading `/` | Runs as the clicking player; failure stops the list. |
| `open-menu` | Existing menu ID | Checks target access, opens that menu, and ends the list. |
| `close-menu` | Omit `value` | Closes the current menu and ends the list. |

Commands use the player's existing permissions. There is no console-command or operator-elevation action. For example, `value: rtp` calls the player's `/rtp` command if BetterRTP is installed and the player has its required permissions. Commands are literal: player-name placeholders and dynamic arguments are not substituted.

## Restrict an action
Every action may have an optional `permission`:

```yaml
actions:
  left:
    - type: player-command
      value: rtp
      permission: bettermenus.action.travel
```

Grant that node through your permissions plugin. The action permission does not grant the destination command's permissions. A denied action stops the remaining list.

Menu items cannot be taken out of the menu. Shift clicks only execute their configured actions; they never transfer items. Number-key, offhand, and double-click interactions do not execute actions.
