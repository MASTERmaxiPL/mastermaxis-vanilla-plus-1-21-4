package net.mastermaxi.mastermaxisvanillaplus.item;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.AccessoryRegistry;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public class PotionBandolierItem extends Item implements Accessory {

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
                        SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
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
                if (old.getItem() instanceof PotionBandolierItem oldBandolier) {
                    oldBandolier.dropStoredPotions(world, player, old);
                } else if (old.getItem() instanceof ToolPouchItem oldToolPouch) {
                    oldToolPouch.dropStoredTools(world, player, old);
                } else if (old.getItem() instanceof BuildingSackItem oldSack) {
                    oldSack.dropStoredBlocks(world, player, old);
                }
                player.setStackInHand(hand, old);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 1.0F, 1.0F);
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
                PotionBandolierHelper.handleUnequip(player, stack);
            }
        }
    }

    public static DefaultedList<ItemStack> getStoredPotions(ItemStack stack) {
        DefaultedList<ItemStack> list = DefaultedList.ofSize(SLOTS, ItemStack.EMPTY);
        ContainerComponent component = stack.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
        component.copyTo(list);
        return list;
    }

    public static void setStoredPotions(ItemStack stack, DefaultedList<ItemStack> potions) {
        boolean hasAny = false;
        for (ItemStack potion : potions) {
            if (!potion.isEmpty()) {
                hasAny = true;
                break;
            }
        }
        if (hasAny) {
            stack.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(potions));
        } else {
            stack.remove(DataComponentTypes.CONTAINER);
        }
    }

    public void dropStoredPotions(World world, PlayerEntity player, ItemStack bandolierStack) {
        dropStoredPotions(world, player, player != null ? player.getX() : 0.0, player != null ? player.getY() : 0.0, player != null ? player.getZ() : 0.0, bandolierStack);
    }

    public void dropStoredPotions(World world, PlayerEntity player, double x, double y, double z, ItemStack bandolierStack) {
        if (world.isClient) return;

        DefaultedList<ItemStack> potions = getStoredPotions(bandolierStack);
        for (ItemStack potion : potions) {
            if (!potion.isEmpty()) {
                ItemStack drop = potion.copy();
                potion.setCount(0);
                if (player != null) {
                    player.dropItem(drop, true, false);
                } else {
                    ItemScatterer.spawn(world, x, y, z, drop);
                }
            }
        }
        bandolierStack.remove(DataComponentTypes.CONTAINER);
    }

    @Override
    public boolean canBeNested() {
        return false;
    }
}
