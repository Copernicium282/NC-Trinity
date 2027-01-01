package trinity.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;
import trinity.block.entity.ShieldedContainerBlockEntity;

/** Block entity registry; entries are added alongside their blocks. */
public final class TrinityBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(
            Registries.BLOCK_ENTITY_TYPE, Trinity.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShieldedContainerBlockEntity>>
            SHIELDED_CONTAINER = BLOCK_ENTITIES.register("shielded_container",
            () -> BlockEntityType.Builder.of(ShieldedContainerBlockEntity::new,
                    TrinityBlocks.LIGHT_CONTAINER.get(),
                    TrinityBlocks.MEDIUM_CONTAINER.get(),
                    TrinityBlocks.HEAVY_CONTAINER.get()).build(null));

    private TrinityBlockEntities() {
    }
}
