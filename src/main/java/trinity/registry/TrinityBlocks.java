package trinity.registry;

import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;

/** Block registry; entries are added as each legacy system is ported. */
public final class TrinityBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Trinity.MOD_ID);

    private TrinityBlocks() {
    }
}
