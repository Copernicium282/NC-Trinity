package trinity;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.slf4j.Logger;
import trinity.config.TrinityConfig;
import trinity.registry.TrinityBlockEntities;
import trinity.registry.TrinityBlocks;
import trinity.registry.TrinityCreativeTabs;
import trinity.registry.TrinityDataComponents;
import trinity.registry.TrinityEntities;
import trinity.registry.TrinityFluids;
import trinity.registry.TrinityItems;
import trinity.registry.TrinityMenus;
import trinity.registry.TrinitySounds;

@Mod(Trinity.MOD_ID)
public class Trinity {
    public static final String MOD_ID = "trinity";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Trinity(IEventBus modBus, ModContainer container) {
        TrinityBlocks.BLOCKS.register(modBus);
        TrinityItems.ITEMS.register(modBus);
        TrinityFluids.FLUID_TYPES.register(modBus);
        TrinityFluids.FLUIDS.register(modBus);
        TrinityBlockEntities.BLOCK_ENTITIES.register(modBus);
        TrinityEntities.ENTITIES.register(modBus);
        TrinityMenus.MENUS.register(modBus);
        TrinitySounds.SOUNDS.register(modBus);
        TrinityDataComponents.COMPONENTS.register(modBus);
        TrinityCreativeTabs.CREATIVE_MODE_TABS.register(modBus);
        modBus.addListener(Trinity::registerCapabilities);

        container.registerConfig(ModConfig.Type.COMMON, TrinityConfig.SPEC, "trinity.toml");
        LOGGER.info("Trinity loaded for Minecraft 1.21.1 / NeoForge");
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                TrinityBlockEntities.SHIELDED_CONTAINER.get(),
                (blockEntity, side) -> new InvWrapper(blockEntity));
    }
}
