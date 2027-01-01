package trinity.registry;

import igentuman.nr.api.shielding.ShieldingTier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;
import trinity.block.HeavyRadioactiveEarthBlock;
import trinity.block.HeavySaltedSandBlock;
import trinity.block.RadioactiveEarthBlock;
import trinity.block.SaltedSandBlock;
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

    public static final DeferredBlock<Block> TRINITITE =
            BLOCKS.register("trinitite", () -> new Block(sandLikeProperties(2.0F)));
    public static final DeferredBlock<Block> SOLID_TRINITITE =
            BLOCKS.register("solid_trinitite", () -> new Block(sandLikeProperties(2.0F)));
    public static final DeferredBlock<RadioactiveEarthBlock> RADIOACTIVE_EARTH =
            BLOCKS.register("radioactive_earth", () -> new RadioactiveEarthBlock(earthProperties()));
    public static final DeferredBlock<HeavyRadioactiveEarthBlock> RADIOACTIVE_EARTH2 =
            BLOCKS.register("radioactive_earth2", () -> new HeavyRadioactiveEarthBlock(earthProperties()));
    public static final DeferredBlock<SaltedSandBlock> SALTED_SAND =
            BLOCKS.register("salted_sand", () -> new SaltedSandBlock(saltedSandProperties()));
    public static final DeferredBlock<HeavySaltedSandBlock> SALTED_SAND2 =
            BLOCKS.register("salted_sand2", () -> new HeavySaltedSandBlock(saltedSandProperties()));

    private static BlockBehaviour.Properties sandLikeProperties(float strength) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.SAND)
                .strength(strength)
                .sound(SoundType.SAND);
    }

    private static BlockBehaviour.Properties earthProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.DIRT)
                .strength(2.0F)
                .sound(SoundType.GRAVEL)
                .randomTicks();
    }

    private static BlockBehaviour.Properties saltedSandProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.SAND)
                .strength(0.5F)
                .sound(SoundType.SAND)
                .randomTicks();
    }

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
