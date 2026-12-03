# Architecture

## Baseline decision

Use one Maven JAR and Java 21/Paper 1.21.11 as the minimum API baseline. This provides
public Adventure inventory titles and item metadata without compatibility modules.
The current [Paper Java requirements](https://docs.papermc.io/paper/getting-started/)
list Java 21 for 1.20–1.21.11 and Java 25 for 26.1+. Choosing the last 1.21 API lets
this milestone support that baseline without NMS. Compilation is not proof of
26.x runtime support. Spigot lacks the selected Paper/Adventure API contract; no
Spigot or Folia support is claimed. Paper and SnakeYAML are provided dependencies;
JUnit/Mockito are test-only. The JAR bundles only project classes and resources.

## Responsibilities

| Component | Responsibility |
| --- | --- |
| BetterMenusPlugin | Composition root, default installation, lifecycle and reload transaction |
| YamlReader | Safe YAML objects, duplicate-key rejection, no object tags/collection aliases |
| MenuParser | Platform-independent schema validation and immutable definitions |
| ConfigurationLoader | Config/language/menu candidate snapshot, IDs and navigation validation |
| MenuRegistry | Immutable active definitions replaced only after successful validation |
| MenuRenderer / ItemFactory | Public API chest inventories, material checks, MiniMessage items |
| MenuSession / MenuService | UUID ownership, inventory identity, per-player lifecycle and access |
| MenuListener | Cancellation, supported click mapping, deferred bounded action execution |
| ActionRegistry / BuiltinActions | Extensible validation and execution contracts; four initial types |
| BetterMenusCommand | Command permissions, explicit targets, help and filtered completion |
| Messages | Language snapshot and escaped dynamic message values |
| MenuScheduler / PaperMenuScheduler | Player-aware scheduling boundary with synchronous Paper implementation |

Constructor injection supplies dependencies. There is no static manager or plugin
singleton. Model records contain only Java values; parser tests do not require a server.
The immutable definitions can later map directly to editor JSON.

## Events and actions

InventoryHolder identity determines ownership, never titles. All clicks and drags
in an owned view are cancelled, including the bottom inventory and empty slots.
Only left/right/shift-left/shift-right on configured top slots dispatch actions.
Previously cancelled events do not dispatch. One pending sequence per session and a
32-action configuration limit bound execution. Work runs next tick, checking live
session identity and menu/action permissions before each action. Open/close actions
terminate the sequence; commands that change the inventory invalidate the session.
A reentry guard protects opens during inventory event callbacks. No automatic
on-open actions exist, so cyclic navigation is user-driven rather than recursive.
Player commands run as the player, never with temporary op or console authority.
There is no argument or placeholder interpolation in commands in this milestone.

## Reload and shutdown

The loader builds a complete snapshot before active state changes. Syntax, schema,
material, duplicate ID, language and navigation errors reject it. Failed validation
leaves old menus/messages/sessions intact. Success cancels queued work, closes owned
inventories, replaces the registry and language. Everything currently runs on the
Paper main thread; no asynchronous shared-state mutation occurs. Disconnect and
close clean up UUID entries; shutdown cancels tasks, closes menus and unregisters listeners.
Defaults are installed only if missing, and an existing menus directory is respected.

## Extension boundaries (future, not implemented)

Register additional action handlers with `ActionRegistry.register(type, validator,
handler)` at composition time; no core dispatcher changes are required. `false`
stops the ordered sequence. This is an internal extension seam, not yet a versioned
cross-plugin API.

Conditions should use a separate typed registry with per-type validation/evaluation,
mirroring the action registry. Keep distinct model properties for menu access,
item visibility and action requirements; never reuse visibility as authorization.
This milestone implements only explicit menu/action permission strings. Rich condition
configuration, variants and condition registration are deferred to the next engine phase.

Optional integrations will be constructed through a dedicated integration boundary
only after enabled-plugin checks; no optional APIs/classes are referenced today.
Keep placeholders in display text separate from command argument handling. Future
console commands must remain administrator-authored and must not accept unvalidated
placeholder/argument concatenation. Folia requires a tested owner/region scheduler,
thread-safe registries/session handling and correct cross-player command dispatch;
an interface alone is not compatibility.
