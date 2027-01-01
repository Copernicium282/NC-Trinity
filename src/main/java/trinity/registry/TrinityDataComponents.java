package trinity.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;

/** Data components replacing legacy item NBT when items are ported. */
public final class TrinityDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(
            Registries.DATA_COMPONENT_TYPE, Trinity.MOD_ID);

    /** Legacy item "Radioactivity" value for PIG items. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> RADIOACTIVITY =
            COMPONENTS.registerComponentType("radioactivity", builder -> builder
                    .persistent(Codec.DOUBLE)
                    .networkSynchronized(ByteBufCodecs.DOUBLE));

    private TrinityDataComponents() {
    }
}
