package net.mastermaxi.mastermaxisvanillaplus.screen;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.collection.DefaultedList;

public class PotionBandolierScreenHandler extends ScreenHandler {

    private final ItemStack bandolierStack;
    private final SimpleInventory bandolierInventory;

    public PotionBandolierScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ItemStack.EMPTY);
    }

    public PotionBandolierScreenHandler(int syncId, PlayerInventory playerInventory, ItemStack stack) {
        super(ModScreenHandlerTypes.POTION_BANDOLIER, syncId);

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
        this.bandolierStack = target;

        this.bandolierInventory = new SimpleInventory(PotionBandolierItem.SLOTS);
        if (!this.bandolierStack.isEmpty()) {
            DefaultedList<ItemStack> potions = PotionBandolierItem.getStoredPotions(this.bandolierStack);
            for (int i = 0; i < potions.size(); i++) {
                this.bandolierInventory.setStack(i, potions.get(i));
            }
        }

        this.bandolierInventory.addListener(inv -> saveBandolierContents(playerInventory.player));

        // 6 Potion Slots (x = 30, 50, 70, 90, 110, 130; y = 4)
        int[] slotX = {30, 50, 70, 90, 110, 130};
        for (int i = 0; i < 6; i++) {
            this.addSlot(new PotionSlot(this.bandolierInventory, i, slotX[i], 4));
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

    private void saveBandolierContents(PlayerEntity player) {
        if (!this.bandolierStack.isEmpty()) {
            DefaultedList<ItemStack> potions = DefaultedList.ofSize(PotionBandolierItem.SLOTS, ItemStack.EMPTY);
            for (int i = 0; i < PotionBandolierItem.SLOTS; i++) {
                potions.set(i, this.bandolierInventory.getStack(i));
            }
            PotionBandolierItem.setStoredPotions(this.bandolierStack, potions);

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
                // Moving from Potion Bandolier to Player Inventory (slots 6..41)
                if (!this.insertItem(originalStack, 6, 42, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Moving from Player Inventory to Potion Bandolier (slots 0..5)
                if (PotionBandolierItem.isPotion(originalStack)) {
                    if (!this.insertPotionItem(originalStack, 0, 6)) {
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

    private boolean insertPotionItem(ItemStack stack, int startIndex, int endIndex) {
        boolean transferred = false;

        for (int i = startIndex; i < endIndex; i++) {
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
            for (int i = startIndex; i < endIndex; i++) {
                Slot targetSlot = this.slots.get(i);
                ItemStack slotStack = targetSlot.getStack();

                if (slotStack.isEmpty() && targetSlot.canInsert(stack)) {
                    int toMove = Math.min(stack.getCount(), PotionBandolierItem.MAX_POTION_STACK);
                    ItemStack newStack = stack.split(toMove);
                    targetSlot.setStack(newStack);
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

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        if (player.getWorld().isClient) return;
        saveBandolierContents(player);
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
