package net.mastermaxi.mastermaxisvanillaplus.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem;
import net.mastermaxi.mastermaxisvanillaplus.network.SwapToolPouchC2SPayload;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;

public class ToolPouchClientHandler {

    private static boolean overlayActive = false;
    private static int selectedIndex = 0;

    public static boolean isOverlayActive() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.currentScreen != null) {
            overlayActive = false;
            return false;
        }

        ItemStack toolPouch = ToolPouchItem.getEquippedToolPouch(client.player);
        if (toolPouch.isEmpty()) {
            overlayActive = false;
            return false;
        }

        ItemStack held = client.player.getMainHandStack();
        if (!held.isEmpty() && !ToolPouchItem.isTool(held)) {
            overlayActive = false;
            return false;
        }

        return overlayActive;
    }

    public static void toggleOverlay() {
        if (overlayActive) {
            closeOverlay();
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        ItemStack toolPouch = ToolPouchItem.getEquippedToolPouch(client.player);
        if (toolPouch.isEmpty()) return;

        ItemStack held = client.player.getMainHandStack();
        if (!held.isEmpty() && !ToolPouchItem.isTool(held)) return;

        overlayActive = true;
        selectedIndex = 0;
    }

    public static void onMouseScroll(double vertical) {
        if (vertical > 0) {
            selectedIndex = (selectedIndex - 1 + ToolPouchItem.SLOTS) % ToolPouchItem.SLOTS;
        } else if (vertical < 0) {
            selectedIndex = (selectedIndex + 1) % ToolPouchItem.SLOTS;
        }
    }

    public static void setSelectedIndex(int index) {
        if (index >= 0 && index < ToolPouchItem.SLOTS) {
            selectedIndex = index;
        }
    }

    public static int getSelectedIndex() {
        return selectedIndex;
    }

    public static void confirmSelection() {
        if (!isOverlayActive()) return;

        ClientPlayNetworking.send(new SwapToolPouchC2SPayload(selectedIndex));
        closeOverlay();
    }

    public static void closeOverlay() {
        overlayActive = false;
    }
}
