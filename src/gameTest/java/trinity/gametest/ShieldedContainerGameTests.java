package trinity.gametest;

import igentuman.nr.api.RadiationProfile;
import igentuman.nr.api.binding.RadiationBindings;
import igentuman.nr.api.binding.RadiationComponent;
import igentuman.nr.api.shielding.ShieldingTier;
import igentuman.nr.radiation.shielding.world.ShieldingRegistry;
import igentuman.nr.radiation.simulation.containers.ContainerRadiationTicker;
import igentuman.nr.radiation.source.ContainerRadSource;
import igentuman.nr.radiation.source.WorldSourceRegistry;
import igentuman.nr.registry.Isotopes;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.payload.AdvancedOpenScreenPayload;
import net.neoforged.neoforge.network.registration.ChannelAttributes;
import trinity.block.ShieldedContainerBlock;
import trinity.block.entity.ShieldedContainerBlockEntity;
import trinity.item.ShieldedContainerBlockItem;
import trinity.item.ShieldedPigItem;
import trinity.menu.ShieldedContainerMenu;
import trinity.menu.SlotShielded;
import trinity.radiation.ShieldedRadiation;
import trinity.registry.TrinityBlockEntities;
import trinity.registry.TrinityBlocks;
import trinity.registry.TrinityItems;
import trinity.registry.TrinityMenus;

@GameTestHolder("trinity")
@PrefixGameTestTemplate(false)
public final class ShieldedContainerGameTests {
    private static final BlockPos LOCAL_POS = new BlockPos(2, 2, 2);
    private static final String TEST_ISOTOPE = "nr:cf_252";
    private static final double TEST_ATOMS = 1.0E20;

    private ShieldedContainerGameTests() {
    }

    /** Deterministic radioactive fixture: vanilla item carrying an NR RadiationComponent. */
    private static ItemStack radioactive() {
        Isotopes.bootstrap();
        ItemStack stack = new ItemStack(Items.IRON_INGOT);
        stack.set(RadiationComponent.TYPE.get(),
                new RadiationComponent(Map.of(TEST_ISOTOPE, TEST_ATOMS), 0L));
        if (!RadiationBindings.isRadioactive(stack)) {
            throw new IllegalStateException("Deterministic fixture is not radioactive");
        }
        return stack;
    }

    private static double expectedStoredActivity(ItemStack stack) {
        return ShieldedRadiation.storedRadioactivityBq(
                ShieldedRadiation.aggregateProfile(List.of(stack)));
    }

    private static Player nearbyPlayer(GameTestHelper helper, BlockPos pos, GameType gameType) {
        Player player = helper.makeMockPlayer(gameType);
        player.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        return player;
    }

    private static ShieldedContainerBlockEntity placeContainer(GameTestHelper helper, BlockPos pos,
                                                               ShieldedContainerBlock block) {
        helper.getLevel().setBlock(pos, block.defaultBlockState(), 3);
        return (ShieldedContainerBlockEntity) helper.getLevel().getBlockEntity(pos);
    }

    /**
     * Builds a real ServerPlayer with an embedded packet connection. This avoids
     * PlayerList#placeNewPlayer, whose datapack sync payloads cannot be sent without a client.
     */
    private static ServerPlayer mockServerPlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "test-mock-server-player");
        ServerPlayer player = new ServerPlayer(level.getServer(), level, profile,
                ClientInformation.createDefault()) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return false;
            }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        ChannelAttributes.setConnectionType(connection, ConnectionType.NEOFORGE);
        ChannelAttributes.getOrCreateAdHocChannels(connection).add(AdvancedOpenScreenPayload.TYPE.id());
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        new ServerGamePacketListenerImpl(level.getServer(), connection, player, cookie);
        player.setServerLevel(level);
        return player;
    }

    private static List<ItemEntity> itemDrops(GameTestHelper helper, BlockPos pos) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4.0));
    }

    private static void assertClose(GameTestHelper helper, double expected, double actual,
                                    String message) {
        double tolerance = Math.max(1e-6, Math.abs(expected) * 1e-9);
        helper.assertTrue(Math.abs(expected - actual) <= tolerance,
                message + " (expected=" + expected + ", actual=" + actual + ")");
    }

    private static void assertTooltipContains(GameTestHelper helper, ItemStack stack,
                                              GameTestHelper contextHelper, String expectedKey,
                                              double expectedValue, String message) {
        List<Component> tooltip = stack.getTooltipLines(Item.TooltipContext.of(contextHelper.getLevel()),
                null, TooltipFlag.NORMAL);
        String expectedLine = Component.translatable(expectedKey,
                ShieldedRadiation.formatActivity(expectedValue)).getString();
        helper.assertTrue(tooltip.stream().anyMatch(line -> line.getString().equals(expectedLine)),
                message + " (wanted line: " + expectedLine + ", got: " + tooltip + ")");
    }

    private static void assertDropHasContents(GameTestHelper helper, ItemStack drop,
                                              ItemStack stored, ShieldedContainerBlock block) {
        helper.assertTrue(drop.getItem() instanceof ShieldedContainerBlockItem,
                "Drop must be a shielded container block item");
        ShieldedContainerBlockItem blockItem = (ShieldedContainerBlockItem) drop.getItem();
        double storedActivity = expectedStoredActivity(stored);
        assertClose(helper, storedActivity, blockItem.getRadioactivity(drop),
                "Dropped item Radioactivity tag must match stored NR activity");
        RadiationProfile profile = blockItem.getStoredProfile(drop, helper.getLevel().registryAccess());
        helper.assertTrue(profile != null, "Dropped item must carry an Items list");
        double expectedEmission = ShieldedRadiation.shieldedEmissionBq(profile, block.getShielding());
        assertClose(helper, expectedEmission, blockItem.getRadiation(drop,
                helper.getLevel().registryAccess()), "Dropped item emission must match NR parity");
    }

    @GameTest(template = "empty", batch = "trinity.shielded_container")
    public static void slotStorageRulesShiftClickAndCapability(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(LOCAL_POS);
        ShieldedContainerBlockEntity be = placeContainer(helper, pos, TrinityBlocks.LIGHT_CONTAINER.get());
        helper.assertTrue(be != null, "Container block entity must exist");
        helper.assertTrue(be.getContainerSize() == 9, "Container must have 9 slots");

        ItemStack fixture = radioactive();

        // Direct setItem enforcement.
        be.setItem(0, new ItemStack(Items.STONE));
        helper.assertTrue(be.getItem(0).isEmpty(), "setItem must reject non-radioactive items");
        be.setItem(0, fixture.copyWithCount(5));
        helper.assertTrue(be.getItem(0).is(fixture.getItem()) && be.getItem(0).getCount() == 1,
                "setItem must clamp stacks to one item per slot");
        be.clearContent();

        // Capability InvWrapper behavior (same wrapper registered in Trinity).
        IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, pos,
                (Direction) null);
        helper.assertTrue(handler != null, "Item handler capability must exist");
        ItemStack rejected = handler.insertItem(0, new ItemStack(Items.STONE), false);
        helper.assertTrue(rejected.is(Items.STONE) && be.getItem(0).isEmpty(),
                "Hopper insert must reject non-radioactive items");
        ItemStack remainder = handler.insertItem(0, fixture.copyWithCount(3), false);
        helper.assertTrue(be.getItem(0).is(fixture.getItem()) && be.getItem(0).getCount() == 1,
                "Hopper insert must clamp to one item per slot");
        helper.assertTrue(remainder.is(fixture.getItem()) && remainder.getCount() == 2,
                "Hopper insert must return the uninserted remainder");
        helper.assertTrue(handler instanceof IItemHandlerModifiable,
                "InvWrapper capability must be modifiable");
        IItemHandlerModifiable modifiable = (IItemHandlerModifiable) handler;
        modifiable.setStackInSlot(1, new ItemStack(Items.STONE));
        helper.assertTrue(be.getItem(1).isEmpty(),
                "InvWrapper.setStackInSlot must reject non-radioactive items");
        modifiable.setStackInSlot(1, fixture.copyWithCount(4));
        helper.assertTrue(be.getItem(1).is(fixture.getItem()) && be.getItem(1).getCount() == 1,
                "InvWrapper.setStackInSlot must clamp to one item per slot");
        be.clearContent();

        Player player = nearbyPlayer(helper, pos, GameType.SURVIVAL);
        ShieldedContainerMenu menu = be.createMenu(1, player.getInventory(), player);
        SlotShielded slot = (SlotShielded) menu.slots.get(36);
        helper.assertTrue(!slot.mayPlace(new ItemStack(Items.STONE)),
                "Non-radioactive items must be rejected by the slot");
        helper.assertTrue(slot.mayPlace(fixture),
                "Radioactive items must be accepted by the slot");
        helper.assertTrue(slot.getMaxStackSize() == 1, "Shielded slot stack limit must be 1");

        // Shift-click a stack of 2: moves 1 into the container and leaves 1 in the player slot.
        player.getInventory().setItem(0, fixture.copyWithCount(2));
        menu.quickMoveStack(player, 0);
        helper.assertTrue(be.getItem(0).is(fixture.getItem()) && be.getItem(0).getCount() == 1,
                "Shift-click must move one radioactive item into the container");
        helper.assertTrue(player.getInventory().getItem(0).is(fixture.getItem())
                        && player.getInventory().getItem(0).getCount() == 1,
                "Shift-click must leave the uninserted count in the player slot");

        // Shift-click non-radioactive item must not enter the container.
        player.getInventory().setItem(1, new ItemStack(Items.STONE, 1));
        menu.quickMoveStack(player, 1);
        helper.assertTrue(player.getInventory().getItem(1).is(Items.STONE),
                "Shift-click must not move non-radioactive item into container");

        // Shift-click from container back to player.
        player.getInventory().setItem(0, ItemStack.EMPTY);
        menu.quickMoveStack(player, 36);
        helper.assertTrue(be.getItem(0).isEmpty(),
                "Shift-click out of container must empty the slot");
        helper.assertTrue(player.getInventory().getItem(0).is(fixture.getItem())
                        && player.getInventory().getItem(0).getCount() == 1,
                "Shift-click out of container must move item to player inventory");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.shielded_container")
    public static void malformedNbtSanitization(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(LOCAL_POS);
        ShieldedContainerBlockEntity be = placeContainer(helper, pos, TrinityBlocks.LIGHT_CONTAINER.get());
        ServerLevel level = helper.getLevel();
        HolderLookup.Provider registries = level.registryAccess();
        ItemStack fixture = radioactive();

        CompoundTag malformed = new CompoundTag();
        ListTag items = new ListTag();
        CompoundTag stone = (CompoundTag) new ItemStack(Items.STONE).save(registries);
        stone.putByte("Slot", (byte) 0);
        items.add(stone);
        CompoundTag overfilled = (CompoundTag) fixture.copyWithCount(5).save(registries);
        overfilled.putByte("Slot", (byte) 1);
        items.add(overfilled);
        CompoundTag invalid = new CompoundTag();
        invalid.putByte("Slot", (byte) 2);
        invalid.putString("id", "minecraft:not_an_item");
        invalid.putInt("count", 1);
        items.add(invalid);
        malformed.put("Items", items);
        malformed.putDouble("Radioactivity", Double.NaN);

        be.loadWithComponents(malformed, registries);
        helper.assertTrue(be.getItem(0).isEmpty(), "Malformed load must drop non-radioactive entries");
        helper.assertTrue(be.getItem(1).is(fixture.getItem()) && be.getItem(1).getCount() == 1,
                "Malformed load must clamp radioactive counts to 1");
        helper.assertTrue(be.getItem(2).isEmpty(), "Malformed load must drop invalid item entries");
        double stored = be.getRadioactivity();
        helper.assertTrue(Double.isFinite(stored) && stored > 0.0,
                "Loaded container radioactivity must stay finite and positive");
        assertClose(helper, expectedStoredActivity(fixture), stored,
                "Sanitized load must expose finite NR-aggregated radioactivity");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.shielded_container")
    public static void survivalBreakDropsExactlyOneAndPlacementRestores(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(LOCAL_POS);
        ShieldedContainerBlock block = TrinityBlocks.HEAVY_CONTAINER.get();
        ShieldedContainerBlockEntity be = placeContainer(helper, pos, block);
        Player player = nearbyPlayer(helper, pos, GameType.SURVIVAL);
        ItemStack fixture = radioactive();
        be.setItem(3, fixture.copy());

        BlockState state = helper.getLevel().getBlockState(pos);
        BlockEntity captured = be;
        // Match ServerPlayerGameMode order: block entity removed before playerDestroy is called.
        helper.getLevel().removeBlock(pos, false);
        block.playerDestroy(helper.getLevel(), player, pos, state, captured, ItemStack.EMPTY);

        List<ItemEntity> drops = itemDrops(helper, pos);
        helper.assertTrue(drops.size() == 1,
                "Survival break must drop exactly one container item, got " + drops.size());
        ItemStack dropStack = drops.get(0).getItem();
        assertDropHasContents(helper, dropStack, fixture, block);
        ShieldedContainerBlockItem blockItem = (ShieldedContainerBlockItem) dropStack.getItem();

        // Tooltip must use the exact NR-parity emission from the saved Items list.
        RadiationProfile dropProfile = blockItem.getStoredProfile(dropStack,
                helper.getLevel().registryAccess());
        double expectedEmission = ShieldedRadiation.shieldedEmissionBq(dropProfile, block.getShielding());
        assertTooltipContains(helper, dropStack, helper, "tooltip.trinity.shielded.radiation",
                expectedEmission, "Dropped container tooltip must show exact shielded emission");

        // Place the stored item back through the normal BlockItem placement path.
        BlockPos target = helper.absolutePos(new BlockPos(3, 2, 2));
        ItemStack toPlace = dropStack.copyWithCount(1);
        player.setItemInHand(InteractionHand.MAIN_HAND, toPlace);
        BlockPlaceContext context = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, toPlace,
                new BlockHitResult(Vec3.atCenterOf(target), Direction.UP, target, false));
        InteractionResult result = blockItem.place(context);
        helper.assertTrue(result.consumesAction(), "Stored container item must place");
        ShieldedContainerBlockEntity placed = (ShieldedContainerBlockEntity)
                helper.getLevel().getBlockEntity(target);
        helper.assertTrue(placed != null, "Placed container must have block entity");
        helper.assertTrue(placed.getItem(3).is(fixture.getItem()) && placed.getItem(3).getCount() == 1,
                "Placement must restore stored contents");
        assertClose(helper, expectedStoredActivity(fixture), placed.getRadioactivity(),
                "Placed container must recalculate stored radioactivity");
        assertClose(helper, expectedEmission, placed.getRadiation(),
                "Placed container must recalculate shielded emission");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.shielded_container")
    public static void creativeBreakDropsNothing(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(LOCAL_POS);
        ShieldedContainerBlock block = TrinityBlocks.LIGHT_CONTAINER.get();
        ShieldedContainerBlockEntity be = placeContainer(helper, pos, block);
        be.setItem(0, radioactive().copy());
        Player creative = nearbyPlayer(helper, pos, GameType.CREATIVE);
        BlockState state = helper.getLevel().getBlockState(pos);

        // Creative destroy path: playerWillDestroy and removeBlock, never playerDestroy/getDrops.
        block.playerWillDestroy(helper.getLevel(), pos, state, creative);
        helper.getLevel().removeBlock(pos, false);

        helper.assertTrue(helper.getLevel().getBlockState(pos).isAir(),
                "Creative break must remove the block");
        helper.assertTrue(itemDrops(helper, pos).isEmpty(),
                "Creative break must not drop a container item");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.shielded_container")
    public static void nonPlayerRemovalDropsExactlyOneWithContents(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(LOCAL_POS);
        ShieldedContainerBlock block = TrinityBlocks.MEDIUM_CONTAINER.get();
        ShieldedContainerBlockEntity be = placeContainer(helper, pos, block);
        ItemStack fixture = radioactive();
        be.setItem(4, fixture.copy());

        boolean removed = helper.getLevel().destroyBlock(pos, true, null);
        helper.assertTrue(removed, "Non-player destroyBlock must remove the container");
        List<ItemEntity> drops = itemDrops(helper, pos);
        helper.assertTrue(drops.size() == 1,
                "Non-player removal must drop exactly one container item, got " + drops.size());
        assertDropHasContents(helper, drops.get(0).getItem(), fixture, block);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.shielded_container")
    public static void explosionDropsExactlyOneWithContents(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(LOCAL_POS);
        ShieldedContainerBlock block = TrinityBlocks.HEAVY_CONTAINER.get();
        ShieldedContainerBlockEntity be = placeContainer(helper, pos, block);
        ItemStack fixture = radioactive();
        be.setItem(5, fixture.copy());

        Explosion explosion = new Explosion(helper.getLevel(), null,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                1.0F, false, Explosion.BlockInteraction.DESTROY, List.of(pos));
        explosion.finalizeExplosion(false);

        helper.assertTrue(helper.getLevel().getBlockState(pos).isAir(),
                "Explosion must remove the container");
        List<ItemEntity> drops = itemDrops(helper, pos);
        helper.assertTrue(drops.size() == 1,
                "Explosion must drop exactly one container item, got " + drops.size());
        assertDropHasContents(helper, drops.get(0).getItem(), fixture, block);
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.shielded_container")
    public static void radiationParityWithScannedContainerRadSource(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(LOCAL_POS);
        ServerLevel level = helper.getLevel();
        ShieldedContainerBlock heavy = TrinityBlocks.HEAVY_CONTAINER.get();
        ShieldedContainerBlockEntity be = placeContainer(helper, pos, heavy);
        ItemStack fixture = radioactive();
        be.setItem(0, fixture.copy());

        double expectedStored = expectedStoredActivity(fixture);
        double attenuation = ShieldedRadiation.attenuation(ShieldingTier.HEAVY);
        assertClose(helper, expectedStored, be.getRadioactivity(),
                "Container radioactivity must use NR halved-atom aggregation");
        assertClose(helper, attenuation, be.containerAttenuation(),
                "Heavy container attenuation must match NR HEAVY tier");
        helper.assertTrue(be.getXrayRadiation() > 0.0, "Fixture must emit xray activity");
        helper.assertTrue(be.getNeutronRadiation() > 0.0, "Fixture must emit neutron activity");

        ContainerRadiationTicker.scan(level, be, level.getGameTime(), 0.0D);
        var source = WorldSourceRegistry.get(level).atBlock(pos);
        helper.assertTrue(source instanceof ContainerRadSource,
                "NR scan must register a ContainerRadSource for the container");
        ContainerRadSource containerSource = (ContainerRadSource) source;
        assertClose(helper, containerSource.xRayBq(), be.getXrayRadiation(),
                "Trinity xray emission must match scanned NR ContainerRadSource");
        assertClose(helper, containerSource.neutronBq(), be.getNeutronRadiation(),
                "Trinity neutron emission must match scanned NR ContainerRadSource");
        assertClose(helper, containerSource.xRayBq() + containerSource.neutronBq(),
                be.getRadiation(), "Trinity emission must match scanned ContainerRadSource total");

        BlockState state = level.getBlockState(pos);
        helper.assertTrue(ShieldingRegistry.shields(state), "Shielded container must be an NR shielding block");
        ShieldingRegistry.Coeffs coeffs = ShieldingRegistry.get(state);
        helper.assertTrue(coeffs != null && Math.abs(coeffs.xray() - ShieldingTier.HEAVY.defaultXray) < 1e-9
                        && Math.abs(coeffs.neutron() - ShieldingTier.HEAVY.defaultNeutron) < 1e-9,
                "Block shielding coefficients must match NR HEAVY tier");
        helper.assertTrue(be instanceof RadiationProfile.IRadiatingContainer,
                "Container block entity must expose NR IRadiatingContainer");
        helper.assertTrue(ContainerRadiationTicker.tracked().getOrDefault(level, Set.of()).contains(pos),
                "Container block entity must be tracked by NR container ticker");
        helper.assertTrue(TrinityBlocks.MEDIUM_CONTAINER.get().getShieldingTier() == ShieldingTier.MID,
                "Medium container must map to NR MID tier");
        helper.assertTrue(TrinityMenus.SHIELDED_CONTAINER.get() != null,
                "Shielded container menu type must be registered");
        helper.assertTrue(TrinityBlockEntities.SHIELDED_CONTAINER.get() != null,
                "Shielded container block entity type must be registered");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.shielded_container")
    public static void pigItemSemanticsTooltipAndGuards(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ShieldedPigItem pig = TrinityItems.LIGHT_SHIELDED_PIG.get();
        ItemStack pigStack = new ItemStack(pig);
        helper.assertTrue(!RadiationBindings.isRadioactive(pigStack),
                "PIG items are tooltip-only and not registered with NR");
        pig.setRadioactivity(pigStack, 1000.0);
        assertClose(helper, 1000.0, pig.getRadioactivity(pigStack),
                "PIG item must store radioactivity in its data component");
        double perStack = ShieldedPigItem.shieldedRadiation(1000.0, pig.getShielding());
        assertClose(helper, perStack, pig.getRadiation(pigStack),
                "PIG item must apply the formula per stack");
        assertTooltipContains(helper, pigStack, helper, "tooltip.trinity.shielded.radiation",
                perStack, "PIG tooltip must show the shielded emission");

        pigStack.setCount(2);
        assertClose(helper, perStack * 2.0, pig.getRadiation(pigStack),
                "PIG emission must multiply the per-stack value by stack count");

        pig.setRadioactivity(pigStack, Double.NaN);
        helper.assertTrue(pig.getRadioactivity(pigStack) == 0.0 && pig.getRadiation(pigStack) == 0.0,
                "PIG item must reject NaN radioactivity");
        pig.setRadioactivity(pigStack, Double.POSITIVE_INFINITY);
        helper.assertTrue(pig.getRadioactivity(pigStack) == 0.0 && pig.getRadiation(pigStack) == 0.0,
                "PIG item must reject infinite radioactivity");

        // Block item guard: malformed non-finite Radioactivity tag must not emit or throw.
        ItemStack badBlock = new ItemStack(TrinityItems.HEAVY_CONTAINER.get());
        CompoundTag badTag = new CompoundTag();
        badTag.putDouble(ShieldedRadiation.RADIOACTIVITY_TAG, Double.NaN);
        badBlock.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(badTag));
        ShieldedContainerBlockItem blockItem = (ShieldedContainerBlockItem) badBlock.getItem();
        helper.assertTrue(blockItem.getRadioactivity(badBlock) == 0.0
                        && blockItem.getRadiation(badBlock) == 0.0,
                "Block item must guard NaN Radioactivity");
        badTag.putDouble(ShieldedRadiation.RADIOACTIVITY_TAG, Double.POSITIVE_INFINITY);
        badBlock.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(badTag));
        helper.assertTrue(blockItem.getRadioactivity(badBlock) == 0.0
                        && blockItem.getRadiation(badBlock) == 0.0,
                "Block item must guard infinite Radioactivity");
        List<Component> badTooltip = badBlock.getTooltipLines(Item.TooltipContext.of(level), null,
                TooltipFlag.NORMAL);
        helper.assertTrue(badTooltip.stream().noneMatch(line -> line.getString().contains("emission")),
                "Malformed radioactivity must not add an emission tooltip line");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "trinity.shielded_container")
    public static void rightClickOpensMenuForServerPlayer(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(LOCAL_POS);
        ServerLevel level = helper.getLevel();
        ShieldedContainerBlockEntity be = placeContainer(helper, pos,
                TrinityBlocks.LIGHT_CONTAINER.get());
        ServerPlayer player = mockServerPlayer(helper);
        player.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        BlockState state = level.getBlockState(pos);

        InteractionResult use = state.useWithoutItem(level, player,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        helper.assertTrue(use.consumesAction(), "Right-click must open/consume the container interaction");
        helper.assertTrue(player.containerMenu instanceof ShieldedContainerMenu,
                "Right-click must open the ShieldedContainerMenu on the server player");
        ShieldedContainerMenu menu = (ShieldedContainerMenu) player.containerMenu;
        helper.assertTrue(menu.blockEntity() == be,
                "Opened menu must reference the clicked block entity");
        helper.assertTrue(player.hasContainerOpen(), "Server player must report an open container");
        player.closeContainer();
        helper.succeed();
    }
}
