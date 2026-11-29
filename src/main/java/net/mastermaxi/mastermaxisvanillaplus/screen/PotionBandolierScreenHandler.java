package net.mastermaxi.mastermaxisvanillaplus.screen;

import net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class PotionBandolierScreenHandler extends AbstractBeltBagScreenHandler {

    public PotionBandolierScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ItemStack.EMPTY);
    }

    public PotionBandolierScreenHandler(int syncId, PlayerInventory playerInventory, ItemStack stack) {
        super(
                ModScreenHandlerTypes.POTION_BANDOLIER,
                syncId,
                playerInventory,
                stack,
                PotionBandolierItem.SLOTS,
                PotionBandolierItem::getStoredPotions,
                PotionBandolierItem::setStoredPotions,
                PotionBandolierItem::isPotion,
                PotionSlot::new
        );
    }

    @Override
    protected boolean insertIntoBag(ItemStack stack) {
        boolean transferred = false;

        for (int i = 0; i < this.bagSlots; i++) {
            Slot targetSlot = this.slots.get(i);
            ItemStack slotStack = targetSlot.getStack();

            if (!slotStack.isEmpty() && ItemStack.areItemsAndComponentsEqual(stack, slotStack)) {
                int available = PotionBandolierItem.MAX_POTION_STACK - slotStack.getCount();
                if (available > 0) {
                    int toMove = Math.min(stack.getCount(), available);
                    slotStack.increment(toMove);
                    stack.decrement(toMove);
                    targetSlot.markDirty();
                    transferred = true;
                    if (stack.isEmpty()) {
                        break;
                    }
                }
            }
        }

        if (!stack.isEmpty()) {
            for (int i = 0; i < this.bagSlots; i++) {
                Slot targetSlot = this.slots.get(i);
                ItemStack slotStack = targetSlot.getStack();

                if (slotStack.isEmpty() && targetSlot.canInsert(stack)) {
                    int toMove = Math.min(stack.getCount(), PotionBandolierItem.MAX_POTION_STACK);
                    ItemStack splitStack = stack.split(toMove);
                    targetSlot.setStack(splitStack);
                    targetSlot.markDirty();
                    transferred = true;
                    if (stack.isEmpty()) {
                        break;
                    }
                }
            }
        }

        return transferred;
    }

    public static class PotionSlot extends Slot {
        public PotionSlot(Inventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return PotionBandolierItem.isPotion(stack);
        }

        @Override
        public int getMaxItemCount() {
            return PotionBandolierItem.MAX_POTION_STACK;
        }

        @Override
        public int getMaxItemCount(ItemStack stack) {
            return PotionBandolierItem.MAX_POTION_STACK;
        }
    }
}
