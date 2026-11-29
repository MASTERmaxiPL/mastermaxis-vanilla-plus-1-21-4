package net.mastermaxi.mastermaxisvanillaplus.screen;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.mastermaxi.mastermaxisvanillaplus.item.BuildingSackItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.collection.DefaultedList;

public class BuildingSackScreenHandler extends ScreenHandler {

    private final ItemStack sackStack;
    private final SimpleInventory sackInventory;

    public BuildingSackScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ItemStack.EMPTY);
    }

    public BuildingSackScreenHandler(int syncId, PlayerInventory playerInventory, ItemStack stack) {
        super(ModScreenHandlerTypes.BUILDING_SACK, syncId);

        ItemStack target = stack;
        if (target.isEmpty()) {
            AccessoriesCapability cap = AccessoriesCapability.get(playerInventory.player);
            if (cap != null) {
                AccessoriesContainer belt = cap.getContainers().get("belt");
                if (belt != null) {
                    target = belt.getAccessories().getStack(0);
                }
            }
        }
        this.sackStack = target;

        this.sackInventory = new SimpleInventory(BuildingSackItem.SLOTS);
        if (!this.sackStack.isEmpty()) {
            DefaultedList<ItemStack> blocks = BuildingSackItem.getStoredBlocks(this.sackStack);
            for (int i = 0; i < blocks.size(); i++) {
                this.sackInventory.setStack(i, blocks.get(i));
            }
        }

        this.sackInventory.addListener(inv -> saveSackContents(playerInventory.player));

        // 6 Block Slots (x = 30, 50, 70, 90, 110, 130; y = 4)
        int[] slotX = {30, 50, 70, 90, 110, 130};
        for (int i = 0; i < 6; i++) {
            this.addSlot(new BlockSlot(this.sackInventory, i, slotX[i], 4));
        }

        // Player Inventory (3 rows x 9 columns at y = 29)
        int playerInvY = 29;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(playerInventory, c + r * 9 + 9, 8 + c * 18, playerInvY + r * 18));
            }
        }

        // Player Hotbar (1 row x 9 columns at y = 87)
        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(playerInventory, c, 8 + c * 18, playerInvY + 58));
        }
    }

    private void saveSackContents(PlayerEntity player) {
        if (!this.sackStack.isEmpty()) {
            DefaultedList<ItemStack> blocks = DefaultedList.ofSize(BuildingSackItem.SLOTS, ItemStack.EMPTY);
            for (int i = 0; i < BuildingSackItem.SLOTS; i++) {
                blocks.set(i, this.sackInventory.getStack(i));
            }
            BuildingSackItem.setStoredBlocks(this.sackStack, blocks);

            AccessoriesCapability cap = AccessoriesCapability.get(player);
            if (cap != null) {
                AccessoriesContainer belt = cap.getContainers().get("belt");
                if (belt != null) belt.markChanged();
            }
        }
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if (slot.hasStack()) {
            ItemStack originalStack = slot.getStack();
            newStack = originalStack.copy();

            if (slotIndex < 6) {
                // Moving from Building Sack to Player Inventory (slots 6..41)
                if (!this.insertItem(originalStack, 6, 42, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Moving from Player Inventory to Building Sack (slots 0..5)
                if (BuildingSackItem.isBlockItem(originalStack)) {
                    if (!this.insertItem(originalStack, 0, 6, false)) {
                        return ItemStack.EMPTY;
                    }
                } else {
                    return ItemStack.EMPTY;
                }
            }

            if (originalStack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }

            if (originalStack.getCount() == newStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTakeItem(player, originalStack);
        }

        return newStack;
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        if (player.getWorld().isClient) return;
        saveSackContents(player);
    }

    public static class BlockSlot extends Slot {
        public BlockSlot(Inventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return BuildingSackItem.isBlockItem(stack);
        }
    }
}
