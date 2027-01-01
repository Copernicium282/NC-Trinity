package trinity.radiation;

import igentuman.nr.api.RadiationProfile;
import igentuman.nr.api.binding.RadiationBindings;
import igentuman.nr.api.isotope.IsotopeStack;
import igentuman.nr.api.shielding.ShieldingTier;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Shared Nuclear Radiation helpers for the shielded container slice. */
public final class ShieldedRadiation {
    public static final String RADIOACTIVITY_TAG = "Radioactivity";

    private ShieldedRadiation() {
    }

    public static boolean isRadioactive(ItemStack stack) {
        return stack != null && !stack.isEmpty() && RadiationBindings.isRadioactive(stack);
    }

    /** NR exposes one container attenuation coefficient; use the stronger xray/neutron tier value. */
    public static double attenuation(ShieldingTier tier) {
        if (tier == null) {
            return 0.0;
        }
        return clampAttenuation(Math.max(tier.defaultXray, tier.defaultNeutron));
    }

    /**
     * Mirrors NR's ContainerRadiationTicker scan: each item stack contributes
     * {@code isotope atoms * stack count / 2} atoms, merged by isotope id.
     */
    public static RadiationProfile aggregateProfile(Iterable<ItemStack> stacks) {
        RadiationProfile aggregated = new RadiationProfile();
        for (ItemStack stack : stacks) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            RadiationProfile profile = RadiationBindings.of(stack);
            if (profile.isEmpty()) {
                continue;
            }
            for (IsotopeStack isotopeStack : profile.stacks()) {
                double atoms = isotopeStack.atoms() * stack.getCount() / 2.0;
                if (!Double.isFinite(atoms) || atoms <= 0.0) {
                    continue;
                }
                IsotopeStack existing = aggregated.get(isotopeStack.isotope().id());
                if (existing == null) {
                    aggregated.put(new IsotopeStack(isotopeStack.isotope(), atoms, 0L));
                } else {
                    double combined = existing.atoms() + atoms;
                    if (Double.isFinite(combined)) {
                        existing.setAtoms(combined);
                    }
                }
            }
        }
        return aggregated;
    }

    /** Stored radioactivity after the NR atom halving, in Bq. */
    public static double storedRadioactivityBq(RadiationProfile profile) {
        if (profile == null || profile.isEmpty()) {
            return 0.0;
        }
        return finiteNonNegative(profile.totalActivityBq());
    }

    /** Mirrors NR ContainerRadSource: xray and neutron attenuated, alpha/beta are zero. */
    public static double shieldedEmissionBq(RadiationProfile profile, double attenuation) {
        if (profile == null || profile.isEmpty()) {
            return 0.0;
        }
        return finiteNonNegative(attenuatedActivityBq(profile.xRayActivityBq(), attenuation)
                + attenuatedActivityBq(profile.neutronActivityBq(), attenuation));
    }

    public static double attenuatedActivityBq(double activityBq, double attenuation) {
        double activity = finiteNonNegative(activityBq);
        double transmission = 1.0 - clampAttenuation(attenuation);
        return finiteNonNegative(activity * transmission);
    }

    public static double clampAttenuation(double attenuation) {
        if (!Double.isFinite(attenuation)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, attenuation));
    }

    public static double finiteNonNegative(double value) {
        return Double.isFinite(value) && value > 0.0 ? value : 0.0;
    }

    public static Component radiationTooltip(double activityBq) {
        return Component.translatable("tooltip.trinity.shielded.radiation", formatActivity(activityBq));
    }

    public static Component radiationTooltipEstimate(double activityBq) {
        return Component.translatable("tooltip.trinity.shielded.radiation_estimate",
                formatActivity(activityBq));
    }

    public static String formatActivity(double activityBq) {
        double value = finiteNonNegative(activityBq);
        if (value < 1_000.0) {
            return String.format(Locale.ROOT, "%.2f Bq", value);
        }
        String[] units = {"kBq", "MBq", "GBq", "TBq", "PBq"};
        int unit = 0;
        do {
            value /= 1_000.0;
            unit++;
        } while (value >= 1_000.0 && unit < units.length);
        return String.format(Locale.ROOT, "%.2f %s", value, units[unit - 1]);
    }
}
