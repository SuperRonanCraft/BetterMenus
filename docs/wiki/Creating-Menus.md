## Your first menu
Create `plugins/BetterMenus/menus/main.yml` with this content:

```yaml
schema-version: 1
id: main
title: '<dark_aqua>Server Menu</dark_aqua>'
size: 27
items:
  welcome:
    slots: [11]
    material: BOOK
    name: '<green>Welcome</green>'
    lore:
      - '<gray>Click for a welcome message.</gray>'
    actions:
      left:
        - type: message
          value: '<gold>Welcome to our server!</gold>'
  help:
    slots: [13]
    material: COMPASS
    name: '<aqua>Help</aqua>'
    actions:
      left:
        - type: player-command
          value: help
  close:
    slots: [15]
    material: BARRIER
    name: '<red>Close</red>'
    actions:
      left:
        - type: close-menu
```

1. Run `/bm reload` and check that it succeeds.
2. Run `/bm open main`.
3. Test each button as an ordinary player as well as an operator.

The `id` is used by commands and navigation; it does not have to match the filename. It must be unique across all menus. This example has no additional menu permission, so players with the base command permissions can open it.

## Place an item in several slots
Change an item's slot list, for example `slots: [0, 8, 18, 26]`. Each location uses the same item definition and click actions. Do not overlap slots used by other items.

## Add navigation
Create a second menu with `id: help_menu`, then add this action to a button in `main`:

```yaml
actions:
  left:
    - type: open-menu
      value: help_menu
```

Both menus must exist when you reload. To return, give a button in `help_menu` an `open-menu` action with `value: main`.

Next: [Menu Configuration](Menu-Configuration) · [Actions](Actions) · [Online Editor](Online-Editor)
