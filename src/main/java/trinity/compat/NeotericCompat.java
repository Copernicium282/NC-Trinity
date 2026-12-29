package trinity.compat;

import igentuman.nc.api.ILongEnergyStorage;

/**
 * Compile-time and runtime link to NuclearCraft-Neoteric's long-valued energy API.
 * Used by Trinity energy handlers in later port milestones.
 */
public final class NeotericCompat {
    private NeotericCompat() {
    }

    public static long storedEnergy(ILongEnergyStorage storage) {
        return storage.getEnergyStoredL();
    }
}
