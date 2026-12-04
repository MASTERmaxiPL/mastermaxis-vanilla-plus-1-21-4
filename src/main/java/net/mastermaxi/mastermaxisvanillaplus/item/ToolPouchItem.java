package net.mastermaxi.mastermaxisvanillaplus.item;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.AccessoryRegistry;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.BrushItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public class ToolPouchItem extends Item implements Accessory, BeltStorageItem {

    public static final int SLOTS = 4;

    public ToolPouchItem(Settings settings) {
        super(settings.maxCount(1));
        AccessoryRegistry.register(this, this);
    }

    public static boolean isTool(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return stack.contains(DataComponentTypes.TOOL)
                || item instanceof MiningToolItem
                || item instanceof SwordItem
                || item instanceof ShearsItem
                || item instanceof FishingRodItem
                || item instanceof FlintAndSteelItem
                || item instanceof BrushItem
                || item instanceof MaceItem
                || item instanceof TridentItem
                || item instanceof BowItem
                || item instanceof CrossbowItem
                || stack.isIn(ItemTags.PICKAXES)
                || stack.isIn(ItemTags.AXES)
                || stack.isIn(ItemTags.SHOVELS)
                || stack.isIn(ItemTags.HOES)
                || stack.isIn(ItemTags.SWORDS);
    }

    public static ItemStack getEquippedToolPouch(PlayerEntity player) {
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap == null) return ItemStack.EMPTY;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return ItemStack.EMPTY;
        ItemStack stack = belt.getAccessories().getStack(0);
        return stack.getItem() instanceof ToolPouchItem ? stack : ItemStack.EMPTY;
    }

    @Override
    public boolean canEquipFromUse(ItemStack stack) {
        return false;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ITEM_ARMOR_EQUIP_IRON.value();
    }

    @Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
        return ContainerItemHelper.equipOrSwapBeltItem(world, player, hand, getEquipSound());
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference reference) {
        if (!reference.entity().getWorld().isClient && reference.entity() instanceof ServerPlayerEntity player) {
            if ("belt".equals(reference.slotName())) {
                dropStoredTools(player.getWorld(), player, stack);
            }
        }
    }

    public static DefaultedList<ItemStack> getStoredTools(ItemStack stack) {
        return ContainerItemHelper.getStoredStacks(stack, SLOTS);
    }

    public static void setStoredTools(ItemStack stack, DefaultedList<ItemStack> tools) {
        ContainerItemHelper.setStoredStacks(stack, tools);
    }

    @Override
    public void dropStoredItems(World world, PlayerEntity player, ItemStack stack) {
        dropStoredTools(world, player, stack);
    }

    public void dropStoredTools(World world, PlayerEntity player, ItemStack toolPouchStack) {
        dropStoredTools(world, player, player != null ? player.getX() : 0.0, player != null ? player.getY() : 0.0, player != null ? player.getZ() : 0.0, toolPouchStack);
    }

    public void dropStoredTools(World world, PlayerEntity player, double x, double y, double z, ItemStack toolPouchStack) {
        ContainerItemHelper.dropStoredStacks(world, player, x, y, z, toolPouchStack, SLOTS);
    }

    @Override
    public boolean canBeNested() {
        return false;
    }
}
