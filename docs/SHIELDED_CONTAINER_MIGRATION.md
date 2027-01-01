# Shielded Container Migration (M3 first slice)

Target: Minecraft 1.21.1 / NeoForge 21.1.268 with NuclearCraft-Neoteric 1.3.18 and
Nuclear Radiation (NR) 1.0.18 (`nuclear_radiation_min=1.0.18`).

## Ported content

| Legacy | 1.21.1 |
|---|---|
| `trinity:light_container` block + item | `ShieldedContainerBlock` / `ShieldedContainerBlockItem`, NR `ShieldingTier.LIGHT` |
| `trinity:medium_container` block + item | same classes, NR `ShieldingTier.MID` |
| `trinity:heavy_container` block + item | same classes, NR `ShieldingTier.HEAVY` |
| `trinity:light_shielded_pig` item | `ShieldedPigItem` with resistance `0.1` |
| `trinity:medium_shielded_pig` item | `ShieldedPigItem` with resistance `1.0` |
| `trinity:heavy_shielded_pig` item | `ShieldedPigItem` with resistance `10.0` |

All six entries are in the `trinity` creative tab. Blocks, items, block entity, menu,
data component, models and `en_us.json` keys are registered/generated, not placeholders.

## Behavior parity

- **Block entity inventory**: 9 slots stored in `Items` NBT through
  `ContainerHelper.saveAllItems/loadAllItems`, matching the legacy `TileEntityShieldedContainer`.
- **Slot rules**: `SlotShielded`, `ShieldedContainerBlockEntity.canPlaceItem` and
  `ShieldedContainerBlockEntity.setItem` all accept only radioactive item stacks
  (`RadiationBindings.isRadioactive`) and clamp each slot to one item. `setItem` clears
  non-radioactive stacks instead of storing them, so the capability `InvWrapper` also rejects
  invalid inserts and `setStackInSlot` cannot bypass the rules. `loadAdditional` sanitizes
  malformed NBT (clamps counts to 1 and drops non-radioactive or invalid entries).
- **Menu/screen**: `ShieldedContainerMenu` keeps the legacy `ContainerBasic` slot order and
  coordinates (hotbar at y=145, player inventory at y=87, 3x3 container slots at x=62,
  y=20/38/56). `quickMoveStack` follows the standard move/`onTake` handling and non-radioactive
  items cannot be shift-clicked in. `ShieldedContainerScreen` draws the legacy
  `textures/gui/nuclear_pig.png` and title key `container.nuclear_pig.name`.
- **Open**: right-clicking the block calls `ServerPlayer.openMenu(container, pos)`; the client
  menu resolves the block entity from the synced `BlockPos`. GameTests use a real `ServerPlayer`
  mock and assert `player.containerMenu` is a `ShieldedContainerMenu` that references the clicked
  block entity.
- **Drop/place**: drops are created only through `ShieldedContainerBlock.getDrops`, which every
  vanilla removal path reaches with the block entity in the loot context:
  - survival player break (`playerDestroy`/`dropResources`) drops exactly one container item
    carrying the stored `Items` plus the `Radioactivity` tag;
  - creative break never calls `playerDestroy`/`getDrops` and drops nothing;
  - explosions (`onExplosionHit`) and non-player removal (`Level.destroyBlock`) drop exactly one
    container item with contents.
  This removes the previous `playerWillDestroy` drop, so adding loot tables later cannot cause a
  double drop. Placing the item goes through vanilla `BlockItem.updateCustomBlockEntityTag`,
  restoring the stored `Items` into the new block entity.
- **Creative tab / models / lang**: `TrinityCreativeTabs` displays the three blocks and three PIG
  items; `TrinityBlockStateProvider` generates `cube_column` block models from copied legacy
  side/top textures plus block item models; `TrinityItemModelProvider` generates PIG item models;
  `TrinityLangProvider` generates block, item, container-title and tooltip translations.

## Radiation parity (NR 1.0.18)

`trinity.radiation.ShieldedRadiation` mirrors NR's `ContainerRadiationTicker.scan` and
`ContainerRadSource` aggregation:

- Each stored stack contributes `isotope atoms * stack count / 2` atoms (NR halves item isotope
  atoms), merged by isotope id.
- Stored radioactivity is the aggregated profile's `totalActivityBq()`.
- Emitted radiation is `xRayActivityBq * (1 - containerAttenuation) +
  neutronActivityBq * (1 - containerAttenuation)`; NR's `ContainerRadSource` returns zero for
  alpha and beta. `containerAttenuation` is `max(tier.defaultXray, tier.defaultNeutron)`
  (0.3 / 0.3 / 0.6 for LIGHT / MID / HEAVY).
- Block tooltips rebuild the same sanitized `Items` profile from `BLOCK_ENTITY_DATA` and show the
  exact emission. If registry access is unavailable they fall back to the `Radioactivity` tag
  and use the `tooltip.trinity.shielded.radiation_estimate` ("Estimated shielded emission: %s")
  label.
- Non-finite (`NaN`/`Infinity`) values are rejected before storing PIG radioactivity and are
  ignored when reading block-item tags and calculating emissions.
- A GameTest scans a placed container with `ContainerRadiationTicker.scan` and compares
  `xRayBq`, `neutronBq` and their sum against the Trinity methods.

Legacy Trinity targeted 1.12 NuclearCraft APIs that do not exist in Neoteric/NR 1.21.1. The
following gaps were mapped to the closest verifiable NR API and are recorded as blockers:

1. **Legacy `NCConfig.radiation_shielding_level` / exponential rads formula**
   - Legacy `ShieldedContainer` computed `shield = config * 8` and emitted
     `rads^2 / (rads + exp(shielding) - 1)` in 1.12 rads.
   - NR 1.21.1 has no `nc.capability.radiation.*`, `RadiationHelper`, `IRadiationSource`,
     `RadSource`, or `NCConfig.radiation_shielding_level` equivalent. The legacy 1.12 saving
     config values are not present in this repository, so exact numeric parity is impossible.
   - Implemented closest verifiable mapping: blocks implement `IShieldingBlock` with
     `ShieldingTier.LIGHT/MID/HEAVY` default xray/neutron coefficients; the block entity implements
     `RadiationProfile.IRadiatingContainer` and reports the tier container attenuation above.
     NR's own `ContainerRadiationTicker` recognizes and tracks the block entity; `setChanged()`
     marks the tracked container dirty.
   - Legacy TE `onLoad()` set an infinite radiation resistance capability; NR 1.21.1 has no
     equivalent resistance capability. The block shielding plus container attenuation above is the
     implemented replacement.
   - No new config key was invented for the missing legacy NC values.

2. **Legacy `RadioactiveSource2` / `RadiationHelper` slot check**
   - `RadioactiveSource2` is a legacy Trinity/QMD compatibility class not part of this 1.21.1
     dependency set. Slot input uses `RadiationBindings.isRadioactive(stack)` instead; legacy
     source items that are not NR-radioactive are rejected.

3. **PIG item bugs and missing legacy radioactivity**
   - Legacy `ModItems` registered the heavy PIG item into the `medium_shielded_pig` variable and
     left `heavy_shielded_pig` null; this port registers all three, with `heavy_shielded_pig`
     using resistance `10`.
   - Legacy `ShieldedContainer` PIG items had an unused `resistance` field and a static `rads`
     field that was never assigned, and no lang entries/models/textures. This port stores item
     radioactivity in the registered `trinity:radioactivity` data component (default `0`) and uses
     `resistance` as the shielding value in the legacy formula
     `rads^2 / (rads + exp(resistance) - 1)`. The formula is applied per stack and then multiplied
     by the stack count, matching legacy tooltip semantics. Tooltips show the shielded emission
     when stored radioactivity is greater than zero.
   - **PIG items are tooltip-only**: they are not registered as NR `RadiationBinding`s, so they do
     not emit world radiation. Registering them with NR is deferred until their intended world
     behavior is defined.
   - New PIG item textures were generated because legacy had no PIG item textures.

4. **Legacy recipes**
   - Legacy shaped recipes (3x3 `rad_shielding` ring around a chest) belong to M5 recipe work and
     are not ported in this first slice. No recipe datagen was added here.

## Verification

Audit-fix verification (2027-01-01, commands run in `NC-Trinity` on branch `1.21.1`):

- `./gradlew compileJava` -> **BUILD SUCCESSFUL in 509ms** (exit 0).
- `./gradlew runData` -> **BUILD SUCCESSFUL in 8s**; 1 file written, updating `en_us.json` with
  `tooltip.trinity.shielded.radiation_estimate`.
- `./gradlew runGameTestServer` -> **BUILD SUCCESSFUL in 13s**; `9 GAME TESTS COMPLETE` and
  `All 9 required tests passed :)`:
  - slot restriction, direct `setItem`, capability `InvWrapper` insert/setStackInSlot, shift-click
    count/onTake behavior;
  - malformed NBT sanitization (non-radioactive dropped, count clamped, invalid id dropped,
    non-finite Radioactivity ignored);
  - survival break drops exactly one item with contents and placement restores them;
  - creative break drops nothing;
  - non-player removal drops exactly one item with contents;
  - explosion drops exactly one item with contents;
  - NR parity against a scanned `ContainerRadSource`, shielding coefficients, ticking track;
  - PIG component/formula/stack-count/tooltip and NaN/Infinity guards for PIG and block items;
  - right-click opens `ShieldedContainerMenu` on a mock `ServerPlayer`.
- `./gradlew build` -> **BUILD SUCCESSFUL in 563ms**; `build/libs/trinity-1.21.1-1.5.g.jar`
  assembled.

The first GameTest run after the audit edits failed 3 of 9 tests due to test setup (saved item tags
were not assigned from `ItemStack.save`, the deterministic fixture activity was below NR's
`world_source_min_bq`, and the mock server player triggered NR datapack sync without a negotiated
client). The tests were fixed; the final run above passed all 9. The non-fatal Neoteric recipe
warning (`nuclearcraft:crystallizer/polonium` references `mekanism:pellet_polonium`) is unchanged
from M1/M2.

**Client rendering is unverified**: the screen, block models, item models and GUI texture have not
been observed in a running Minecraft client. They need a manual client check.
