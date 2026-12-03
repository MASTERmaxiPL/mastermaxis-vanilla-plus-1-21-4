package net.mastermaxi.mastermaxisvanillaplus.item;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.mastermaxi.mastermaxisvanillaplus.component.BuildingSackState;
import net.mastermaxi.mastermaxisvanillaplus.component.ModDataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;

import java.util.ArrayList;
import java.util.List;

public class BuildingSackHelper {

    private static final float SWAP_CHANCE = 0.80F;

    public static void toggleActive(ServerPlayerEntity player) {
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return;
        ItemStack sackStack = belt.getAccessories().getStack(0);
        if (!(sackStack.getItem() instanceof BuildingSackItem)) return;

        BuildingSackState state = sackStack.getOrDefault(ModDataComponentTypes.BUILDING_SACK_STATE, BuildingSackState.DEFAULT);
        boolean newActive = !state.active();

        sackStack.set(ModDataComponentTypes.BUILDING_SACK_STATE, new BuildingSackState(newActive));
        belt.markChanged();
        ContainerItemHelper.syncPlayerScreenHandlers(player);

        float pitch = newActive ? 1.2F : 0.8F;
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 0.7F, pitch);
    }

    public static void onBlockPlaced(ServerPlayerEntity player, Hand hand) {
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return;
        ItemStack sackStack = belt.getAccessories().getStack(0);
        if (!(sackStack.getItem() instanceof BuildingSackItem)) return;

        BuildingSackState state = sackStack.getOrDefault(ModDataComponentTypes.BUILDING_SACK_STATE, BuildingSackState.DEFAULT);
        if (!state.active()) return;

        DefaultedList<ItemStack> storedBlocks = BuildingSackItem.getStoredBlocks(sackStack);
        List<Integer> availableSlots = new ArrayList<>();
        for (int i = 0; i < storedBlocks.size(); i++) {
            ItemStack stack = storedBlocks.get(i);
            if (!stack.isEmpty() && BuildingSackItem.isBlockItem(stack)) {
                availableSlots.add(i);
            }
        }

        if (availableSlots.isEmpty()) return;

        ItemStack held = player.getStackInHand(hand);

        // If hand is empty (placed the last block in stack) or high random chance to swap palette
        boolean shouldSwap = held.isEmpty() || player.getRandom().nextFloat() < SWAP_CHANCE;
        if (!shouldSwap) return;

        int randomSlotIndex = availableSlots.get(player.getRandom().nextInt(availableSlots.size()));
        ItemStack sackBlock = storedBlocks.get(randomSlotIndex);

        if (held.isEmpty()) {
            player.setStackInHand(hand, sackBlock.copy());
            storedBlocks.set(randomSlotIndex, ItemStack.EMPTY);
        } else {
            // Only swap if held item is also a block (part of palette/building)
            if (!BuildingSackItem.isBlockItem(held)) return;

            storedBlocks.set(randomSlotIndex, held.copy());
            player.setStackInHand(hand, sackBlock.copy());
        }

        BuildingSackItem.setStoredBlocks(sackStack, storedBlocks);
        belt.markChanged();
        ContainerItemHelper.syncPlayerScreenHandlers(player);

        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_BUNDLE_REMOVE_ONE, SoundCategory.PLAYERS, 0.4F, 1.4F);
    }
}
