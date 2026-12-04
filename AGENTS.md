# BetterMenus development conventions

This repository revives AdvancedCustomMenu as BetterMenus for MineCentral.
Keep inventory menus as the sole product scope. Read docs/architecture.md and
configuration.md before changing runtime behavior; update docs and CHANGELOG.md
with behavioral changes. The original audit is docs/legacy-audit.md.

- Single Maven module, Java 21 release target, Paper 1.21.11 minimum API.
- Run `mvn -B -ntp clean verify`; distinguish unit/mocked tests from live server tests.
- Use public Paper APIs, Adventure/MiniMessage and constructor injection.
- No NMS, reflection, global plugin singleton, mandatory integrations, telemetry,
  databases or background polling. Explicit editor/editorSync commands may make
  bounded HTTPS requests; normal menu operation must remain offline.
- Platform API dependencies must remain provided and absent from the plugin JAR.
- Models and parser remain independent of Bukkit; preserve versioned JSON-shaped YAML.
- Reject invalid/unknown properties with file/menu/item/path context. Validate the
  entire candidate before replacing active configuration. Never rewrite user YAML.
- Cancel every interaction in plugin-owned inventory views. Defer click actions;
  revalidate ownership/session and permissions before each action. Never grant op.
- Keep menu access, future item visibility and action conditions separate.
- Integrations must be feature-gated before referencing optional API classes.
- Scheduler boundaries must take the owning player. Do not advertise Folia support
  without a verified region-aware implementation and server testing.
- Preserve legacy resources and attribution. No license was supplied: do not invent one.
- Do not modify remote repository settings, force-push or publish releases.
