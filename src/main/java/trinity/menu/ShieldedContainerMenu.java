package trinity.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import trinity.block.entity.ShieldedContainerBlockEntity;
import trinity.registry.TrinityMenus;

/** Inventory menu matching legacy ContainerBasic slot order and positions. */
public final class ShieldedContainerMenu extends AbstractContainerMenu {
    private static final int HOTBAR_SLOTS = 9;
    private static final int PLAYER_SLOTS = 36;
    private static final int CONTAINER_SLOTS = ShieldedContainerBlockEntity.SLOT_COUNT;
    private static final int CONTAINER_FIRST_SLOT = PLAYER_SLOTS;
    private final ShieldedContainerBlockEntity blockEntity;
    private final Container container;

    public ShieldedContainerMenu(int containerId, Inventory playerInventory,
                                 ShieldedContainerBlockEntity blockEntity) {
        super(TrinityMenus.SHIELDED_CONTAINER.get(), containerId);
        this.blockEntity = blockEntity;
        this.container = blockEntity;
        addSlots(playerInventory, container);
    }

    public ShieldedContainerMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        this(containerId, playerInventory, resolveClientContainer(playerInventory, data));
    }

    private static ShieldedContainerBlockEntity resolveClientContainer(Inventory inventory,
                                                                        RegistryFriendlyByteBuf data) {
        BlockPos pos = data.readBlockPos();
        BlockEntity blockEntity = inventory.player.level().getBlockEntity(pos);
        if (blockEntity instanceof ShieldedContainerBlockEntity container) {
            return container;
        }
        throw new IllegalStateException("Missing shielded container at " + pos);
    }

    private void addSlots(Inventory playerInventory, Container container) {
        // Legacy ContainerBasic adds vanilla slots first, then the 3x3 container slots.
        for (int x = 0; x < HOTBAR_SLOTS; x++) {
            addSlot(new Slot(playerInventory, x, 8 + x * 18, 145));
        }
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 9; x++) {
                addSlot(new Slot(playerInventory, HOTBAR_SLOTS + y * 9 + x,
                        8 + x * 18, 87 + y * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new SlotShielded(container, row * 3 + column,
                        62 + column * 18, 20 + row * 18));
            }
        }
    }

    public ShieldedContainerBlockEntity blockEntity() {
        return blockEntity;
    }

    @Override
    public boolean stillValid(Player player) {
        return blockEntity.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot sourceSlot = slots.get(index);
        if (!sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copy = sourceStack.copy();
        if (index < PLAYER_SLOTS) {
            if (!moveItemStackTo(sourceStack, CONTAINER_FIRST_SLOT,
                    CONTAINER_FIRST_SLOT + CONTAINER_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(sourceStack, 0, PLAYER_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (sourceStack.isEmpty()) {
            sourceSlot.setByPlayer(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(player, sourceStack);
        return copy;
    }
}
