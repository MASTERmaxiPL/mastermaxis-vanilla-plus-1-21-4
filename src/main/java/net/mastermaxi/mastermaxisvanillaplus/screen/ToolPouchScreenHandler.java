package net.mastermaxi.mastermaxisvanillaplus.screen;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.collection.DefaultedList;

public class ToolPouchScreenHandler extends ScreenHandler {

    private final ItemStack toolPouchStack;
    private final SimpleInventory toolPouchInventory;

    public ToolPouchScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ItemStack.EMPTY);
    }

    public ToolPouchScreenHandler(int syncId, PlayerInventory playerInventory, ItemStack stack) {
        super(ModScreenHandlerTypes.TOOL_POUCH, syncId);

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
        this.toolPouchStack = target;

        this.toolPouchInventory = new SimpleInventory(ToolPouchItem.SLOTS);
        if (!this.toolPouchStack.isEmpty()) {
            DefaultedList<ItemStack> tools = ToolPouchItem.getStoredTools(this.toolPouchStack);
            for (int i = 0; i < tools.size(); i++) {
                this.toolPouchInventory.setStack(i, tools.get(i));
            }
        }

        this.toolPouchInventory.addListener(inv -> saveToolPouchContents(playerInventory.player));

        // 6 Tool Slots (x = 30, 50, 70, 90, 110, 130; y = 4)
        int[] slotX = {30, 50, 70, 90, 110, 130};
        for (int i = 0; i < 6; i++) {
            this.addSlot(new ToolSlot(this.toolPouchInventory, i, slotX[i], 4));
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

    private void saveToolPouchContents(PlayerEntity player) {
        if (!this.toolPouchStack.isEmpty()) {
            DefaultedList<ItemStack> tools = DefaultedList.ofSize(ToolPouchItem.SLOTS, ItemStack.EMPTY);
            for (int i = 0; i < ToolPouchItem.SLOTS; i++) {
                tools.set(i, this.toolPouchInventory.getStack(i));
            }
            ToolPouchItem.setStoredTools(this.toolPouchStack, tools);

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
                // Moving from Tool Pouch to Player Inventory (slots 6..41)
                if (!this.insertItem(originalStack, 6, 42, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Moving from Player Inventory to Tool Pouch (slots 0..5)
                if (ToolPouchItem.isTool(originalStack)) {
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
        saveToolPouchContents(player);
    }

    public static class ToolSlot extends Slot {
        public ToolSlot(Inventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return ToolPouchItem.isTool(stack);
        }

        @Override
        public int getMaxItemCount() {
            return 1;
        }

        @Override
        public int getMaxItemCount(ItemStack stack) {
            return 1;
        }
    }
}
