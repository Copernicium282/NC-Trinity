package trinity.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import trinity.Trinity;
import trinity.registry.TrinityBlocks;

public final class TrinityBlockStateProvider extends BlockStateProvider {
    public TrinityBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Trinity.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        container(TrinityBlocks.LIGHT_CONTAINER.get(), "light_container", "light_shielded");
        container(TrinityBlocks.MEDIUM_CONTAINER.get(), "medium_container", "medium_shielded");
        container(TrinityBlocks.HEAVY_CONTAINER.get(), "heavy_container", "heavy_shielded");
    }

    private void container(Block block, String name, String textureBase) {
        ModelFile model = models().cubeColumn(name,
                modLoc("block/" + textureBase + "_side"),
                modLoc("block/" + textureBase + "_top"));
        simpleBlockWithItem(block, model);
    }
}
