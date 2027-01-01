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

        basicItem(TrinityItems.TRINITITE_SHARD.get());
        basicItem(TrinityItems.GEM_WITHERITE.get());
        basicItem(TrinityItems.GEM_DUST_WITHERITE.get());
        basicItem(TrinityItems.BARIUM.get());
        basicItem(TrinityItems.COMPOUND_BARIUM_NITRATE.get());
        basicItem(TrinityItems.COMPOUND_BARIUM_OXIDE.get());
        basicItem(TrinityItems.COMPOUND_LITHIUM_DEUTERIDE.get());
        basicItem(TrinityItems.DUST_AU_198.get());
        basicItem(TrinityItems.INGOT_AU_198.get());
        basicItem(TrinityItems.SOURCE_AU_198.get());
        basicItem(TrinityItems.U233_PIT.get());
        basicItem(TrinityItems.U235_PIT.get());
        basicItem(TrinityItems.NP237_PIT.get());
        basicItem(TrinityItems.PU239_PIT.get());
        basicItem(TrinityItems.AM242_PIT.get());
        basicItem(TrinityItems.CM247_PIT.get());
        basicItem(TrinityItems.BK248_PIT.get());
        basicItem(TrinityItems.CF249_PIT.get());
        basicItem(TrinityItems.CF251_PIT.get());
        basicItem(TrinityItems.NEUTRON_INITIATOR.get());
    }
}
