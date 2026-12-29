package trinity.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;

/** Entity registry for primed bombs, fallout and explosion effect entities. */
public final class TrinityEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(
            Registries.ENTITY_TYPE, Trinity.MOD_ID);

    private TrinityEntities() {
    }
}
