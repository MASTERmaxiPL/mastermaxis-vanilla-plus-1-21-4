package net.mastermaxi.mastermaxisvanillaplus.item;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.mastermaxi.mastermaxisvanillaplus.component.ModDataComponentTypes;
import net.mastermaxi.mastermaxisvanillaplus.component.PotionBandolierState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

import java.util.function.Predicate;
import java.util.function.ToIntFunction;

public class PotionBandolierHelper {

    public static Predicate<PlayerEntity> clientActiveProvider;
    public static ToIntFunction<PlayerEntity> clientSlotProvider;

    public static boolean isBandolierActive(PlayerEntity player) {
        if (player == null) return false;
        if (player.getWorld().isClient && clientActiveProvider != null) {
            return clientActiveProvider.test(player);
        }
        ItemStack bandolierStack = PotionBandolierItem.getEquippedBandolier(player);
        if (bandolierStack.isEmpty()) return false;
        return bandolierStack.getOrDefault(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT).active();
    }

    public static int getSelectedBandolierSlot(PlayerEntity player, ItemStack bandolierStack) {
        if (player != null && player.getWorld().isClient && clientSlotProvider != null) {
            return MathHelper.clamp(clientSlotProvider.applyAsInt(player), 0, PotionBandolierItem.SLOTS - 1);
        }
        PotionBandolierState state = bandolierStack.getOrDefault(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT);
        return MathHelper.clamp(state.lastPotionSlot(), 0, PotionBandolierItem.SLOTS - 1);
    }

    public static void setBandolierActive(ServerPlayerEntity player, boolean active, int slotIndex) {
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return;
        ItemStack bandolierStack = belt.getAccessories().getStack(0);
        if (!(bandolierStack.getItem() instanceof PotionBandolierItem)) return;

        int clampedSlot = MathHelper.clamp(slotIndex, 0, PotionBandolierItem.SLOTS - 1);
        PotionBandolierState prevState = bandolierStack.getOrDefault(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT);

        if (prevState.active() && !active && player.isUsingItem()) {
            player.stopUsingItem();
        }

        bandolierStack.remove(ModDataComponentTypes.SAVED_HOTBAR);
        bandolierStack.set(ModDataComponentTypes.POTION_BANDOLIER_STATE, new PotionBandolierState(active, clampedSlot, 0));
        belt.markChanged();
        ContainerItemHelper.syncPlayerScreenHandlers(player);

        if (prevState.active() != active) {
            player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 0.7F, active ? 1.2F : 0.9F);
        }
    }

    public static void saveSelectedSlot(ServerPlayerEntity player, int slotIndex) {
        int clamped = MathHelper.clamp(slotIndex, 0, PotionBandolierItem.SLOTS - 1);
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return;
        ItemStack bandolierStack = belt.getAccessories().getStack(0);
        if (!(bandolierStack.getItem() instanceof PotionBandolierItem)) return;

        PotionBandolierState state = bandolierStack.getOrDefault(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT);
        if (state.lastPotionSlot() != clamped && player.isUsingItem()) {
            player.stopUsingItem();
        }

        bandolierStack.remove(ModDataComponentTypes.SAVED_HOTBAR);
        bandolierStack.set(ModDataComponentTypes.POTION_BANDOLIER_STATE, new PotionBandolierState(state.active(), clamped, 0));
        belt.markChanged();
        ContainerItemHelper.syncPlayerScreenHandlers(player);
    }

    public static void handleUnequip(ServerPlayerEntity player, ItemStack bandolierStack) {
        if (bandolierStack.isEmpty() || !(bandolierStack.getItem() instanceof PotionBandolierItem bandolierItem)) return;

        if (player.isUsingItem()) {
            player.stopUsingItem();
        }
        bandolierItem.dropStoredPotions(player.getWorld(), player, bandolierStack);
    }
}
