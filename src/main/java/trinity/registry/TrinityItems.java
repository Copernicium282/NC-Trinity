package trinity.registry;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import trinity.Trinity;
import trinity.item.ShieldedContainerBlockItem;
import trinity.item.ShieldedPigItem;

/** Item registry; entries are added as each legacy system is ported. */
public final class TrinityItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Trinity.MOD_ID);

    public static final DeferredItem<ShieldedContainerBlockItem> LIGHT_CONTAINER =
            ITEMS.register("light_container",
                    () -> new ShieldedContainerBlockItem(TrinityBlocks.LIGHT_CONTAINER.get(), new Item.Properties()));
    public static final DeferredItem<ShieldedContainerBlockItem> MEDIUM_CONTAINER =
            ITEMS.register("medium_container",
                    () -> new ShieldedContainerBlockItem(TrinityBlocks.MEDIUM_CONTAINER.get(), new Item.Properties()));
    public static final DeferredItem<ShieldedContainerBlockItem> HEAVY_CONTAINER =
            ITEMS.register("heavy_container",
                    () -> new ShieldedContainerBlockItem(TrinityBlocks.HEAVY_CONTAINER.get(), new Item.Properties()));

    public static final DeferredItem<ShieldedPigItem> LIGHT_SHIELDED_PIG =
            ITEMS.register("light_shielded_pig", () -> new ShieldedPigItem(0.1, new Item.Properties()));
    public static final DeferredItem<ShieldedPigItem> MEDIUM_SHIELDED_PIG =
            ITEMS.register("medium_shielded_pig", () -> new ShieldedPigItem(1.0, new Item.Properties()));
    public static final DeferredItem<ShieldedPigItem> HEAVY_SHIELDED_PIG =
            ITEMS.register("heavy_shielded_pig", () -> new ShieldedPigItem(10.0, new Item.Properties()));

    private TrinityItems() {
    }
}
