package net.mastermaxi.mastermaxisvanillaplus.item;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.AccessoryRegistry;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public class BuildingSackItem extends Item implements Accessory, BeltStorageItem {

    public static final int SLOTS = 6;

    public BuildingSackItem(Settings settings) {
        super(settings.maxCount(1));
        AccessoryRegistry.register(this, this);
    }

    public static boolean isBlockItem(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem;
    }

    public static ItemStack getEquippedBuildingSack(PlayerEntity player) {
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return ItemStack.EMPTY;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return ItemStack.EMPTY;
        ItemStack stack = belt.getAccessories().getStack(0);
        return stack.getItem() instanceof BuildingSackItem ? stack : ItemStack.EMPTY;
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
                dropStoredBlocks(player.getWorld(), player, stack);
            }
        }
    }

    public static DefaultedList<ItemStack> getStoredBlocks(ItemStack stack) {
        return ContainerItemHelper.getStoredStacks(stack, SLOTS);
    }

    public static void setStoredBlocks(ItemStack stack, DefaultedList<ItemStack> blocks) {
        ContainerItemHelper.setStoredStacks(stack, blocks);
    }

    @Override
    public void dropStoredItems(World world, PlayerEntity player, ItemStack stack) {
        dropStoredBlocks(world, player, stack);
    }

    public void dropStoredBlocks(World world, PlayerEntity player, ItemStack sackStack) {
        dropStoredBlocks(world, player, player != null ? player.getX() : 0.0, player != null ? player.getY() : 0.0, player != null ? player.getZ() : 0.0, sackStack);
    }

    public void dropStoredBlocks(World world, PlayerEntity player, double x, double y, double z, ItemStack sackStack) {
        sackStack.set(net.mastermaxi.mastermaxisvanillaplus.component.ModDataComponentTypes.BUILDING_SACK_STATE,
                net.mastermaxi.mastermaxisvanillaplus.component.BuildingSackState.DEFAULT);
        ContainerItemHelper.dropStoredStacks(world, player, x, y, z, sackStack, SLOTS);
    }

    @Override
    public boolean canBeNested() {
        return false;
    }
}
