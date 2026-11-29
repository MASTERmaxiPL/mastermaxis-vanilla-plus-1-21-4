package net.mastermaxi.mastermaxisvanillaplus.item;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.AccessoryRegistry;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public class ToolPouchItem extends Item implements Accessory {

    public static final int SLOTS = 6;

    public ToolPouchItem(Settings settings) {
        super(settings.maxCount(1));
        AccessoryRegistry.register(this, this);
    }

    public static boolean isTool(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        if (stack.contains(DataComponentTypes.TOOL)
                || item instanceof MiningToolItem
                || item instanceof SwordItem
                || item instanceof ShearsItem
                || item instanceof FishingRodItem
                || item instanceof FlintAndSteelItem
                || item instanceof BrushItem
                || item instanceof MaceItem
                || item instanceof TridentItem
                || item instanceof BowItem
                || item instanceof CrossbowItem) {
            return true;
        }
        return stack.isIn(ItemTags.PICKAXES)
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
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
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
                        SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
                if (player instanceof ServerPlayerEntity serverPlayer) {
                    serverPlayer.playerScreenHandler.syncState();
                    serverPlayer.currentScreenHandler.syncState();
                }
            }
            return ActionResult.SUCCESS.withNewHandStack(ItemStack.EMPTY);
        } else {
            ItemStack old = current.copy();
            belt.getAccessories().setStack(0, held.copy());
            belt.markChanged();
            if (!world.isClient) {
                if (old.getItem() instanceof ToolPouchItem oldToolPouch) {
                    oldToolPouch.dropStoredTools(world, player, old);
                } else if (old.getItem() instanceof PotionBandolierItem oldBandolier) {
                    oldBandolier.dropStoredPotions(world, player, old);
                } else if (old.getItem() instanceof BuildingSackItem oldSack) {
                    oldSack.dropStoredBlocks(world, player, old);
                }
                player.setStackInHand(hand, old);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
                if (player instanceof ServerPlayerEntity serverPlayer) {
                    serverPlayer.playerScreenHandler.syncState();
                    serverPlayer.currentScreenHandler.syncState();
                }
                return ActionResult.SUCCESS.withNewHandStack(old);
            } else {
                old.remove(DataComponentTypes.CONTAINER);
                player.setStackInHand(hand, old);
                return ActionResult.SUCCESS.withNewHandStack(old);
            }
        }
    }

    @Override
    public void onUnequip(ItemStack stack, SlotReference reference) {
        if (!reference.entity().getWorld().isClient && reference.entity() instanceof ServerPlayerEntity player) {
            if ("belt".equals(reference.slotName())) {
                dropStoredTools(player.getWorld(), player, stack);
                stack.remove(DataComponentTypes.CONTAINER);
            }
        }
    }

    public static DefaultedList<ItemStack> getStoredTools(ItemStack stack) {
        DefaultedList<ItemStack> list = DefaultedList.ofSize(SLOTS, ItemStack.EMPTY);
        ContainerComponent component = stack.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
        component.copyTo(list);
        return list;
    }

    public static void setStoredTools(ItemStack stack, DefaultedList<ItemStack> tools) {
        boolean hasAny = false;
        for (ItemStack tool : tools) {
            if (!tool.isEmpty()) {
                hasAny = true;
                break;
            }
        }
        if (hasAny) {
            stack.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(tools));
        } else {
            stack.remove(DataComponentTypes.CONTAINER);
        }
    }

    public void dropStoredTools(World world, PlayerEntity player, ItemStack toolPouchStack) {
        dropStoredTools(world, player, player != null ? player.getX() : 0.0, player != null ? player.getY() : 0.0, player != null ? player.getZ() : 0.0, toolPouchStack);
    }

    public void dropStoredTools(World world, PlayerEntity player, double x, double y, double z, ItemStack toolPouchStack) {
        if (world.isClient) return;

        DefaultedList<ItemStack> tools = getStoredTools(toolPouchStack);
        for (ItemStack tool : tools) {
            if (!tool.isEmpty()) {
                ItemStack drop = tool.copy();
                tool.setCount(0);
                if (player != null) {
                    player.dropItem(drop, true, false);
                } else {
                    ItemScatterer.spawn(world, x, y, z, drop);
                }
            }
        }
        toolPouchStack.remove(DataComponentTypes.CONTAINER);
    }

    @Override
    public boolean canBeNested() {
        return false;
    }
}
