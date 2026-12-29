package trinity.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import trinity.Trinity;

/** Fluid and fluid-type registries for the legacy Trinity fluids. */
public final class TrinityFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(
            NeoForgeRegistries.FLUID_TYPES, Trinity.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(
            Registries.FLUID, Trinity.MOD_ID);

    private TrinityFluids() {
    }
}
