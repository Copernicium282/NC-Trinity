package trinity.radiation;

import igentuman.nr.api.RadiationProfile;
import igentuman.nr.api.RadiationProfileBuilder;
import igentuman.nr.radiation.source.WorldSourceRegistry;
import igentuman.nr.radiation.storage.ChunkRadiationData;
import igentuman.nr.radiation.storage.NRAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Adds an additive Cs-137 atoms pulse to the chunk soil radiation profile.
 *
 * Mapping convention: K = 5.5e13 Bq per legacy rad/t. Atoms are
 * R * K * (half_life_ticks / 20.0) / ln(2), using NR's cs_137 half_life_ticks
 * of 19041131760, so that creation activity equals R * K Bq.
 */
public final class ChunkRadiationPulse {
    public static final double CS137_HALF_LIFE_TICKS = 19041131760.0D;
    public static final double K_BQ_PER_LEGACY_RAD_TICK = 5.5E13D;
    /** Cs-137 atoms per 1 legacy rad/tick. Equals R * K * (half_life/20) / ln(2). */
    public static final double CS137_ATOMS_PER_RAD_TICK =
            K_BQ_PER_LEGACY_RAD_TICK * (CS137_HALF_LIFE_TICKS / 20.0D) / Math.log(2.0D);
    public static final String CS137_ID = "nr:cs_137";
    public static final double SALTED_EARTH = 1.0D;
    public static final double HEAVY_SALTED_EARTH = 5.0D;

    private ChunkRadiationPulse() {
    }

    public static double cs137Atoms(double radsPerTick) {
        return radsPerTick * CS137_ATOMS_PER_RAD_TICK;
    }

    /**
     * Adds the Cs-137 pulse to the chunk's soil profile while preserving air,
     * water and existing soil isotopes. Marks the chunk contaminated.
     */
    public static void pulse(ServerLevel level, BlockPos pos, double radsPerTick) {
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
        if (chunk == null) {
            return;
        }
        long now = level.getGameTime();
        ChunkRadiationData data = chunk.getData(NRAttachments.CHUNK_RADIATION.get());
        RadiationProfile pulse = RadiationProfileBuilder.create()
                .timestamp(now)
                .isotope(CS137_ID, cs137Atoms(radsPerTick))
                .build();
        data.soil().mergeAtoms(pulse, 1.0D, now);
        WorldSourceRegistry.get(level).setChunkRadiation(pos, data.air(), data.water(), data.soil());
    }
}
