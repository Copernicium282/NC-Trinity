package trinity.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;

/** Block entity registry; entries are added alongside their blocks. */
public final class TrinityBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(
            Registries.BLOCK_ENTITY_TYPE, Trinity.MOD_ID);

    private TrinityBlockEntities() {
    }
}
