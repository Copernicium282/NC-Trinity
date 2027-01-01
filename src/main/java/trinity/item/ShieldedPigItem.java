package trinity.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import trinity.radiation.ShieldedRadiation;
import trinity.registry.TrinityDataComponents;

/**
 * Legacy ShieldedContainer PIG item. Uses the legacy resistance values as the shielding
 * value in the legacy radiation formula, fixing the legacy heavy-item registration bug.
 * This item is tooltip-only: it is not registered as an NR RadiationBinding and does not emit.
 */
public final class ShieldedPigItem extends Item {
    private final double resistance;

    public ShieldedPigItem(double resistance, Properties properties) {
        super(properties);
        this.resistance = resistance;
    }

    public double getShielding() {
        return resistance;
    }

    public double getRadioactivity(ItemStack stack) {
        double value = stack.getOrDefault(TrinityDataComponents.RADIOACTIVITY.get(), 0.0);
        return Double.isFinite(value) && value > 0.0 ? value : 0.0;
    }

    public void setRadioactivity(ItemStack stack, double radioactivity) {
        if (!Double.isFinite(radioactivity) || radioactivity <= 0.0) {
            stack.remove(TrinityDataComponents.RADIOACTIVITY.get());
        } else {
            stack.set(TrinityDataComponents.RADIOACTIVITY.get(), radioactivity);
        }
    }

    /** Legacy semantics: apply the formula per stack, then multiply by the stack count. */
    public double getRadiation(ItemStack stack) {
        double perStack = shieldedRadiation(getRadioactivity(stack), resistance);
        double result = perStack * stack.getCount();
        return Double.isFinite(result) && result > 0.0 ? result : 0.0;
    }

    public static double shieldedRadiation(double radioactivity, double shielding) {
        if (!Double.isFinite(radioactivity) || !Double.isFinite(shielding)
                || !(radioactivity > 0.0)) {
            return 0.0;
        }
        double denominator = radioactivity + Math.expm1(shielding);
        double result = denominator > 0.0
                ? radioactivity * radioactivity / denominator
                : radioactivity;
        return Double.isFinite(result) && result > 0.0 ? result : 0.0;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        double radiation = getRadiation(stack);
        if (Double.isFinite(radiation) && radiation > 0.0) {
            tooltip.add(ShieldedRadiation.radiationTooltip(radiation));
        }
    }
}
