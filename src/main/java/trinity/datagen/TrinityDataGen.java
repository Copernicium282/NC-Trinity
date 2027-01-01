package trinity.datagen;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.ExistingFileHelper.IResourceType;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import trinity.Trinity;

@EventBusSubscriber(modid = Trinity.MOD_ID)
public final class TrinityDataGen {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        event.getGenerator().addProvider(event.includeClient(), new TrinityLangProvider(event));
        event.getGenerator().addProvider(event.includeClient(),
                new TrinityBlockStateProvider(event.getGenerator().getPackOutput(),
                        allowNeotericAssets(existingFileHelper)));
        event.getGenerator().addProvider(event.includeClient(),
                new TrinityItemModelProvider(event.getGenerator().getPackOutput(), existingFileHelper));

        event.getGenerator().addProvider(event.includeServer(),
                new LootTableProvider(event.getGenerator().getPackOutput(), Set.of(),
                        List.of(new LootTableProvider.SubProviderEntry(TrinityBlockLoot::new,
                                LootContextParamSets.BLOCK)),
                        event.getLookupProvider()));
        event.getGenerator().addProvider(event.includeServer(),
                new TrinityRadiationBindingProvider(event.getGenerator().getPackOutput()));
    }

    /**
     * Data generation does not load Neoteric asset packs, so its
     * nuclearcraft:block/wasteland_earth texture is not visible to
     * ExistingFileHelper.exists. Allow that one reference and delegate every other
     * check so Trinity's own textures are still validated.
     */
    private static ExistingFileHelper allowNeotericAssets(ExistingFileHelper delegate) {
        return new ExistingFileHelper(Collections.emptyList(), Collections.emptySet(), true, "assets", null) {
            private boolean isNeotericWastelandEarth(ResourceLocation location) {
                return "nuclearcraft".equals(location.getNamespace())
                        && "block/wasteland_earth".equals(location.getPath());
            }

            @Override
            public boolean exists(ResourceLocation location, PackType type) {
                return isNeotericWastelandEarth(location) || delegate.exists(location, type);
            }

            @Override
            public boolean exists(ResourceLocation location, IResourceType type) {
                return isNeotericWastelandEarth(location) || delegate.exists(location, type);
            }

            @Override
            public boolean exists(ResourceLocation location, PackType type, String path, String name) {
                return isNeotericWastelandEarth(location) || delegate.exists(location, type, path, name);
            }
        };
    }

    private TrinityDataGen() {
    }
}
