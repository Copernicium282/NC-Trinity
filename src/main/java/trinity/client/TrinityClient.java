package trinity.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import trinity.Trinity;
import trinity.registry.TrinityMenus;

@Mod(value = Trinity.MOD_ID, dist = Dist.CLIENT)
public final class TrinityClient {
    public TrinityClient(ModContainer container, IEventBus modBus) {
        modBus.addListener(TrinityClient::registerScreens);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(TrinityMenus.SHIELDED_CONTAINER.get(), ShieldedContainerScreen::new);
    }
}
