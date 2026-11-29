package net.mastermaxi.mastermaxisvanillaplus.item;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;

public class ContainerItemHelper {

    public static DefaultedList<ItemStack> getStoredStacks(ItemStack stack, int size) {
        DefaultedList<ItemStack> list = DefaultedList.ofSize(size, ItemStack.EMPTY);
        ContainerComponent component = stack.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
        component.copyTo(list);
        return list;
    }

    public static void setStoredStacks(ItemStack stack, DefaultedList<ItemStack> items) {
        boolean hasAny = false;
        for (ItemStack item : items) {
            if (!item.isEmpty()) {
                hasAny = true;
                break;
            }
        }
        if (hasAny) {
            stack.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(items));
        } else {
            stack.remove(DataComponentTypes.CONTAINER);
        }
    }
}
