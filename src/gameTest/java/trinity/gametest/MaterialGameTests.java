package trinity.gametest;

import igentuman.nr.api.RadiationProfile;
import igentuman.nr.api.RadiationProfileBuilder;
import igentuman.nr.api.binding.RadiationBindings;
import igentuman.nr.api.isotope.IsotopeStack;
import igentuman.nr.radiation.storage.ChunkRadiationData;
import igentuman.nr.radiation.storage.NRAttachments;
import igentuman.nr.registry.Isotopes;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import trinity.radiation.ChunkRadiationPulse;
import trinity.registry.TrinityBlocks;
import trinity.registry.TrinityCreativeTabs;
import trinity.registry.TrinityItems;

@GameTestHolder("trinity")
@PrefixGameTestTemplate(false)
public final class MaterialGameTests {
    private static final double EPS_REL = 1.0E-6D;
    private static final String CS137 = "nr:cs_137";
    private static final double CS137_R1E4 = 7.554400249842969E18D;
    private static final double CS137_R9E4 = 6.798960224858672E19D;
    private static final double CS137_R1 = 7.554400249842969E22D;
    private static final double CS137_R5 = 3.777200124921484E23D;
    private static final double PO210_INITIATOR = 3.8649213834150715E15D;
    private static final double PO210_PIT = 4.771507880759348E11D;

    private MaterialGameTests() {
    }

    private static List<Block> materialBlocks() {
        return List.of(
                TrinityBlocks.TRINITITE.get(),
                TrinityBlocks.SOLID_TRINITITE.get(),
                TrinityBlocks.RADIOACTIVE_EARTH.get(),
                TrinityBlocks.RADIOACTIVE_EARTH2.get(),
                TrinityBlocks.SALTED_SAND.get(),
                TrinityBlocks.SALTED_SAND2.get());
    }

    private static List<Item> materialItems() {
        return List.of(
                TrinityItems.TRINITITE_SHARD.get(),
                TrinityItems.GEM_WITHERITE.get(),
                TrinityItems.GEM_DUST_WITHERITE.get(),
                TrinityItems.BARIUM.get(),
                TrinityItems.COMPOUND_BARIUM_NITRATE.get(),
                TrinityItems.COMPOUND_BARIUM_OXIDE.get(),
                TrinityItems.COMPOUND_LITHIUM_DEUTERIDE.get(),
                TrinityItems.DUST_AU_198.get(),
                TrinityItems.INGOT_AU_198.get(),
                TrinityItems.SOURCE_AU_198.get(),
                TrinityItems.U233_PIT.get(),
                TrinityItems.U235_PIT.get(),
                TrinityItems.NP237_PIT.get(),
                TrinityItems.PU239_PIT.get(),
                TrinityItems.AM242_PIT.get(),
                TrinityItems.CM247_PIT.get(),
                TrinityItems.BK248_PIT.get(),
                TrinityItems.CF249_PIT.get(),
                TrinityItems.CF251_PIT.get(),
                TrinityItems.NEUTRON_INITIATOR.get());
    }

    private static Map<String, Double> expectedBlockBindings(Block block) {
        if (block == TrinityBlocks.TRINITITE.get()) {
            return Map.of(CS137, CS137_R1E4);
        }
        if (block == TrinityBlocks.SOLID_TRINITITE.get()) {
            return Map.of(CS137, CS137_R9E4);
        }
        if (block == TrinityBlocks.RADIOACTIVE_EARTH.get() || block == TrinityBlocks.SALTED_SAND.get()) {
            return Map.of(CS137, CS137_R1);
        }
        if (block == TrinityBlocks.RADIOACTIVE_EARTH2.get() || block == TrinityBlocks.SALTED_SAND2.get()) {
            return Map.of(CS137, CS137_R5);
        }
        throw new IllegalArgumentException("Unknown block " + block);
    }

    private static Map<String, Double> expectedItemBinding(Item item) {
        if (item == TrinityItems.TRINITITE_SHARD.get()) {
            return Map.of(CS137, CS137_R1E4);
        }
        if (item == TrinityItems.NEUTRON_INITIATOR.get()) {
            return Map.of("nr:po_210", PO210_INITIATOR);
        }
        Map<String, Double> pit = new LinkedHashMap<>();
        if (item == TrinityItems.U233_PIT.get()) {
            pit.put("nr:u_233", 2.232316510023203E21D);
        } else if (item == TrinityItems.U235_PIT.get()) {
            pit.put("nr:u_235", 2.2720235038602594E21D);
        } else if (item == TrinityItems.NP237_PIT.get()) {
            pit.put("nr:np_237", 2.242821947854532E21D);
        } else if (item == TrinityItems.PU239_PIT.get()) {
            pit.put("nr:pu_239", 2.226985890615145E21D);
        } else if (item == TrinityItems.AM242_PIT.get()) {
            pit.put("nr:am_242", 4.011211583886038E14D);
        } else if (item == TrinityItems.CM247_PIT.get()) {
            pit.put("nr:cm_247", 2.2395278698904711E21D);
        } else if (item == TrinityItems.BK248_PIT.get()) {
            pit.put("nr:bk_248", 2.1700851452427045E21D);
        } else if (item == TrinityItems.CF249_PIT.get()) {
            pit.put("nr:cf_249", 2.226507359019015E21D);
        } else if (item == TrinityItems.CF251_PIT.get()) {
            pit.put("nr:cf_251", 2.2985096712739905E21D);
        }
        if (!pit.isEmpty()) {
            pit.put("nr:po_210", PO210_PIT);
            return pit;
        }
        return Map.of();
    }

    private static void assertProfile(GameTestHelper helper, RadiationProfile profile,
                                      Map<String, Double> expected, String label) {
        helper.assertTrue(profile != null, label + ": profile must not be null");
        Set<String> actualKeys = profile.isotopes().keySet();
        helper.assertTrue(actualKeys.equals(expected.keySet()),
                label + ": expected isotopes " + expected.keySet() + " but got " + actualKeys);
        for (Map.Entry<String, Double> entry : expected.entrySet()) {
            IsotopeStack stack = profile.get(entry.getKey());
            helper.assertTrue(stack != null, label + ": missing isotope " + entry.getKey());
            double actual = stack.atoms();
            double tolerance = Math.abs(entry.getValue()) * EPS_REL;
            helper.assertTrue(Math.abs(actual - entry.getValue()) <= tolerance,
                    label + ": isotope " + entry.getKey() + " expected " + entry.getValue()
                            + " but got " + actual);
        }
    }

    private static void assertRel(GameTestHelper helper, double expected, double actual, String message) {
        double tolerance = Math.abs(expected) * EPS_REL;
        helper.assertTrue(Math.abs(expected - actual) <= tolerance,
                message + " (expected=" + expected + ", actual=" + actual + ")");
    }

    private static long seedWithRoll(boolean decay) {
        for (long seed = 0L; seed < 10000L; seed++) {
            int roll = RandomSource.create(seed).nextInt(5);
            if ((roll == 0) == decay) {
                return seed;
            }
        }
        throw new IllegalStateException("No seed found for decay=" + decay);
    }

    private static ChunkRadiationData chunkData(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) {
            throw new IllegalStateException("Chunk not loaded at " + pos);
        }
        return chunk.getData(NRAttachments.CHUNK_RADIATION.get());
    }

    @GameTest(template = "empty", batch = "trinity.materials")
    public static void registrationStackSizesAndCreativeTab(GameTestHelper helper) {
        List<String> blockIds = List.of("trinitite", "solid_trinitite", "radioactive_earth",
                "radioactive_earth2", "salted_sand", "salted_sand2");
        for (String id : blockIds) {
            ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("trinity", id);
            helper.assertTrue(BuiltInRegistries.BLOCK.getOptional(rl).isPresent(), "Missing block " + rl);
            helper.assertTrue(BuiltInRegistries.ITEM.getOptional(rl).isPresent(), "Missing block item " + rl);
        }
        List<String> itemIds = List.of("trinitite_shard", "gem_witherite", "gem_dust_witherite", "barium",
                "compound_barium_nitrate", "compound_barium_oxide", "compound_lithium_deuteride",
                "dust_au_198", "ingot_au_198", "source_au_198", "u233_pit", "u235_pit", "np237_pit",
                "pu239_pit", "am242_pit", "cm247_pit", "bk248_pit", "cf249_pit", "cf251_pit",
                "neutron_initiator");
        for (String id : itemIds) {
            ResourceLocation rl = ResourceLocation.fromNamespaceAndPath("trinity", id);
            helper.assertTrue(BuiltInRegistries.ITEM.getOptional(rl).isPresent(), "Missing item " + rl);
        }

        Set<Item> singleStack = Set.of(
                TrinityItems.U233_PIT.get(), TrinityItems.U235_PIT.get(), TrinityItems.NP237_PIT.get(),
                TrinityItems.PU239_PIT.get(), TrinityItems.AM242_PIT.get(), TrinityItems.CM247_PIT.get(),
                TrinityItems.BK248_PIT.get(), TrinityItems.CF249_PIT.get(), TrinityItems.CF251_PIT.get(),
                TrinityItems.NEUTRON_INITIATOR.get());
        for (Block block : materialBlocks()) {
            Item item = block.asItem();
            helper.assertTrue(item.getDefaultMaxStackSize() == 64,
                    "Block item " + item + " must stack to 64");
        }
        for (Item item : materialItems()) {
            int expected = singleStack.contains(item) ? 1 : 64;
            helper.assertTrue(item.getDefaultMaxStackSize() == expected,
                    "Item " + item + " expected max stack " + expected + " but got "
                            + item.getDefaultMaxStackSize());
            helper.assertTrue(new ItemStack(item).getMaxStackSize() == expected,
                    "ItemStack " + item + " expected max stack " + expected);
        }

        CreativeModeTab tab = TrinityCreativeTabs.TRINITY.get();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(FeatureFlags.REGISTRY.allFlags(),
                false, helper.getLevel().registryAccess()));
        List<Item> displayed = new ArrayList<>();
        for (ItemStack stack : tab.getDisplayItems()) {
            displayed.add(stack.getItem());
        }
        List<Item> required = new ArrayList<>();
        for (Block block : materialBlocks()) {
            required.add(block.asItem());
        }
        required.addAll(materialItems());
        helper.assertTrue(required.size() == 26, "Expected 26 material creative tab entries");
        for (Item item : required) {
            helper.assertTrue(displayed.contains(item),
                    "Creative tab must contain " + BuiltInRegistries.ITEM.getKey(item));
        }
        helper.assertTrue(displayed.contains(TrinityBlocks.SALTED_SAND2.get().asItem()),
                "Creative tab must contain salted_sand2 (deliberate legacy bug fix)");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.materials")
    public static void datapackBindingsResolve(GameTestHelper helper) {
        Isotopes.bootstrap();
        for (Block block : materialBlocks()) {
            assertProfile(helper, RadiationBindings.of(block.defaultBlockState()),
                    expectedBlockBindings(block), "block " + BuiltInRegistries.BLOCK.getKey(block));
            assertProfile(helper, RadiationBindings.of(new ItemStack(block.asItem())),
                    expectedBlockBindings(block), "block item " + BuiltInRegistries.ITEM.getKey(block.asItem()));
        }
        for (Item item : materialItems()) {
            Map<String, Double> expected = expectedItemBinding(item);
            RadiationProfile profile = RadiationBindings.of(new ItemStack(item));
            assertProfile(helper, profile, expected, "item " + BuiltInRegistries.ITEM.getKey(item));
            helper.assertTrue(profile.isEmpty() == expected.isEmpty(),
                    "Binding emptiness mismatch for " + item);
            if (expected.isEmpty()) {
                helper.assertTrue(!RadiationBindings.isRadioactive(new ItemStack(item)),
                        "Unbound item must not be radioactive: " + item);
            } else {
                helper.assertTrue(RadiationBindings.isRadioactive(new ItemStack(item)),
                        "Bound item must be radioactive: " + item);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.materials")
    public static void blockDropsMatchLegacy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int offset = 0;
        for (Block block : materialBlocks()) {
            BlockPos pos = helper.absolutePos(new BlockPos(1 + offset, 2, 2));
            offset++;
            level.setBlock(pos, block.defaultBlockState(), 3);
            BlockState state = level.getBlockState(pos);
            List<ItemStack> drops = Block.getDrops(state, level, pos, null);
            if (block == TrinityBlocks.TRINITITE.get()) {
                helper.assertTrue(drops.size() == 2, "Trinitite must drop 2 stacks, got " + drops);
                int sand = 0;
                int shard = 0;
                for (ItemStack drop : drops) {
                    if (drop.is(Items.SAND) && drop.getCount() == 1) {
                        sand++;
                    }
                    if (drop.is(TrinityItems.TRINITITE_SHARD.get()) && drop.getCount() == 1) {
                        shard++;
                    }
                    helper.assertTrue(!drop.is(block.asItem()), "Trinitite must not drop itself");
                }
                helper.assertTrue(sand == 1 && shard == 1,
                        "Trinitite must drop exactly 1 sand + 1 trinitite_shard, got " + drops);
            } else {
                helper.assertTrue(drops.size() == 1,
                        block + " must drop exactly 1 stack, got " + drops);
                helper.assertTrue(drops.get(0).is(block.asItem()) && drops.get(0).getCount() == 1,
                        block + " must drop itself once, got " + drops.get(0));
            }
            level.removeBlock(pos, false);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.materials")
    public static void randomTickAddsChunkPulseAndPreservesProfiles(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Isotopes.bootstrap();
        long noDecaySeed = seedWithRoll(false);
        List<Block> blocks = List.of(TrinityBlocks.RADIOACTIVE_EARTH.get(),
                TrinityBlocks.RADIOACTIVE_EARTH2.get(), TrinityBlocks.SALTED_SAND.get(),
                TrinityBlocks.SALTED_SAND2.get());
        List<Double> expectedTiers = List.of(CS137_R1, CS137_R5, CS137_R1, CS137_R5);
        int offset = 0;
        for (int i = 0; i < blocks.size(); i++) {
            Block block = blocks.get(i);
            BlockPos pos = helper.absolutePos(new BlockPos(1 + offset, 2, 2));
            offset++;
            level.setBlock(pos, block.defaultBlockState(), 3);
            ChunkRadiationData data = chunkData(level, pos);
            long now = level.getGameTime();
            RadiationProfile air = RadiationProfileBuilder.create().timestamp(now)
                    .isotope("nr:u_238", 1.0E20D).build();
            RadiationProfile water = RadiationProfileBuilder.create().timestamp(now)
                    .isotope("nr:h_3", 2.0E20D).build();
            RadiationProfile soil = RadiationProfileBuilder.create().timestamp(now)
                    .isotope("nr:i_131", 3.0E20D).build();
            data.setAir(air);
            data.setWater(water);
            data.setSoil(soil);

            double expectedPulse = expectedTiers.get(i);
            BlockState state = level.getBlockState(pos);
            state.randomTick(level, pos, RandomSource.create(noDecaySeed));

            helper.assertTrue(level.getBlockState(pos).is(block),
                    block + " must stay unchanged on a non-decay roll");
            ChunkRadiationData after = chunkData(level, pos);
            assertProfile(helper, after.air(), Map.of("nr:u_238", 1.0E20D), block + " air preserved");
            assertProfile(helper, after.water(), Map.of("nr:h_3", 2.0E20D), block + " water preserved");
            helper.assertTrue(after.soil().get("nr:i_131") != null,
                    block + " soil must preserve pre-existing isotope nr:i_131");
            assertRel(helper, 3.0E20D, after.soil().get("nr:i_131").atoms(),
                    block + " soil pre-existing atoms preserved");
            IsotopeStack cs137 = after.soil().get(CS137);
            helper.assertTrue(cs137 != null, block + " soil must gain Cs-137");
            assertRel(helper, expectedPulse, cs137.atoms(), block + " Cs-137 pulse atoms");
            helper.assertTrue(after.soil().totalActivityBq() > 0.0D,
                    block + " soil activity must increase above zero");
            data.setAir(RadiationProfile.empty());
            data.setWater(RadiationProfile.empty());
            data.setSoil(RadiationProfile.empty());
            level.removeBlock(pos, false);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.materials")
    public static void decayChainsAreDeterministic(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long decaySeed = seedWithRoll(true);
        long noDecaySeed = seedWithRoll(false);
        Block wastelandEarth = BuiltInRegistries.BLOCK.get(
                ResourceLocation.fromNamespaceAndPath("nuclearcraft", "wasteland_earth"));
        helper.assertTrue(wastelandEarth != null && wastelandEarth != Blocks.AIR,
                "nuclearcraft:wasteland_earth must resolve");

        checkDecay(helper, level, TrinityBlocks.RADIOACTIVE_EARTH.get(), Blocks.AIR,
                wastelandEarth, new BlockPos(1, 2, 2), decaySeed, noDecaySeed);
        checkDecay(helper, level, TrinityBlocks.RADIOACTIVE_EARTH2.get(), Blocks.AIR,
                TrinityBlocks.RADIOACTIVE_EARTH.get(), new BlockPos(2, 2, 2), decaySeed, noDecaySeed);
        checkDecay(helper, level, TrinityBlocks.SALTED_SAND.get(), Blocks.STONE,
                Blocks.SAND, new BlockPos(3, 2, 2), decaySeed, noDecaySeed);
        checkDecay(helper, level, TrinityBlocks.SALTED_SAND2.get(), Blocks.STONE,
                TrinityBlocks.SALTED_SAND.get(), new BlockPos(4, 2, 2), decaySeed, noDecaySeed);
        helper.succeed();
    }

    private static void checkDecay(GameTestHelper helper, ServerLevel level, Block block,
                                   Block supportBelow, Block expectedTarget, BlockPos localPos,
                                   long decaySeed, long noDecaySeed) {
        BlockPos pos = helper.absolutePos(localPos);
        if (supportBelow != Blocks.AIR) {
            level.setBlock(pos.below(), supportBelow.defaultBlockState(), 3);
        }
        level.setBlock(pos, block.defaultBlockState(), 3);
        BlockState state = level.getBlockState(pos);
        state.randomTick(level, pos, RandomSource.create(noDecaySeed));
        helper.assertTrue(level.getBlockState(pos).is(block),
                block + " must stay on non-decay roll");
        state.randomTick(level, pos, RandomSource.create(decaySeed));
        helper.assertTrue(level.getBlockState(pos).is(expectedTarget),
                block + " must decay to " + BuiltInRegistries.BLOCK.getKey(expectedTarget)
                        + " but got " + BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()));
        if (expectedTarget == wastelandEarth(helper)) {
            helper.assertTrue(level.getBlockState(pos).getBlock() == wastelandEarth(helper),
                    "radioactive_earth must decay to nuclearcraft:wasteland_earth");
        }
    }

    private static Block wastelandEarth(GameTestHelper helper) {
        Block block = BuiltInRegistries.BLOCK.get(
                ResourceLocation.fromNamespaceAndPath("nuclearcraft", "wasteland_earth"));
        helper.assertTrue(block != null, "nuclearcraft:wasteland_earth must resolve");
        return block;
    }

    @GameTest(template = "empty", batch = "trinity.materials")
    public static void saltedSandFallsInGame(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos first = helper.absolutePos(new BlockPos(2, 3, 2));
        BlockPos second = helper.absolutePos(new BlockPos(4, 3, 2));
        level.setBlock(first.below(2), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(second.below(2), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(first, TrinityBlocks.SALTED_SAND.get().defaultBlockState(), 3);
        level.setBlock(second, TrinityBlocks.SALTED_SAND2.get().defaultBlockState(), 3);

        helper.runAfterDelay(20, () -> {
            helper.assertTrue(level.getBlockState(first).isAir(),
                    "salted_sand must fall away from its original position");
            helper.assertTrue(level.getBlockState(first.below()).is(TrinityBlocks.SALTED_SAND.get()),
                    "salted_sand must land one block below");
            helper.assertTrue(level.getBlockState(second).isAir(),
                    "salted_sand2 must fall away from its original position");
            helper.assertTrue(level.getBlockState(second.below()).is(TrinityBlocks.SALTED_SAND2.get()),
                    "salted_sand2 must land one block below");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "trinity.materials")
    public static void gold198ItemsStackAndStayUnbound(GameTestHelper helper) {
        List<Item> goldItems = List.of(TrinityItems.DUST_AU_198.get(),
                TrinityItems.INGOT_AU_198.get(), TrinityItems.SOURCE_AU_198.get());
        for (Item item : goldItems) {
            ItemStack stack = new ItemStack(item);
            helper.assertTrue(stack.getMaxStackSize() == 64, item + " must stack to 64");
            stack.setCount(64);
            helper.assertTrue(stack.getCount() == 64, item + " must allow count 64");
            RadiationProfile profile = RadiationBindings.of(stack);
            helper.assertTrue(profile.isEmpty(),
                    item + " must have an empty NR binding (documented Gold-198 gap)");
            helper.assertTrue(!RadiationBindings.isRadioactive(stack),
                    item + " must not be NR-radioactive");
        }
        helper.succeed();
    }
}
