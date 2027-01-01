# Material / Radiation Migration (M4 first slice)

Target: Minecraft 1.21.1 / NeoForge 21.1.268 with NuclearCraft-Neoteric 1.3.18 and
Nuclear Radiation (NR) 1.0.18. Source: `legacy-src/` (Trinity 1.x for 1.12.2 / NC Overhauled).

## Ported content

| Legacy | 1.21.1 | Notes |
|---|---|---|
| `trinity:trinitite` block + item (`BasicBlock`) | plain `Block` / `BlockItem` + loot table | Drops exactly 1 `minecraft:sand` + 1 `trinity:trinitite_shard`, not itself |
| `trinity:solid_trinitite` block + item (`BasicBlock`) | plain `Block` / `BlockItem` + loot table | Drops itself |
| `trinity:radioactive_earth` block + item (`RadioactiveBlock`) | `RadioactiveEarthBlock`, `.randomTicks()` | Tier 1 chunk pulse; 1/5 decay to `nuclearcraft:wasteland_earth` |
| `trinity:radioactive_earth2` block + item (`RadioactiveBlock`) | `HeavyRadioactiveEarthBlock`, `.randomTicks()` | Tier 5 chunk pulse; 1/5 decay to `trinity:radioactive_earth` |
| `trinity:salted_sand` block + item (`FallingRadioactiveBlock`) | `SaltedSandBlock extends FallingBlock`, `.randomTicks()` | Falls like sand; tier 1 pulse; 1/5 decay to `minecraft:sand` |
| `trinity:salted_sand2` block + item (`FallingRadioactiveBlock`) | `HeavySaltedSandBlock extends FallingBlock`, `.randomTicks()` | Falls like sand; tier 5 pulse; 1/5 decay to `trinity:salted_sand` |
| `trinity:trinitite_shard` item (`ModItems.trinitite`, `BasicItem`) | plain item, stack 64 | NR Cs-137 binding |
| `trinity:gem_witherite`, `gem_dust_witherite`, `barium`, `compound_barium_nitrate`, `compound_barium_oxide`, `compound_lithium_deuteride` | plain items, stack 64 | Non-radioactive, no NR binding |
| `trinity:dust_au_198`, `ingot_au_198`, `source_au_198` | plain items, stack 64 | Gold-198 gap (see below); no NR binding |
| `trinity:u233_pit` .. `cf251_pit` (9 items) | plain items, stack 1 | Fuel isotope + Po-210 NR bindings |
| `trinity:neutron_initiator` (`RadioactiveSource2`) | plain item, stack 1 | Po-210 NR binding; tooltip comes from NR binding |

All 6 blocks and all 20 items are in the `trinity` creative tab. `salted_sand2` is included
even though legacy omitted it from the creative tab while registering it; this is a deliberate
accessibility bug fix.

Deferred to later slices (not registered, no placeholders): `detonator`, `solid_baratol`/baratol,
nuclear cores, bombs, explosive charges/compression charges, fluids, recipes and ore dictionary
tags.

## Behavior parity

- **Block properties**: trinitite/solid_trinitite strength 2.0F with `SoundType.SAND`;
  radioactive earth strength 2.0F with `SoundType.GRAVEL`; salted sand strength 0.5F with
  `SoundType.SAND` (legacy set no explicit hardness or sound for salted sand, so sand-like
  values were chosen). None use `requiresCorrectToolForDrops`, so all blocks drop by hand;
  legacy `setHarvestLevel("pickaxe", 0)` on trinitite/solid_trinitite is not required in this
  slice.
- **Drops**: encoded in generated loot tables (`TrinityBlockLoot`), not a `getDrops` override.
  Trinitite has two pools: 1 `minecraft:sand` and 1 `trinity:trinitite_shard`. The other five
  blocks use `dropSelf`.
- **Random tick**: each random tick adds a tier pulse to the chunk soil radiation profile
  (radioactive_earth/salted_sand = 1 rad/t, radioactive_earth2/salted_sand2 = 5 rad/t), then
  rolls `random.nextInt(5) == 0` (1/5) to decay to the next block in the chain.
  Legacy `chunk != null || chunk.hasCapability(...)` (wrong `||` condition: always true for a
  non-null chunk and an NPE for null) and the unbounded buffer math were replaced by an additive
  Cs-137 pulse merged into the live soil profile (NR's `mergeAtoms` advances existing stacks to
  the current tick before adding the pulse). If the chunk is not loaded, the pulse is skipped
  but the decay roll still runs.
- **Falling**: salted sand extends `FallingBlock` with per-behavior subclasses and
  `simpleCodec(Class::new)`; the falling behavior is scheduled by vanilla, independent of the
  random-tick radiation/decay logic.
- **Wasteland earth target**: resolved with
  `BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("nuclearcraft", "wasteland_earth"))`
  and skipped if absent (verified present in Neoteric 1.3.18; using `get` would return the
  defaulted AIR block because `BuiltInRegistries.BLOCK` is a defaulted registry).
- **Creative tab / lang / models / textures**: all 26 entries are in the creative tab.
  Legacy item textures were copied and renamed to the new item ids (pits use `<el>_<mass>_core`
  textures; `compound_lithium_deuteride` uses `lithium_6_deuteride`; gold-198 items use the
  `*_gold_198` textures). Trinitite block model uses bottom `minecraft:block/sand`, top
  `trinity:block/trinitite_top`, sides `trinity:block/trinitite_side`; solid_trinitite uses
  `trinity:block/trinitite_top` on all faces; earth blocks use
  `nuclearcraft:block/wasteland_earth`; salted sand blocks use `minecraft:block/sand`.
  Lang keys use the exact legacy display names (`block.trinity.*`, `item.trinity.*`).

## Radiation mapping convention

- `K = 5.5e13` Bq per legacy rad/t.
- For an isotope with NR JSON `half_life_ticks`:
  `atoms = R * K * (half_life_ticks / 20.0) / ln(2)`, where `R` is the legacy rad/t value.
  NR `Units.atomsToBq = atoms * ln(2) / (half_life_ticks * 0.05)`, so creation activity equals
  `R * K` Bq.
- Representative isotope for blocks and trinitite shard: `nr:cs_137`
  (`half_life_ticks = 19041131760`). Atoms per 1 legacy rad/t:
  `7.554400249842969e22`.
  - trinitite block+item, trinitite_shard: R = 1e-4 -> `7.554400249842969e18`
  - solid_trinitite block+item: R = 9e-4 -> `6.798960224858672e19`
  - radioactive_earth, salted_sand block+item: R = 1 -> `7.554400249842969e22`
  - radioactive_earth2, salted_sand2 block+item: R = 5 -> `3.777200124921484e23`
- Chunk random-tick pulse uses the same Cs-137 conversion for its tier:
  1 rad/t -> `7.554400249842969e22` atoms, 5 rad/t -> `3.777200124921484e23` atoms,
  merged into the chunk soil profile (air, water and existing soil isotopes preserved).
- Pits: each has the fuel isotope plus neutron initiator term `nr:po_210 =
  4.771507880759348e11` (legacy `(INITIATOR / 900) / 9`). Fuel atoms:
  - u233_pit `nr:u_233` `2.232316510023203e21`
  - u235_pit `nr:u_235` `2.2720235038602594e21`
  - np237_pit `nr:np_237` `2.242821947854532e21`
  - pu239_pit `nr:pu_239` `2.226985890615145e21`
  - am242_pit `nr:am_242` `4.011211583886038e14`
  - cm247_pit `nr:cm_247` `2.2395278698904711e21`
  - bk248_pit `nr:bk_248` `2.1700851452427045e21`
  - cf249_pit `nr:cf_249` `2.226507359019015e21`
  - cf251_pit `nr:cf_251` `2.2985096712739905e21`
- neutron_initiator: `nr:po_210 = 3.8649213834150715e15` (legacy R = 2.64 / 9 / 1000).
- **Bindings are datapack only** (not runtime-registered). `TrinityRadiationBindingProvider`
  writes `data/trinity/nuclear_radiation/bindings/<fileId>.json` with shape
  `{"type":"block"|"item","target":"trinity:<id>","isotopes":{"nr:<iso>":{"atoms":<double>}}}`.
  Block and item bindings are separate, so all 6 blocks have paired block + item bindings
  (23 files total: 12 block and item bindings for the 6 blocks, plus item bindings for
  trinitite_shard, neutron_initiator and the 9 pits). NR
  `RadiationBindings.of(BlockState)`/`of(ItemStack)` resolve them and NR renders its radiation
  tooltip automatically.

## Gaps and blockers

1. **Gold-198 isotope missing in NR 1.0.18.** NR has no `au_198`/`gold_198` isotope, so
   `dust_au_198`, `ingot_au_198` and `source_au_198` are plain stack-64 items with no NR
   binding and no custom tooltip. Legacy `RadiationHandler.GOLD_198 = 135.428` rad/t
   (`source_au_198` = `GOLD_198 / 2`) is blocked pending NR isotope support; this is why
   those items are not radioactive in this port. Their legacy `RadioactiveSource2` tooltip
   is not reproduced.
2. **Legacy ore dictionary tags deferred.** `Trinitite`/`Witherite`/`Barium`/`Gold198` ore
   dictionary entries (`OredictHandler`) are not ported; item/block tags belong to the M5
   recipe/tag slice.
3. **Recipes deferred** to M5.
4. **Detonator, solid_baratol, cores, bombs, explosive charges** deferred to later slices.
5. **Chunk pulse math**: legacy only set a maximum buffer (`if buffer < R then buffer = R`)
   and had a wrong additive branch; this port uses an additive Cs-137 soil pulse as instructed.
   The exact legacy chunk-buffer numeric parity is not preserved by design.
6. **Data generation texture validation**: `ExistingFileHelper` in the data run cannot see
   Neoteric asset packs, so `TrinityDataGen` wraps the helper passed to
   `TrinityBlockStateProvider` to allow the single `nuclearcraft:block/wasteland_earth`
   reference and delegates every other check to the real helper. All referenced Trinity
   textures were copied from legacy and still validate.

## Verification

Final verification (2027-01-01, commands run in `NC-Trinity` on branch `1.21.1`):

| Command | Result |
|---|---|
| `./gradlew compileJava` | **BUILD SUCCESSFUL in 644ms** (exit 0) |
| `./gradlew runData` | **BUILD SUCCESSFUL in 7s** (exit 0); all providers finished, 0 files rewritten (initial run wrote 68 files: 23 bindings, 6 loot tables, 6 blockstates, 6 block models, 26 item models, updated `en_us.json`) |
| `./gradlew runGameTestServer` | **BUILD SUCCESSFUL in 11s** (exit 0); `16 GAME TESTS COMPLETE`, `All 16 required tests passed :)` (7 `trinity.materials`, 9 `trinity.shielded_container`) |
| `./gradlew build` | **BUILD SUCCESSFUL in 365ms** (exit 0); `build/libs/trinity-1.21.1-1.5.g.jar` assembled (112895 bytes) |
| `timeout 90 ./gradlew runServer` | Exit 124 (timeout, expected); log shows `Trinity loaded for Minecraft 1.21.1 / NeoForge` and `Done (1.953s)!`; only the non-fatal Neoteric recipe warning for `mekanism:pellet_polonium` appears |

GameTests in `MaterialGameTests` (batch `trinity.materials`, 7 tests; 9 existing
`ShieldedContainerGameTests` still pass):

1. `registrationStackSizesAndCreativeTab`: all 6 blocks + 20 items registered by id; pits and
   neutron_initiator max stack 1, other items and block items stack 64; creative tab contains
   all 26 including `salted_sand2`.
2. `datapackBindingsResolve`: block and item bindings resolve via `RadiationBindings.of` with
   exact isotope keys and atoms within 1e-6 relative tolerance; each pit has fuel + `nr:po_210`;
   neutron_initiator has `nr:po_210`; gold-198 and non-radioactive materials have empty bindings.
3. `blockDropsMatchLegacy`: `Block.getDrops` for trinitite gives exactly 1 sand + 1
   trinitite_shard and no trinitite; other 5 blocks drop exactly 1 of themselves.
4. `randomTickAddsChunkPulseAndPreservesProfiles`: all 4 radioactive blocks add the correct
   tier Cs-137 atoms to chunk soil, preserve pre-existing air/water/soil isotopes, and keep the
   block on a non-decay roll.
5. `decayChainsAreDeterministic`: fixed-seed non-decay roll leaves each block unchanged;
   decay roll maps radioactive_earth2 -> radioactive_earth, radioactive_earth ->
   `nuclearcraft:wasteland_earth`, salted_sand2 -> salted_sand, salted_sand -> `minecraft:sand`.
6. `saltedSandFallsInGame`: `salted_sand` and `salted_sand2` fall one block and land after
   scheduled ticks.
7. `gold198ItemsStackAndStayUnbound`: gold-198 items stack to 64 and have empty NR bindings.

Not verified:
- Client rendering (block/item models, textures, creative tab visuals, NR tooltip rendering)
  has not been observed in a running client.
- Recipes, ore dictionary/tags, detonator, baratol, cores, bombs, explosive charges and fluids
  are not ported (deferred slices).
- Gold-198 radiation remains unbound/blocked until NR provides an Au-198 isotope.
