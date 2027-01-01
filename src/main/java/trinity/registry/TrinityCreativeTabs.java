package trinity.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;

public final class TrinityCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(
            Registries.CREATIVE_MODE_TAB, Trinity.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TRINITY = CREATIVE_MODE_TABS.register(
            "trinity",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.trinity"))
                    .icon(() -> new ItemStack(Items.TNT))
                    .displayItems((parameters, output) -> {
                        output.accept(TrinityBlocks.LIGHT_CONTAINER.get());
                        output.accept(TrinityBlocks.MEDIUM_CONTAINER.get());
                        output.accept(TrinityBlocks.HEAVY_CONTAINER.get());
                        output.accept(TrinityItems.LIGHT_SHIELDED_PIG.get());
                        output.accept(TrinityItems.MEDIUM_SHIELDED_PIG.get());
                        output.accept(TrinityItems.HEAVY_SHIELDED_PIG.get());
                        output.accept(TrinityBlocks.TRINITITE.get());
                        output.accept(TrinityBlocks.SOLID_TRINITITE.get());
                        output.accept(TrinityBlocks.RADIOACTIVE_EARTH.get());
                        output.accept(TrinityBlocks.RADIOACTIVE_EARTH2.get());
                        output.accept(TrinityBlocks.SALTED_SAND.get());
                        output.accept(TrinityBlocks.SALTED_SAND2.get());
                        output.accept(TrinityItems.TRINITITE_SHARD.get());
                        output.accept(TrinityItems.GEM_WITHERITE.get());
                        output.accept(TrinityItems.GEM_DUST_WITHERITE.get());
                        output.accept(TrinityItems.BARIUM.get());
                        output.accept(TrinityItems.COMPOUND_BARIUM_NITRATE.get());
                        output.accept(TrinityItems.COMPOUND_BARIUM_OXIDE.get());
                        output.accept(TrinityItems.COMPOUND_LITHIUM_DEUTERIDE.get());
                        output.accept(TrinityItems.DUST_AU_198.get());
                        output.accept(TrinityItems.INGOT_AU_198.get());
                        output.accept(TrinityItems.SOURCE_AU_198.get());
                        output.accept(TrinityItems.U233_PIT.get());
                        output.accept(TrinityItems.U235_PIT.get());
                        output.accept(TrinityItems.NP237_PIT.get());
                        output.accept(TrinityItems.PU239_PIT.get());
                        output.accept(TrinityItems.AM242_PIT.get());
                        output.accept(TrinityItems.CM247_PIT.get());
                        output.accept(TrinityItems.BK248_PIT.get());
                        output.accept(TrinityItems.CF249_PIT.get());
                        output.accept(TrinityItems.CF251_PIT.get());
                        output.accept(TrinityItems.NEUTRON_INITIATOR.get());
                    })
                    .build()
    );

    private TrinityCreativeTabs() {
    }
}
