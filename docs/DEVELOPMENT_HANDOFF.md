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

### M3 first slice — Shielded Containers

Ported `light_container`, `medium_container`, `heavy_container` blocks/items and
`light_shielded_pig`, `medium_shielded_pig`, `heavy_shielded_pig` items with 9-slot block entity,
radioactive-only one-item slots, menu/screen, right-click opening, shift-click transfer,
drop/place contents persistence, NR `IShieldingBlock`/`IRadiatingContainer`/`RadiationBindings`
radiation behavior and tooltips, creative tab entries, datagen models/lang, and three GameTests.
See `docs/SHIELDED_CONTAINER_MIGRATION.md` for mapping and blockers (legacy 1.12 radiation config
formula / `RadioactiveSource2` / legacy PIG registration bug / recipes deferred to M5).

| Command | Result |
|---|---|
| `./gradlew compileJava` | **BUILD SUCCESSFUL in 9s** |
| `./gradlew runData` | **BUILD SUCCESSFUL in 8s**; all providers finished; generated 3 blockstate JSONs, 3 block models, 6 item models, updated `en_us.json` (13 files written) |
| `./gradlew runGameTestServer` (initial run) | Failed 1 of 3 tests: right-click assertion called `useItemOn` and observed `PASS_TO_DEFAULT_BLOCK_INTERACTION`; fixed test to call the `useWithoutItem` path |
| `./gradlew runGameTestServer` | **BUILD SUCCESSFUL in 13s**; `3 GAME TESTS COMPLETE`, `All 3 required tests passed :)` (slot/shift-click, drop/place persistence, radiation/registration/right-click) |
| `./gradlew build` | **BUILD SUCCESSFUL in 863ms**; `build/libs/trinity-1.21.1-1.5.g.jar` assembled |
| `./gradlew runServer` (headless boot, timeout 90s) | Mod list loaded Trinity 1.5.g + Neoteric 1.3.18 + NR 1.0.18; logged `Trinity loaded for Minecraft 1.21.1 / NeoForge` and `Done (2.153s)!`; exited by timeout (`124`) after boot check because dev-run stdin was not attached. Non-fatal Neoteric recipe warning for `mekanism:pellet_polonium` remains. |

Client rendering (screen, block/item models, GUI texture) is **unverified** until observed in a
running client.

### M3 audit fixes — Shielded Containers

Applied the M3 audit fixes on branch `1.21.1`:

- Drop lifecycle moved to `ShieldedContainerBlock.getDrops`: survival break drops exactly one
  container item with `Items` + `Radioactivity`, creative break drops none, and explosions /
  non-player removal drop exactly one with contents (no `playerWillDestroy` drop, so future loot
  tables cannot double-drop).
- NR 1.0.18 parity: `ShieldedRadiation` mirrors `ContainerRadiationTicker` atom halving and
  `ContainerRadSource` xray + neutron attenuation (alpha/beta zero); `getRadioactivity`,
  `getRadiation`, block-item exact tooltips and an estimate fallback label reflect that baseline.
- Storage hardening: `setItem` now enforces radioactive-only one-item slots, `loadAdditional`
  sanitizes malformed `Items` NBT, and capability `InvWrapper` paths are covered.
- Right-click GameTest uses a real `ServerPlayer` mock and asserts `ShieldedContainerMenu` opens.
- PIG emission uses legacy per-stack formula then stack count, rejects non-finite radioactivity,
  and is documented as tooltip-only / not registered with NR. Block-item tags guard NaN/Infinity.
- `quickMoveStack` now calls `onTake` with standard move/count handling.
- `gradle.properties` sets `nuclear_radiation_min=1.0.18`.
- `.gitignore` adds `__pycache__/`, `*.pyc`, `node_modules/`, `.env*`.
- GameTests expanded from 3 to 9 and use a deterministic `nr:cf_252` `RadiationComponent` fixture.

| Command | Result |
|---|---|
| `./gradlew compileJava` | **BUILD SUCCESSFUL in 509ms** (exit 0) |
| `./gradlew runData` | **BUILD SUCCESSFUL in 8s**; 1 file written, `en_us.json` gained `tooltip.trinity.shielded.radiation_estimate` |
| `./gradlew runGameTestServer` (initial audit run) | Failed 3 of 9 tests due to test setup: `malformednbtsanitization` (save tag not assigned), `radiationparitywithscannedcontainerradsource` (fixture activity below `world_source_min_bq`), `rightclickopensmenuforserverplayer` (mock player login fired NR datapack sync payload without negotiated channel); fixed tests/fixture/mock connection |
| `./gradlew runGameTestServer` (final) | **BUILD SUCCESSFUL in 13s**; `9 GAME TESTS COMPLETE`, `All 9 required tests passed :)` |
| `./gradlew build` | **BUILD SUCCESSFUL in 563ms**; `build/libs/trinity-1.21.1-1.5.g.jar` assembled |

Note: one GameTest logs `Tried to load invalid item: 'Unknown registry key ... minecraft:not_an_item'`
because the malformed-NBT test intentionally includes an invalid item id. The test still passes.
The non-fatal Neoteric recipe warning for `mekanism:pellet_polonium` remains. Client rendering
(screen, block/item models, GUI texture) is **unverified** until observed in a running client.

### M4 material/radiation slice

Ported 6 blocks (`trinitite`, `solid_trinitite`, `radioactive_earth`, `radioactive_earth2`,
`salted_sand`, `salted_sand2`) and 20 items (`trinitite_shard`, `gem_witherite`,
`gem_dust_witherite`, `barium`, `compound_barium_nitrate`, `compound_barium_oxide`,
`compound_lithium_deuteride`, `dust_au_198`, `ingot_au_198`, `source_au_198`, 9 pits,
`neutron_initiator`) on branch `1.21.1`. Added generated loot tables (trinitite drops 1 sand +
1 shard; other blocks drop self), datapack-only NR radiation bindings (23 JSON files under
`data/trinity/nuclear_radiation/bindings/`), chunk soil Cs-137 pulse on random tick, 1/5 decay
chains, falling salted sand, creative tab entries (including legacy-omitted `salted_sand2`),
models/textures/lang, and 7 GameTests. See `docs/MATERIAL_MIGRATION.md` for mapping convention,
parity, gaps and verification details.

| Command | Result |
|---|---|
| `./gradlew compileJava` | **BUILD SUCCESSFUL in 644ms** (exit 0) |
| `./gradlew runData` | **BUILD SUCCESSFUL in 7s** (exit 0); all providers finished; 0 files rewritten (initial run wrote 68 files) |
| `./gradlew runGameTestServer` | **BUILD SUCCESSFUL in 11s** (exit 0); `16 GAME TESTS COMPLETE`, `All 16 required tests passed :)` (7 `trinity.materials` tests + 9 `trinity.shielded_container` tests) |
| `./gradlew build` | **BUILD SUCCESSFUL in 365ms** (exit 0); `build/libs/trinity-1.21.1-1.5.g.jar` assembled |
| `timeout 90 ./gradlew runServer` | Exit 124 (expected) after `Trinity loaded for Minecraft 1.21.1 / NeoForge` and `Done (1.953s)!`; only the non-fatal Neoteric `mekanism:pellet_polonium` recipe warning appears |

Gaps: Gold-198 (`dust_au_198`, `ingot_au_198`, `source_au_198`) has no NR isotope in 1.0.18, so
it is plain stack-64 items with no binding/tooltip (legacy `GOLD_198 = 135.428` rad/t blocked).
Recipes, ore dictionary/tags, detonator, baratol, cores, bombs, explosive charges and fluids are
deferred. Client rendering is **unverified** until observed in a running client.
