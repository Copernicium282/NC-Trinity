package trinity.registry;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;

/** Data components replacing legacy item NBT when items are ported. */
public final class TrinityDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(
            Registries.DATA_COMPONENT_TYPE, Trinity.MOD_ID);

    private TrinityDataComponents() {
    }
}
