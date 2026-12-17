# SentinelAC 3.0.0

Previous release: 2.10.0. Part of the Sentinel Suite 3.0.0 release (all five plugins are 3.0.0).

## Changes

- **One Sentinel Suite layout.** All five plugins are 3.0.0 with the same main-command shape (`help`, `version`, `reload`), the same `/… version` reply (name, version, author, server, live numbers), the same prefix/colours/messages and `sentinel.<plugin>.<action>` permissions. Old permission names stay as parents of the new ones, so existing LuckPerms grants keep working.
- **Folia.** `folia-supported: true`; every task runs on the matching global, region, entity or async scheduler (the same code runs on Paper).
- **Compatibility.** Paper 1.21 – 26.4.1, Leaf, Folia; Java 21 bytecode (runs on Java 25).
- **Paper 26.4 / 26.4.1.** The engine is updated to GrimAC 2.3.75 (PacketEvents 2.15.2, which knows 26.4.1); `minecraft.versions` now ends at 26.4.1. Grim's new shading layout (`packetevents-impl`) is mapped back in the runtime relocation; JetBrains annotations come from the Paper API.
- **Config.** The engine keeps its own `config-version`; the Sentinel section goes to `schema-version: 3` with `debug: false`, the Suite prefix `&8[&bSentinelAC&8]&r ` and the shared no-permission text. Only untouched old defaults are replaced; the previous file is saved once as `config.old.yml`. Engine comments and keys are edited line by line, never rewritten.
- **Folia.** The diagnostics drain and reload completion run on the global region scheduler (the engine already supports Folia).
- **`/sac version`** prints the Suite version block: version, author, server, engine version and diagnostics counters.
- **Data.** Violation history, databases and `punishments.yml` are untouched.

## Commands: old → new

| Old | New |
|---|---|
| `/sac version` | Suite format (version, author, server, engine, diagnostics) |
| `/sac help`, `reload`, `info`, `channels`, `recent`, engine subcommands | unchanged |

## Permissions: old → new

Old names keep working: each is a parent of its new name.

| Old | New |
|---|---|
| `sentinel.admin` | still works; `sentinel.ac.admin` grants it |
| `sentinel.<action>` | still works; `sentinel.ac.<action>` grants it (alerts, history, info, reload, version, help, …) |
| `sentinel.exempt` | still works; `sentinel.ac.bypass` grants it |

## Testing

`mvn clean verify` passes (unit tests, plugin.yml/config layout test, config migration tests in SentinelCommon). Folia and Paper 26.4.x were not run on a real server for this release; on Folia please watch the console after the first start and report any `IllegalStateException` about threads.

### Paper 26.4 / 26.4.1 status (CI run 50131247296)

- Every target from 1.21 to 26.3 passed the full matrix (native and ViaVersion servers, client probes).
- On 26.4 and 26.4.1 the JAR links against the API, starts, answers `/sac` commands and reloads on a real Paper server. The ViaVersion translation probe cannot run yet because no ViaVersion/ViaBackwards release supports 26.4.1 (latest 5.13.2), so older clients cannot join a 26.4.1 server through Via at all for now.
- On 26.4.x the engine's native Brigadier tab completion is unavailable (Mojang moved `ArgumentTypeInfos`); SentinelAC logs one error and falls back to standard completion. Commands work.
