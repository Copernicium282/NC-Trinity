package trinity.datagen;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import trinity.Trinity;

@EventBusSubscriber(modid = Trinity.MOD_ID)
public final class TrinityDataGen {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        event.getGenerator().addProvider(event.includeClient(), new TrinityLangProvider(event));
        event.getGenerator().addProvider(event.includeClient(),
                new TrinityBlockStateProvider(event.getGenerator().getPackOutput(), existingFileHelper));
        event.getGenerator().addProvider(event.includeClient(),
                new TrinityItemModelProvider(event.getGenerator().getPackOutput(), existingFileHelper));
    }

    private TrinityDataGen() {
    }
}
