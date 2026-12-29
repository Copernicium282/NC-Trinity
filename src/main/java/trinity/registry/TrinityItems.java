package trinity.registry;

import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;

/** Item registry; entries are added as each legacy system is ported. */
public final class TrinityItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Trinity.MOD_ID);

    private TrinityItems() {
    }
}
