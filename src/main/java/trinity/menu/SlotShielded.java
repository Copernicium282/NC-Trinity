package trinity.menu;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import trinity.radiation.ShieldedRadiation;

/** Container slot restricting input to radioactive items and one item per slot. */
public final class SlotShielded extends Slot {
    public SlotShielded(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return ShieldedRadiation.isRadioactive(stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
