package trinity.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import trinity.radiation.ChunkRadiationPulse;
import trinity.registry.TrinityBlocks;

/** Highly Radioactive Wasteland Earth: tier 5 chunk pulse, decays to radioactive_earth. */
public class HeavyRadioactiveEarthBlock extends Block {
    public HeavyRadioactiveEarthBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ChunkRadiationPulse.pulse(level, pos, ChunkRadiationPulse.HEAVY_SALTED_EARTH);
        if (random.nextInt(5) == 0) {
            level.setBlockAndUpdate(pos, TrinityBlocks.RADIOACTIVE_EARTH.get().defaultBlockState());
        }
    }
}
