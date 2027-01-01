package trinity.datagen;

import java.util.Collections;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import trinity.registry.TrinityBlocks;
import trinity.registry.TrinityItems;

/** Block loot tables for the M4 material slice. */
public final class TrinityBlockLoot extends BlockLootSubProvider {
    public TrinityBlockLoot(HolderLookup.Provider registries) {
        super(Collections.emptySet(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        add(TrinityBlocks.TRINITITE.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(Items.SAND)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(TrinityItems.TRINITITE_SHARD.get()))));
        dropSelf(TrinityBlocks.SOLID_TRINITITE.get());
        dropSelf(TrinityBlocks.RADIOACTIVE_EARTH.get());
        dropSelf(TrinityBlocks.RADIOACTIVE_EARTH2.get());
        dropSelf(TrinityBlocks.SALTED_SAND.get());
        dropSelf(TrinityBlocks.SALTED_SAND2.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return List.of(
                TrinityBlocks.TRINITITE.get(),
                TrinityBlocks.SOLID_TRINITITE.get(),
                TrinityBlocks.RADIOACTIVE_EARTH.get(),
                TrinityBlocks.RADIOACTIVE_EARTH2.get(),
                TrinityBlocks.SALTED_SAND.get(),
                TrinityBlocks.SALTED_SAND2.get());
    }
}
