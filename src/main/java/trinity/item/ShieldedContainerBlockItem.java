package trinity.item;

import igentuman.nr.api.RadiationProfile;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import trinity.block.ShieldedContainerBlock;
import trinity.block.entity.ShieldedContainerBlockEntity;
import trinity.radiation.ShieldedRadiation;

/** Block item that reports the shielded emission stored in its block-entity component. */
public final class ShieldedContainerBlockItem extends BlockItem {
    public ShieldedContainerBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        HolderLookup.Provider registries = context == null ? null : context.registries();
        RadiationProfile profile = getStoredProfile(stack, registries);
        if (profile != null) {
            double radiation = ShieldedRadiation.shieldedEmissionBq(profile, getShielding());
            if (radiation > 0.0) {
                tooltip.add(ShieldedRadiation.radiationTooltip(radiation));
            }
        } else {
            double radiation = getRadiation(stack);
            if (radiation > 0.0) {
                tooltip.add(ShieldedRadiation.radiationTooltipEstimate(radiation));
            }
        }
    }

    /**
     * Rebuilds the stored container profile from the saved block-entity Items using the same
     * sanitizing rules as the block entity. Returns null if no Items list or registries exist.
     */
    @Nullable
    public RadiationProfile getStoredProfile(ItemStack stack, @Nullable HolderLookup.Provider registries) {
        if (registries == null) {
            return null;
        }
        CustomData data = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        if (!tag.contains(ContainerHelper.TAG_ITEMS, Tag.TAG_LIST)) {
            return null;
        }
        NonNullList<ItemStack> items = NonNullList.withSize(
                ShieldedContainerBlockEntity.SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack stored = items.get(slot);
            if (stored.isEmpty() || !ShieldedRadiation.isRadioactive(stored)) {
                items.set(slot, ItemStack.EMPTY);
            } else if (stored.getCount() > 1) {
                items.set(slot, stored.copyWithCount(1));
            }
        }
        return ShieldedRadiation.aggregateProfile(items);
    }

    public double getRadioactivity(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        double value = tag.getDouble(ShieldedRadiation.RADIOACTIVITY_TAG);
        return Double.isFinite(value) && value > 0.0 ? value : 0.0;
    }

    public double getShielding() {
        if (getBlock() instanceof ShieldedContainerBlock container) {
            return container.getShielding();
        }
        return 0.0;
    }

    /** Fallback estimate from the Radioactivity tag when no registry access is available. */
    public double getRadiation(ItemStack stack) {
        double transmission = 1.0 - ShieldedRadiation.clampAttenuation(getShielding());
        double result = getRadioactivity(stack) * transmission;
        return Double.isFinite(result) && result > 0.0 ? result : 0.0;
    }

    /** Exact NR-parity emission from the saved Items, or the tagged estimate if unavailable. */
    public double getRadiation(ItemStack stack, @Nullable HolderLookup.Provider registries) {
        RadiationProfile profile = getStoredProfile(stack, registries);
        if (profile != null) {
            return ShieldedRadiation.shieldedEmissionBq(profile, getShielding());
        }
        return getRadiation(stack);
    }
}
