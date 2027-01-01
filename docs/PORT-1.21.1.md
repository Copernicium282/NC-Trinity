# Port to Minecraft 1.21.1 / NeoForge

Source: Forge 1.12.2 (`master`). Target: 1.21.1, NeoForge 21.1.268, Java 21.
Branch: `1.21.1`. Dependency target: NuclearCraft-Neoteric (`nuclearcraft`).

## Status

| # | Milestone | Status | Verify by |
|---|---|---|---|
| M0 | NeoForge 1.21.1 skeleton (build, empty `@Mod`, legacy-src) | **done** (2026-12-29, `./gradlew build` passed) | `./gradlew build` |
| M1 | NC-Neoteric dependency + metadata | **done** (2026-12-29, `build` + `runServer` boot with all 3 mods) | `compileJava`, `runServer` |
| M2 | Registries, config, data components, creative tab, datagen | **done** (2026-12-29; `build` + `runData` passed) | `build`, `runData` |
| M3 | Machines + GUI one system at a time | **in progress** — Shielded Container first slice done (blocks, 9-slot BE, radioactive-only slots, menu/screen, opening/shift-click, drop/place persistence, NR shielding/emission/tooltip, creative tab, datagen, 9 GameTests; M3 audit fixes applied); see `docs/SHIELDED_CONTAINER_MIGRATION.md` | `build`, `runData`, `runGameTestServer`, `runServer` |
| M4 | Worldgen, entities, explosions, radiation | **in progress**: material/radiation slice done (6 blocks, 20 items, loot tables, 23 NR datapack bindings, chunk Cs-137 pulse, decay chains, falling salted sand, creative tab, datagen, 7 new GameTests -> 16 total; gold-198 binding blocked, client rendering unverified); see `docs/MATERIAL_MIGRATION.md` | `build`, `runData`, `runGameTestServer`, `runServer` |
| M5 | Recipes, KubeJS/JEI/EMI, Patchouli | pending | `runData`, GameTests |
| M6 | Verification hardening | pending | `build`, `runGameTestServer`, `runServer` |

## Compatibility direction

Legacy Trinity 1.x was built for NuclearCraft: Overhauled. The 1.21.1 target is
NuclearCraft-Neoteric, which is based on pre-overhaul NuclearCraft, so some Overhaul APIs and
surrounding compatibility layers are absent. Strategy: use the parts of the Neoteric and Nuclear
Radiation 1.21.1 APIs that apply, and implement a Trinity-side bridge for Overhaul-only behavior
where needed. Every bridge or missing API is recorded in the per-system migration docs and in
`docs/DEVELOPMENT_HANDOFF.md`.

## Legacy scope

- 88 Java files under `legacy-src/main/java/trinity/` (blocks, config, entities, explosion, fluid,
  gui, handler, init, items, proxy, radiation, render, tabs, tiles, util, world).
- Something to note from legacy metadata: credits HBM for the explosion algorithm and mushroom
  cloud rendering.

## Pinned runtime dependencies (M1)

| Artifact | Version | Source | Required by |
|---|---|---|---|
| `maven.modrinth:nuclearcraft-neoteric` | 1.3.18 | Modrinth Maven (`Qvd8pl5G`) | Trinity (`nuclearcraft`) |
| `maven.modrinth:nuclear-radiation` | 1.0.18 | Modrinth Maven (`mSYf8LRC`) | Neoteric (`nuclear_radiation`, `[1.0.2,)`) |

Declared in `neoforge.mods.toml` with `ordering="AFTER"`, `side="BOTH"`.
Compile link verified via `trinity.compat.NeotericCompat` importing
`igentuman.nc.api.ILongEnergyStorage` (from the NuclearCraft-Neoteric 1.3.18 source).

## Dependency map (blockers)

| Legacy dependency | 1.21.1 replacement | Status |
|---|---|---|
| CraftTweaker2 / GroovyScript | KubeJS (via Neoteric integration) | decide |
| CoFHCore / RedstoneFlux | NeoForge Energy / Neoteric energy | decide |
| OpenComputers | CC: Tweaked or drop | decide |
| Baubles | Curios or drop | decide |
| Tinkers' / Construct's Armory / Mantle | likely drop/rebuild | decide |
| IndustrialCraft 2 | drop | decide |
| BuildCraft API | drop | decide |
| Patchouli | Patchouli 1.21.1-93 | keep optional |
| Bookshelf / GameStages | drop | decide |
| MixinBooter | native NeoForge mixins | remove |
| ContentTweaker | datagen / KubeJS | replace |

## Steps

1. M0 skeleton: new build files, wrapper, `neoforge.mods.toml` template, main class, legacy-src move.
2. M1: add Neoteric + Nuclear Radiation dependency, declare in `neoforge.mods.toml`.
3. M2: foundation registries/config/data.
4. M3+: per-system slices with `<SYSTEM>_MIGRATION.md` docs and GameTests.

## Save compatibility notes

1.12.2 item/block metadata and NBT do not map automatically; legacy worlds will not migrate
without a data fixer. Document explicitly in the changelog.
