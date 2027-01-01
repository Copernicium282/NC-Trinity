package trinity.registry;

import igentuman.nr.api.shielding.ShieldingTier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;
import trinity.block.ShieldedContainerBlock;

/** Block registry; entries are added as each legacy system is ported. */
public final class TrinityBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Trinity.MOD_ID);

    public static final DeferredBlock<ShieldedContainerBlock> LIGHT_CONTAINER =
            BLOCKS.register("light_container",
                    () -> new ShieldedContainerBlock(ShieldingTier.LIGHT, containerProperties()));
    public static final DeferredBlock<ShieldedContainerBlock> MEDIUM_CONTAINER =
            BLOCKS.register("medium_container",
                    () -> new ShieldedContainerBlock(ShieldingTier.MID, containerProperties()));
    public static final DeferredBlock<ShieldedContainerBlock> HEAVY_CONTAINER =
            BLOCKS.register("heavy_container",
                    () -> new ShieldedContainerBlock(ShieldingTier.HEAVY, containerProperties()));

    private static BlockBehaviour.Properties containerProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(2.0F)
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    private TrinityBlocks() {
    }
}
