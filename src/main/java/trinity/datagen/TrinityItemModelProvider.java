package trinity.datagen;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import trinity.Trinity;
import trinity.registry.TrinityItems;

public final class TrinityItemModelProvider extends ItemModelProvider {
    public TrinityItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Trinity.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(TrinityItems.LIGHT_SHIELDED_PIG.get());
        basicItem(TrinityItems.MEDIUM_SHIELDED_PIG.get());
        basicItem(TrinityItems.HEAVY_SHIELDED_PIG.get());
    }
}
