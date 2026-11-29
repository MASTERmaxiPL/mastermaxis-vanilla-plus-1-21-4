package net.mastermaxi.mastermaxisvanillaplus.screen;

import net.mastermaxi.mastermaxisvanillaplus.item.BuildingSackItem;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class BuildingSackScreenHandler extends AbstractBeltBagScreenHandler {

    public BuildingSackScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ItemStack.EMPTY);
    }

    public BuildingSackScreenHandler(int syncId, PlayerInventory playerInventory, ItemStack stack) {
        super(
                ModScreenHandlerTypes.BUILDING_SACK,
                syncId,
                playerInventory,
                stack,
                BuildingSackItem.SLOTS,
                BuildingSackItem::getStoredBlocks,
                BuildingSackItem::setStoredBlocks,
                BuildingSackItem::isBlockItem,
                BlockSlot::new
        );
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
