package trinity.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import trinity.radiation.ChunkRadiationPulse;
import trinity.registry.TrinityBlocks;

/** Highly Radioactive Sand: falls like sand, tier 5 chunk pulse, decays to salted_sand. */
public class HeavySaltedSandBlock extends FallingBlock {
    public HeavySaltedSandBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return simpleCodec(HeavySaltedSandBlock::new);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ChunkRadiationPulse.pulse(level, pos, ChunkRadiationPulse.HEAVY_SALTED_EARTH);
        if (random.nextInt(5) == 0) {
            level.setBlockAndUpdate(pos, TrinityBlocks.SALTED_SAND.get().defaultBlockState());
        }
    }
}
