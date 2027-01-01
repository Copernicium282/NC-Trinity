package trinity.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import trinity.radiation.ChunkRadiationPulse;

/** Radioactive Sand: falls like sand, tier 1 chunk pulse, decays to minecraft:sand. */
public class SaltedSandBlock extends FallingBlock {
    public SaltedSandBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return simpleCodec(SaltedSandBlock::new);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ChunkRadiationPulse.pulse(level, pos, ChunkRadiationPulse.SALTED_EARTH);
        if (random.nextInt(5) == 0) {
            level.setBlockAndUpdate(pos, Blocks.SAND.defaultBlockState());
        }
    }
}
