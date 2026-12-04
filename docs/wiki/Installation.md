## Requirements

BetterMenus 0.1.0 targets **Paper 1.21.11 with Java 21**. No other plugin is required for normal menu operation. Spigot is not supported by this milestone. Folia loading is experimental; compatibility has not been fully verified.

## Install
1. Download the JAR from [MineCentral](https://www.minecentral.net/plugins/bettermenus/releases).
2. Stop your server and put the JAR in `plugins/`.
3. Start the server. BetterMenus creates its own data folder.
4. Join as an operator and run `/bm open example`.
5. Try the message, help command, navigation, and close buttons.

```text
plugins/BetterMenus/
  config.yml
  lang/
    en.yml
  menus/
    example.yml
```

Create your own menu using [Creating Menus](Creating-Menus), or open your current menus with `/bm editor`.

## Update
Back up `plugins/BetterMenus/`, stop the server, replace the old JAR, and restart. Keep only one BetterMenus JAR installed. Use full restarts for plugin updates, especially on Folia. `/bm reload` reloads configuration; it does not replace the running plugin.

Coming from AdvancedCustomMenu? Read [Migration](Migration) first. Existing legacy files are not converted automatically.
