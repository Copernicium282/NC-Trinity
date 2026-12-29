package trinity.datagen;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import trinity.Trinity;

@EventBusSubscriber(modid = Trinity.MOD_ID)
public final class TrinityDataGen {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        event.getGenerator().addProvider(event.includeClient(), new TrinityLangProvider(event));
    }

    private TrinityDataGen() {
    }
}
