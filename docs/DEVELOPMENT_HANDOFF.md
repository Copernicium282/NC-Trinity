# Development handoff

## M0 — NeoForge 1.21.1 skeleton

Target: Minecraft 1.21.1, NeoForge 21.1.268, Java 21, Parchment 2024.11.17, ModDevGradle 2.0.148.

Changes:
- Old 1.12.2 sources moved to `legacy-src/` (not compiled).
- New build: `build.gradle`, `settings.gradle`, `gradle.properties`, Gradle 9.8.2 wrapper.
- `src/main/java/trinity/Trinity.java` — minimal `@Mod` entry point.
- `src/main/templates/META-INF/neoforge.mods.toml` — expanded by `generateModMetadata`.
- `docs/PORT-1.21.1.md`, updated README, CI on JDK 21.

Commands:

| Command | Result |
|---|---|
| `./gradlew build --no-daemon` | **BUILD SUCCESSFUL in 5m 48s** (2026-12-29; first run downloaded Minecraft 1.21.1 / NeoForge 21.1.268 artifacts). Output: `build/libs/trinity-1.21.1-1.5.g.jar` (1.4K), expanded `neoforge.mods.toml` verified. |

### M1 — NC-Neoteric dependency integration

Pinned `maven.modrinth:nuclearcraft-neoteric:1.3.18` and
`maven.modrinth:nuclear-radiation:1.0.18` via `https://api.modrinth.com/maven`; declared both
in `src/main/templates/META-INF/neoforge.mods.toml` (`ordering="AFTER"`, `side="BOTH"`).
`trinity.compat.NeotericCompat` imports `igentuman.nc.api.ILongEnergyStorage` to prove the
compile link to Neoteric's public API (checked against the NuclearCraft-Neoteric 1.3.18 source).

| Command | Result |
|---|---|
| `./gradlew build --no-daemon` | **BUILD SUCCESSFUL in 48s** |
| `./gradlew runServer --no-daemon` (headless smoke) | Mod List loaded `Trinity 1.5.g`, `NuclearCraft: Neoteric 1.3.18`, `Nuclear Radiation 1.0.18`; server reached `Done (5.162s)!` and `Trinity loaded for Minecraft 1.21.1 / NeoForge`. Process ended by timeout because Gradle dev-run stdin is not attached; no mod-loading errors. |

Non-fatal log warning: one Neoteric recipe (`nuclearcraft:crystallizer/polonium`) references
`mekanism:pellet_polonium`; Mekanism is not a declared dependency of Trinity.

### M2 — Foundation (registries, config, creative tab, datagen)

- `trinity.config.TrinityConfig`: 23 config values ported from `legacy-src/.../TrinityConfig.java`
  with identical keys, defaults and bounds, using `ModConfigSpec`; registered as COMMON
  `trinity.toml` via `ModContainer#registerConfig`.
- `trinity.registry.*`: `DeferredRegister` holders for blocks, items, fluid types/fluids,
  block entities, entities, menus, sounds, data components, and creative tabs (no dummy entries).
  `TrinityCreativeTabs.TRINITY` is a real tab using vanilla `Items.TNT` as its icon.
- `trinity.datagen.TrinityDataGen` / `TrinityLangProvider`: `GatherDataEvent` client provider
  emitting `src/generated/resources/assets/trinity/lang/en_us.json` (creative tab title plus all
  config descriptions from legacy `en_us.lang`).
- `build.gradle`: added `data` run configuration and `src/generated/resources` as a resource root
  with `duplicatesStrategy = FAIL`; `.gitignore` ignores the datagen cache.

| Command | Result |
|---|---|
| `./gradlew build runData --no-daemon` | **BUILD SUCCESSFUL in 13s**; provider `Languages: en_us for mod: trinity` wrote 25 translation keys |
| `./gradlew build runData --no-daemon` (after dropping deprecated `bus = ...`) | **BUILD SUCCESSFUL in 11s**, no compiler warnings, generated files unchanged |

Known gaps: no gameplay content yet (M3+); `runGameTestServer` has no tests yet.
