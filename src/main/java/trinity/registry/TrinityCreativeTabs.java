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
                    .build()
    );

    private TrinityCreativeTabs() {
    }
}
