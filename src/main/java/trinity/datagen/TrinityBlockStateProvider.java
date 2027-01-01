package trinity.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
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

        ModelFile trinititeModel = models().cube("trinitite",
                mcLoc("block/sand"),
                modLoc("block/trinitite_top"),
                modLoc("block/trinitite_side"),
                modLoc("block/trinitite_side"),
                modLoc("block/trinitite_side"),
                modLoc("block/trinitite_side"));
        simpleBlockWithItem(TrinityBlocks.TRINITITE.get(), trinititeModel);
        simpleBlockWithItem(TrinityBlocks.SOLID_TRINITITE.get(),
                models().cubeAll("solid_trinitite", modLoc("block/trinitite_top")));

        ResourceLocation wastelandEarth =
                ResourceLocation.fromNamespaceAndPath("nuclearcraft", "block/wasteland_earth");
        simpleBlockWithItem(TrinityBlocks.RADIOACTIVE_EARTH.get(),
                models().cubeAll("radioactive_earth", wastelandEarth));
        simpleBlockWithItem(TrinityBlocks.RADIOACTIVE_EARTH2.get(),
                models().cubeAll("radioactive_earth2", wastelandEarth));

        simpleBlockWithItem(TrinityBlocks.SALTED_SAND.get(),
                models().cubeAll("salted_sand", mcLoc("block/sand")));
        simpleBlockWithItem(TrinityBlocks.SALTED_SAND2.get(),
                models().cubeAll("salted_sand2", mcLoc("block/sand")));
    }

    private void container(Block block, String name, String textureBase) {
        ModelFile model = models().cubeColumn(name,
                modLoc("block/" + textureBase + "_side"),
                modLoc("block/" + textureBase + "_top"));
        simpleBlockWithItem(block, model);
    }
}
