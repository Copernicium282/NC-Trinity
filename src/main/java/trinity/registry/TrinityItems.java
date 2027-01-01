package trinity.registry;

import net.minecraft.world.item.BlockItem;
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

    // M4 material/radiation slice: block items.
    public static final DeferredItem<BlockItem> TRINITITE =
            ITEMS.register("trinitite", () -> new BlockItem(TrinityBlocks.TRINITITE.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> SOLID_TRINITITE =
            ITEMS.register("solid_trinitite",
                    () -> new BlockItem(TrinityBlocks.SOLID_TRINITITE.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> RADIOACTIVE_EARTH =
            ITEMS.register("radioactive_earth",
                    () -> new BlockItem(TrinityBlocks.RADIOACTIVE_EARTH.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> RADIOACTIVE_EARTH2 =
            ITEMS.register("radioactive_earth2",
                    () -> new BlockItem(TrinityBlocks.RADIOACTIVE_EARTH2.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> SALTED_SAND =
            ITEMS.register("salted_sand",
                    () -> new BlockItem(TrinityBlocks.SALTED_SAND.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> SALTED_SAND2 =
            ITEMS.register("salted_sand2",
                    () -> new BlockItem(TrinityBlocks.SALTED_SAND2.get(), new Item.Properties()));

    // M4 material/radiation slice: items.
    public static final DeferredItem<Item> TRINITITE_SHARD =
            ITEMS.register("trinitite_shard", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> GEM_WITHERITE =
            ITEMS.register("gem_witherite", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> GEM_DUST_WITHERITE =
            ITEMS.register("gem_dust_witherite", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> BARIUM =
            ITEMS.register("barium", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> COMPOUND_BARIUM_NITRATE =
            ITEMS.register("compound_barium_nitrate", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> COMPOUND_BARIUM_OXIDE =
            ITEMS.register("compound_barium_oxide", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> COMPOUND_LITHIUM_DEUTERIDE =
            ITEMS.register("compound_lithium_deuteride", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> DUST_AU_198 =
            ITEMS.register("dust_au_198", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> INGOT_AU_198 =
            ITEMS.register("ingot_au_198", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SOURCE_AU_198 =
            ITEMS.register("source_au_198", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> U233_PIT =
            ITEMS.register("u233_pit", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> U235_PIT =
            ITEMS.register("u235_pit", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> NP237_PIT =
            ITEMS.register("np237_pit", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> PU239_PIT =
            ITEMS.register("pu239_pit", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> AM242_PIT =
            ITEMS.register("am242_pit", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> CM247_PIT =
            ITEMS.register("cm247_pit", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> BK248_PIT =
            ITEMS.register("bk248_pit", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> CF249_PIT =
            ITEMS.register("cf249_pit", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> CF251_PIT =
            ITEMS.register("cf251_pit", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> NEUTRON_INITIATOR =
            ITEMS.register("neutron_initiator", () -> new Item(new Item.Properties().stacksTo(1)));

    private TrinityItems() {
    }
}
