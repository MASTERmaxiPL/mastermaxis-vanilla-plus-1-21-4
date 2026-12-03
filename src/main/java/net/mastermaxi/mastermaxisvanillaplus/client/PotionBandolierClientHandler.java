package net.mastermaxi.mastermaxisvanillaplus.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.mastermaxi.mastermaxisvanillaplus.component.ModDataComponentTypes;
import net.mastermaxi.mastermaxisvanillaplus.component.PotionBandolierState;
import net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem;
import net.mastermaxi.mastermaxisvanillaplus.network.SelectPotionBandolierSlotC2SPayload;
import net.mastermaxi.mastermaxisvanillaplus.network.TogglePotionBandolierC2SPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

public class PotionBandolierClientHandler {

    private static boolean overlayActive = false;
    private static int selectedIndex = 0;
    private static boolean hasLocalSelection = false;

    public static boolean isActiveForPlayer(PlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (player == client.player) {
            return isBandolierActive();
        }
        ItemStack bandolier = PotionBandolierItem.getEquippedBandolier(player);
        if (bandolier.isEmpty()) return false;
        return bandolier.getOrDefault(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT).active();
    }

    public static boolean isBandolierActive() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            reset();
            return false;
        }

        ItemStack bandolier = PotionBandolierItem.getEquippedBandolier(client.player);
        if (bandolier.isEmpty()) {
            reset();
            return false;
        }

        return overlayActive;
    }

    public static boolean isOverlayActive() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.currentScreen == null && isBandolierActive();
    }

    public static void toggleOverlay() {
        if (overlayActive) {
            closeOverlay();
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        ItemStack bandolier = PotionBandolierItem.getEquippedBandolier(client.player);
        if (bandolier.isEmpty()) return;

        if (!hasLocalSelection) {
            PotionBandolierState state = bandolier.getOrDefault(ModDataComponentTypes.POTION_BANDOLIER_STATE, PotionBandolierState.DEFAULT);
            selectedIndex = MathHelper.clamp(state.lastPotionSlot(), 0, PotionBandolierItem.SLOTS - 1);
            hasLocalSelection = true;
        }

        overlayActive = true;
        if (client.getNetworkHandler() != null) {
            ClientPlayNetworking.send(new TogglePotionBandolierC2SPayload(true, selectedIndex));
        }
    }

    public static void onMouseScroll(double vertical) {
        if (vertical > 0) {
            setSelectedIndex((selectedIndex - 1 + PotionBandolierItem.SLOTS) % PotionBandolierItem.SLOTS);
        } else if (vertical < 0) {
            setSelectedIndex((selectedIndex + 1) % PotionBandolierItem.SLOTS);
        }
    }

    public static void setSelectedIndex(int index) {
        if (index < 0 || index >= PotionBandolierItem.SLOTS) return;
        selectedIndex = index;
        hasLocalSelection = true;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.isUsingItem() && client.interactionManager != null) {
            client.interactionManager.stopUsingItem(client.player);
        }
        if (client.getNetworkHandler() != null) {
            ClientPlayNetworking.send(new SelectPotionBandolierSlotC2SPayload(selectedIndex));
        }
    }

    public static int getSelectedIndex() {
        return selectedIndex;
    }

    public static void closeOverlay() {
        if (overlayActive) {
            overlayActive = false;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null && client.player.isUsingItem() && client.interactionManager != null) {
                client.interactionManager.stopUsingItem(client.player);
            }
            if (client.getNetworkHandler() != null) {
                ClientPlayNetworking.send(new TogglePotionBandolierC2SPayload(false, selectedIndex));
            }
        }
    }

    public static void reset() {
        overlayActive = false;
        selectedIndex = 0;
        hasLocalSelection = false;
    }
}
