package net.mastermaxi.mastermaxisvanillaplus.item;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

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

    public static void clearStoredStacks(ItemStack stack) {
        stack.remove(DataComponentTypes.CONTAINER);
    }

    public static void dropStoredStacks(World world, PlayerEntity player, double x, double y, double z, ItemStack stack, int size) {
        if (world.isClient) return;

        DefaultedList<ItemStack> items = getStoredStacks(stack, size);
        for (ItemStack item : items) {
            if (!item.isEmpty()) {
                ItemStack drop = item.copy();
                item.setCount(0);
                if (player != null) {
                    player.dropItem(drop, true, false);
                } else {
                    ItemScatterer.spawn(world, x, y, z, drop);
                }
            }
        }
        clearStoredStacks(stack);
    }

    public static void syncPlayerScreenHandlers(ServerPlayerEntity player) {
        player.playerScreenHandler.syncState();
        if (player.currentScreenHandler != null && player.currentScreenHandler != player.playerScreenHandler) {
            player.currentScreenHandler.syncState();
        }
    }

    public static ActionResult equipOrSwapBeltItem(World world, PlayerEntity player, Hand hand, SoundEvent equipSound) {
        ItemStack held = player.getStackInHand(hand);
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability == null) return ActionResult.PASS;

        AccessoriesContainer belt = capability.getContainers().get("belt");
        if (belt == null) return ActionResult.PASS;

        ItemStack current = belt.getAccessories().getStack(0);

        if (current.isEmpty()) {
            player.setStackInHand(hand, ItemStack.EMPTY);
            belt.getAccessories().setStack(0, held.copy());
            belt.markChanged();
            if (!world.isClient) {
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        equipSound, SoundCategory.PLAYERS, 1.0F, 1.0F);
                if (player instanceof ServerPlayerEntity serverPlayer) {
                    syncPlayerScreenHandlers(serverPlayer);
                }
            }
            return ActionResult.SUCCESS.withNewHandStack(ItemStack.EMPTY);
        } else {
            ItemStack old = current.copy();
            belt.getAccessories().setStack(0, held.copy());
            belt.markChanged();
            if (!world.isClient) {
                if (old.getItem() instanceof PotionBandolierItem && player instanceof ServerPlayerEntity serverPlayer) {
                    PotionBandolierHelper.handleUnequip(serverPlayer, old);
                } else if (old.getItem() instanceof BeltStorageItem oldBeltItem) {
                    oldBeltItem.dropStoredItems(world, player, old);
                }
                if (old.getItem() instanceof BeltStorageItem
                        && belt.getAccessories() instanceof io.wispforest.accessories.impl.ExpandedSimpleContainer esc) {
                    esc.setPreviousItem(0, ItemStack.EMPTY);
                }
                player.setStackInHand(hand, old);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        equipSound, SoundCategory.PLAYERS, 1.0F, 1.0F);
                if (player instanceof ServerPlayerEntity serverPlayer) {
                    syncPlayerScreenHandlers(serverPlayer);
                }
            } else {
                clearStoredStacks(old);
                player.setStackInHand(hand, old);
            }
            return ActionResult.SUCCESS.withNewHandStack(old);
        }
    }
}
