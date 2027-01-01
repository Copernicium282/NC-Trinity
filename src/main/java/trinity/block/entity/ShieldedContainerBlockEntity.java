package trinity.block.entity;

import igentuman.nr.api.RadiationProfile;
import igentuman.nr.radiation.simulation.containers.ContainerRadiationTicker;
import igentuman.nr.api.shielding.ShieldingTier;
import java.util.Collections;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import trinity.block.ShieldedContainerBlock;
import trinity.menu.ShieldedContainerMenu;
import trinity.radiation.ShieldedRadiation;
import trinity.registry.TrinityBlockEntities;

/** Nine-slot shielded container with radioactive-only slots and NR container attenuation. */
public final class ShieldedContainerBlockEntity extends BlockEntity
        implements Container, MenuProvider, RadiationProfile.IRadiatingContainer {
    public static final int SLOT_COUNT = 9;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

    public ShieldedContainerBlockEntity(BlockPos pos, BlockState state) {
        super(TrinityBlockEntities.SHIELDED_CONTAINER.get(), pos, state);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= items.size()) {
            return;
        }
        if (stack == null || stack.isEmpty() || !canPlaceItem(slot, stack)) {
            items.set(slot, ItemStack.EMPTY);
        } else if (stack.getCount() > getMaxStackSize()) {
            items.set(slot, stack.copyWithCount(getMaxStackSize()));
        } else {
            items.set(slot, stack);
        }
        setChanged();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return ShieldedRadiation.isRadioactive(stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.canInteractWithBlock(worldPosition, 8.0);
    }

    @Override
    public void clearContent() {
        Collections.fill(items, ItemStack.EMPTY);
        setChanged();
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (level instanceof ServerLevel serverLevel) {
            ContainerRadiationTicker.track(serverLevel, worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel serverLevel) {
            ContainerRadiationTicker.untrack(serverLevel, worldPosition);
        }
        super.setRemoved();
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level instanceof ServerLevel serverLevel) {
            ContainerRadiationTicker.markDirty(serverLevel, worldPosition);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        Collections.fill(items, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack stack = items.get(slot);
            if (stack.isEmpty() || !canPlaceItem(slot, stack)) {
                items.set(slot, ItemStack.EMPTY);
            } else if (stack.getCount() > getMaxStackSize()) {
                items.set(slot, stack.copyWithCount(getMaxStackSize()));
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.nuclear_pig.name");
    }

    @Override
    public ShieldedContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ShieldedContainerMenu(containerId, playerInventory, this);
    }

    public ShieldingTier getShieldingTier() {
        return getBlockState().getBlock() instanceof ShieldedContainerBlock block
                ? block.getShieldingTier() : ShieldingTier.LIGHT;
    }

    /** Mapped shielding/attenuation value (0..1) from the NR tier. */
    public double getShielding() {
        return ShieldedRadiation.attenuation(getShieldingTier());
    }

    /** Stored radioactivity in Bq, matching NR's halved container profile aggregation. */
    public double getRadioactivity() {
        return ShieldedRadiation.storedRadioactivityBq(ShieldedRadiation.aggregateProfile(items));
    }

    /** Emitted radioactivity in Bq, matching NR ContainerRadSource xray + neutron output. */
    public double getRadiation() {
        return ShieldedRadiation.shieldedEmissionBq(ShieldedRadiation.aggregateProfile(items),
                containerAttenuation());
    }

    public double getXrayRadiation() {
        RadiationProfile profile = ShieldedRadiation.aggregateProfile(items);
        return ShieldedRadiation.attenuatedActivityBq(profile.xRayActivityBq(), containerAttenuation());
    }

    public double getNeutronRadiation() {
        RadiationProfile profile = ShieldedRadiation.aggregateProfile(items);
        return ShieldedRadiation.attenuatedActivityBq(profile.neutronActivityBq(), containerAttenuation());
    }

    @Override
    public BlockEntity blockEntity() {
        return this;
    }

    @Override
    public Container container() {
        return this;
    }

    @Override
    public double containerAttenuation() {
        return getShielding();
    }
}
