## Select a language
The default language is `plugins/BetterMenus/lang/en.yml`. Copy it to another filename in the same directory, translate the text, and set `language` in `config.yml` to that filename. Run `/bm reload` to apply changes.

Start from the [complete bundled language file](https://github.com/SuperRonanCraft/BetterMenus/blob/master/src/main/resources/lang/en.yml). Preserve its keys and replacement tokens. Missing required general messages can cause validation to fail.

## General messages
General plugin messages use MiniMessage formatting. Keep any supplied replacement tokens, such as `<value>`, intact so the plugin can insert the relevant text.

## Command help
The `Help` and `Usage` sections follow BetterRTP's convention: `&` color codes and `%command%` for the alias the player typed.

```yaml
Help:
  Prefix: '&8[&bBetterMenus&8] '
  Help: '&b/%command% help &7- Show command help'
```

This is a small customization example, not a replacement for the entire language file. Edit matching entries in your copy. Help only lists commands the sender may use. Keep argument markers such as `<menu>` as literal text in help and usage messages.

Missing help/usage and editor message entries fall back to bundled defaults, so older language files are not overwritten automatically.
