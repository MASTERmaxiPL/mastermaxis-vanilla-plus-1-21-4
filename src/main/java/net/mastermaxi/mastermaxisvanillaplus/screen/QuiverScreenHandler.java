package net.mastermaxi.mastermaxisvanillaplus.screen;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.mastermaxi.mastermaxisvanillaplus.entity.custom.BackpackEntity;
import net.mastermaxi.mastermaxisvanillaplus.item.BoltItem;
import net.mastermaxi.mastermaxisvanillaplus.item.QuiverItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.collection.DefaultedList;

public class QuiverScreenHandler extends ScreenHandler {

    private static final int[] QUIVER_SLOT_X = {49, 69, 89, 109};
    private static final int PLAYER_INV_SLOTS = 36;

    private final ItemStack quiverStack;
    private final SimpleInventory quiverInventory;
    private final int entityId;

    public QuiverScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, ItemStack.EMPTY, -1);
    }

    public QuiverScreenHandler(int syncId, PlayerInventory playerInventory, ItemStack stack) {
        this(syncId, playerInventory, stack, -1);
    }

    public QuiverScreenHandler(int syncId, PlayerInventory playerInventory, ItemStack stack, int entityId) {
        super(ModScreenHandlerTypes.QUIVER, syncId);
        this.entityId = entityId;

        ItemStack target = stack;
        if (target.isEmpty()) {
            AccessoriesCapability cap = AccessoriesCapability.get(playerInventory.player);
            if (cap != null) {
                AccessoriesContainer back = cap.getContainers().get("back");
                if (back != null) {
                    target = back.getAccessories().getStack(0);
                }
            }
        }
        this.quiverStack = target;

        this.quiverInventory = new SimpleInventory(QuiverItem.SLOTS);
        if (!this.quiverStack.isEmpty()) {
            DefaultedList<ItemStack> arrows = QuiverItem.getStoredArrows(this.quiverStack);
            for (int i = 0; i < arrows.size() && i < QuiverItem.SLOTS; i++) {
                this.quiverInventory.setStack(i, arrows.get(i));
            }
        }

        this.quiverInventory.addListener(inv -> saveQuiverContents(playerInventory.player));

        for (int i = 0; i < QuiverItem.SLOTS; i++) {
            this.addSlot(new Slot(this.quiverInventory, i, QUIVER_SLOT_X[i], 4) {
                @Override
                public boolean canInsert(ItemStack itemStack) {
                    return isArrowOrBolt(itemStack);
                }
            });
        }

        int playerInvY = 29;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(playerInventory, c + r * 9 + 9, 8 + c * 18, playerInvY + r * 18));
            }
        }

        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(playerInventory, c, 8 + c * 18, playerInvY + 58));
        }
    }

    private void saveQuiverContents(PlayerEntity player) {
        if (player.getWorld().isClient || this.quiverStack.isEmpty()) return;

        DefaultedList<ItemStack> arrows = DefaultedList.ofSize(QuiverItem.SLOTS, ItemStack.EMPTY);
        for (int i = 0; i < QuiverItem.SLOTS; i++) {
            arrows.set(i, this.quiverInventory.getStack(i));
        }
        QuiverItem.setStoredArrows(this.quiverStack, arrows);

        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap != null) {
            AccessoriesContainer back = cap.getContainers().get("back");
            if (back != null) back.markChanged();
        }

        if (this.entityId >= 0) {
            Entity e = player.getWorld().getEntityById(this.entityId);
            if (e instanceof BackpackEntity bEntity) {
                bEntity.setBackpackStack(this.quiverStack);
            }
        }
    }

    private static boolean isArrowOrBolt(ItemStack stack) {
        return stack.isIn(ItemTags.ARROWS) || stack.getItem() instanceof BoltItem;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        if (this.entityId >= 0) {
            Entity e = player.getWorld().getEntityById(this.entityId);
            return e instanceof BackpackEntity && e.isAlive() && e.squaredDistanceTo(player) <= 64.0;
        }
        return true;
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);

        if (slot.hasStack()) {
            ItemStack originalStack = slot.getStack();
            newStack = originalStack.copy();

            if (slotIndex < QuiverItem.SLOTS) {
                if (!this.insertItem(originalStack, QuiverItem.SLOTS, QuiverItem.SLOTS + PLAYER_INV_SLOTS, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (isArrowOrBolt(originalStack)) {
                    if (!this.insertItem(originalStack, 0, QuiverItem.SLOTS, false)) {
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
        saveQuiverContents(player);
    }
}
