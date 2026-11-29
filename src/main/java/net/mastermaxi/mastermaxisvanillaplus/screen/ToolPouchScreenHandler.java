package net.mastermaxi.mastermaxisvanillaplus.screen;

import net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class ToolPouchScreenHandler extends AbstractBeltBagScreenHandler {

    public ToolPouchScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ItemStack.EMPTY);
    }

    public ToolPouchScreenHandler(int syncId, PlayerInventory playerInventory, ItemStack stack) {
        super(
                ModScreenHandlerTypes.TOOL_POUCH,
                syncId,
                playerInventory,
                stack,
                ToolPouchItem.SLOTS,
                ToolPouchItem::getStoredTools,
                ToolPouchItem::setStoredTools,
                ToolPouchItem::isTool,
                ToolSlot::new
        );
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
