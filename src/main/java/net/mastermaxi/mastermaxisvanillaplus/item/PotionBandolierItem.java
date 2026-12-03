package net.mastermaxi.mastermaxisvanillaplus.item;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.AccessoryRegistry;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public class PotionBandolierItem extends Item implements Accessory, BeltStorageItem {

    public static final int SLOTS = 6;
    public static final int MAX_POTION_STACK = 3;

    public PotionBandolierItem(Settings settings) {
        super(settings.maxCount(1));
        AccessoryRegistry.register(this, this);
    }

    public static boolean isPotion(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof PotionItem;
    }

    public static ItemStack getEquippedBandolier(PlayerEntity player) {
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return ItemStack.EMPTY;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return ItemStack.EMPTY;
        ItemStack stack = belt.getAccessories().getStack(0);
        return stack.getItem() instanceof PotionBandolierItem ? stack : ItemStack.EMPTY;
    }

    @Override
    public boolean canEquipFromUse(ItemStack stack) {
        return false;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value();
    }

    @Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
        return ContainerItemHelper.equipOrSwapBeltItem(world, player, hand, getEquipSound());
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference reference) {
        if (!reference.entity().getWorld().isClient && reference.entity() instanceof ServerPlayerEntity player) {
            if ("belt".equals(reference.slotName())) {
                PotionBandolierHelper.handleUnequip(player, stack);
            }
        }
    }

    public static DefaultedList<ItemStack> getStoredPotions(ItemStack stack) {
        return ContainerItemHelper.getStoredStacks(stack, SLOTS);
    }

    public static void setStoredPotions(ItemStack stack, DefaultedList<ItemStack> potions) {
        ContainerItemHelper.setStoredStacks(stack, potions);
    }

    @Override
    public void dropStoredItems(World world, PlayerEntity player, ItemStack stack) {
        dropStoredPotions(world, player, stack);
    }

    public void dropStoredPotions(World world, PlayerEntity player, ItemStack bandolierStack) {
        dropStoredPotions(world, player, player != null ? player.getX() : 0.0, player != null ? player.getY() : 0.0, player != null ? player.getZ() : 0.0, bandolierStack);
    }

    public void dropStoredPotions(World world, PlayerEntity player, double x, double y, double z, ItemStack bandolierStack) {
        bandolierStack.remove(net.mastermaxi.mastermaxisvanillaplus.component.ModDataComponentTypes.SAVED_HOTBAR);
        bandolierStack.set(net.mastermaxi.mastermaxisvanillaplus.component.ModDataComponentTypes.POTION_BANDOLIER_STATE,
                net.mastermaxi.mastermaxisvanillaplus.component.PotionBandolierState.DEFAULT);
        ContainerItemHelper.dropStoredStacks(world, player, x, y, z, bandolierStack, SLOTS);
    }

    @Override
    public boolean canBeNested() {
        return false;
    }
}
