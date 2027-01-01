package trinity.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import trinity.radiation.ChunkRadiationPulse;

/** Radioactive Wasteland Earth: tier 1 chunk pulse, decays to nuclearcraft:wasteland_earth. */
public class RadioactiveEarthBlock extends Block {
    public RadioactiveEarthBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ChunkRadiationPulse.pulse(level, pos, ChunkRadiationPulse.SALTED_EARTH);
        if (random.nextInt(5) == 0) {
            Block target = BuiltInRegistries.BLOCK.getOptional(
                    ResourceLocation.fromNamespaceAndPath("nuclearcraft", "wasteland_earth")).orElse(null);
            if (target != null) {
                level.setBlockAndUpdate(pos, target.defaultBlockState());
            }
        }
    }
}
