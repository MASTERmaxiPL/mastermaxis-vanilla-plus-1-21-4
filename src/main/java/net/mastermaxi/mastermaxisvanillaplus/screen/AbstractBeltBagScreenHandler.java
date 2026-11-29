package net.mastermaxi.mastermaxisvanillaplus.screen;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.collection.DefaultedList;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

public abstract class AbstractBeltBagScreenHandler extends ScreenHandler {

    @FunctionalInterface
    protected interface SlotFactory {
        Slot create(Inventory inventory, int index, int x, int y);
    }

    private static final int[] BELT_SLOT_X = {30, 50, 70, 90, 110, 130};
    private static final int PLAYER_INV_SLOTS = 36;

    protected final ItemStack bagStack;
    protected final SimpleInventory bagInventory;
    protected final int bagSlots;
    private final BiConsumer<ItemStack, DefaultedList<ItemStack>> setter;
    private final Predicate<ItemStack> itemFilter;

    protected AbstractBeltBagScreenHandler(
            ScreenHandlerType<?> type,
            int syncId,
            PlayerInventory playerInventory,
            ItemStack stack,
            int bagSlots,
            Function<ItemStack, DefaultedList<ItemStack>> getter,
            BiConsumer<ItemStack, DefaultedList<ItemStack>> setter,
            Predicate<ItemStack> itemFilter,
            SlotFactory slotFactory
    ) {
        super(type, syncId);
        this.bagSlots = bagSlots;
        this.setter = setter;
        this.itemFilter = itemFilter;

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
        this.bagStack = target;

        this.bagInventory = new SimpleInventory(bagSlots);
        if (!this.bagStack.isEmpty()) {
            DefaultedList<ItemStack> stored = getter.apply(this.bagStack);
            for (int i = 0; i < stored.size() && i < bagSlots; i++) {
                this.bagInventory.setStack(i, stored.get(i));
            }
        }

        this.bagInventory.addListener(inv -> saveBagContents(playerInventory.player));

        for (int i = 0; i < bagSlots; i++) {
            this.addSlot(slotFactory.create(this.bagInventory, i, BELT_SLOT_X[i], 4));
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

    protected void saveBagContents(PlayerEntity player) {
        if (player.getWorld().isClient || this.bagStack.isEmpty()) return;

        DefaultedList<ItemStack> items = DefaultedList.ofSize(this.bagSlots, ItemStack.EMPTY);
        for (int i = 0; i < this.bagSlots; i++) {
            items.set(i, this.bagInventory.getStack(i));
        }
        this.setter.accept(this.bagStack, items);

        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap != null) {
            AccessoriesContainer belt = cap.getContainers().get("belt");
            if (belt != null) belt.markChanged();
        }
    }

    protected boolean insertIntoBag(ItemStack stack) {
        return this.insertItem(stack, 0, this.bagSlots, false);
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

            if (slotIndex < this.bagSlots) {
                if (!this.insertItem(originalStack, this.bagSlots, this.bagSlots + PLAYER_INV_SLOTS, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (this.itemFilter.test(originalStack)) {
                    if (!this.insertIntoBag(originalStack)) {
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
        saveBagContents(player);
    }
}
