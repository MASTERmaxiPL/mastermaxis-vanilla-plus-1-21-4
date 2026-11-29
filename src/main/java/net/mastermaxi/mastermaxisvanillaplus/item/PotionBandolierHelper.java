package net.mastermaxi.mastermaxisvanillaplus.item;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.mastermaxi.mastermaxisvanillaplus.component.ModDataComponentTypes;
import net.mastermaxi.mastermaxisvanillaplus.component.PotionBandolierState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.MathHelper;

public class PotionBandolierHelper {

    public static void togglePotionHotbar(ServerPlayerEntity player) {
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return;
        ItemStack bandolierStack = belt.getAccessories().getStack(0);
        if (!(bandolierStack.getItem() instanceof PotionBandolierItem bandolierItem)) return;

        PotionBandolierState state = bandolierStack.getOrDefault(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT);

        if (!state.active()) {
            // Activate Potion Hotbar
            DefaultedList<ItemStack> savedHotbar = DefaultedList.ofSize(9, ItemStack.EMPTY);
            for (int i = 0; i < 9; i++) {
                savedHotbar.set(i, player.getInventory().getStack(i).copy());
            }

            int savedNormalSlot = player.getInventory().selectedSlot;
            DefaultedList<ItemStack> potions = PotionBandolierItem.getStoredPotions(bandolierStack);

            for (int i = 0; i < 6; i++) {
                player.getInventory().setStack(i, potions.get(i).copy());
            }
            for (int i = 6; i < 9; i++) {
                player.getInventory().setStack(i, ItemStack.EMPTY);
            }

            int targetSlot = MathHelper.clamp(state.lastPotionSlot(), 0, 5);
            player.getInventory().selectedSlot = targetSlot;

            bandolierStack.set(ModDataComponentTypes.SAVED_HOTBAR, ContainerComponent.fromStacks(savedHotbar));
            bandolierStack.set(ModDataComponentTypes.POTION_BANDOLIER_STATE, new PotionBandolierState(true, targetSlot, savedNormalSlot));
            belt.markChanged();

            player.networkHandler.sendPacket(new UpdateSelectedSlotS2CPacket(targetSlot));
            player.playerScreenHandler.syncState();
            if (player.currentScreenHandler != null) {
                player.currentScreenHandler.syncState();
            }

            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 0.8F, 1.2F);
        } else {
            // Deactivate Potion Hotbar and restore normal hotbar
            deactivatePotionHotbar(player, bandolierStack, belt);
        }
    }

    public static void deactivatePotionHotbar(ServerPlayerEntity player, ItemStack bandolierStack, AccessoriesContainer belt) {
        PotionBandolierState state = bandolierStack.getOrDefault(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT);
        if (!state.active()) return;

        int currentPotionSlot = MathHelper.clamp(player.getInventory().selectedSlot, 0, 5);
        DefaultedList<ItemStack> bandolierPotions = DefaultedList.ofSize(6, ItemStack.EMPTY);

        for (int i = 0; i < 6; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (PotionBandolierItem.isPotion(stack)) {
                bandolierPotions.set(i, stack.copy());
            } else if (!stack.isEmpty()) {
                if (!player.getInventory().insertStack(stack)) {
                    player.dropItem(stack, false);
                }
            }
        }

        for (int i = 6; i < 9; i++) {
            ItemStack extra = player.getInventory().getStack(i);
            if (!extra.isEmpty()) {
                if (!player.getInventory().insertStack(extra)) {
                    player.dropItem(extra, false);
                }
            }
        }

        PotionBandolierItem.setStoredPotions(bandolierStack, bandolierPotions);

        ContainerComponent savedComp = bandolierStack.getOrDefault(ModDataComponentTypes.SAVED_HOTBAR, ContainerComponent.DEFAULT);
        DefaultedList<ItemStack> savedList = DefaultedList.ofSize(9, ItemStack.EMPTY);
        savedComp.copyTo(savedList);

        for (int i = 0; i < 9; i++) {
            player.getInventory().setStack(i, savedList.get(i).copy());
        }

        int normalSlot = MathHelper.clamp(state.savedNormalSlot(), 0, 8);
        player.getInventory().selectedSlot = normalSlot;

        bandolierStack.remove(ModDataComponentTypes.SAVED_HOTBAR);
        bandolierStack.set(ModDataComponentTypes.POTION_BANDOLIER_STATE, new PotionBandolierState(false, currentPotionSlot, normalSlot));
        if (belt != null) {
            belt.markChanged();
        }

        player.networkHandler.sendPacket(new UpdateSelectedSlotS2CPacket(normalSlot));
        player.playerScreenHandler.syncState();
        if (player.currentScreenHandler != null) {
            player.currentScreenHandler.syncState();
        }

        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 0.8F, 1.0F);
    }

    public static void ensureNormalHotbar(ServerPlayerEntity player, ItemStack bandolierStack) {
        if (bandolierStack.isEmpty() || !(bandolierStack.getItem() instanceof PotionBandolierItem)) return;
        PotionBandolierState state = bandolierStack.getOrDefault(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT);
        if (state.active()) {
            AccessoriesCapability cap = AccessoriesCapability.get(player);
            AccessoriesContainer belt = cap != null ? cap.getContainers().get("belt") : null;
            deactivatePotionHotbar(player, bandolierStack, belt);
        }
    }

    public static void handleUnequip(ServerPlayerEntity player, ItemStack bandolierStack) {
        if (bandolierStack.isEmpty() || !(bandolierStack.getItem() instanceof PotionBandolierItem bandolierItem)) return;

        PotionBandolierState state = bandolierStack.getOrDefault(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT);
        if (state.active()) {
            for (int i = 0; i < 6; i++) {
                ItemStack stack = player.getInventory().getStack(i);
                if (PotionBandolierItem.isPotion(stack)) {
                    player.dropItem(stack.copy(), true, false);
                    player.getInventory().setStack(i, ItemStack.EMPTY);
                }
            }

            ContainerComponent savedComp = bandolierStack.getOrDefault(ModDataComponentTypes.SAVED_HOTBAR, ContainerComponent.DEFAULT);
            DefaultedList<ItemStack> savedList = DefaultedList.ofSize(9, ItemStack.EMPTY);
            savedComp.copyTo(savedList);

            for (int i = 0; i < 9; i++) {
                player.getInventory().setStack(i, savedList.get(i).copy());
            }

            int normalSlot = MathHelper.clamp(state.savedNormalSlot(), 0, 8);
            player.getInventory().selectedSlot = normalSlot;
            player.networkHandler.sendPacket(new UpdateSelectedSlotS2CPacket(normalSlot));
            player.playerScreenHandler.syncState();

            bandolierStack.remove(ModDataComponentTypes.SAVED_HOTBAR);
            bandolierStack.set(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT);
        }

        bandolierItem.dropStoredPotions(player.getWorld(), player, bandolierStack);
        bandolierStack.remove(DataComponentTypes.CONTAINER);
    }
}
