package net.mastermaxi.mastermaxisvanillaplus.mixin;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.mastermaxi.mastermaxisvanillaplus.item.ContainerItemHelper;
import net.mastermaxi.mastermaxisvanillaplus.item.ItemInit;
import net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierHelper;
import net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem;
import net.mastermaxi.mastermaxisvanillaplus.item.PrismarineArrowRestItem;
import net.mastermaxi.mastermaxisvanillaplus.item.PyrotechnicTubeItem;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@SuppressWarnings({"unused", "ConstantConditions"})
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Unique
    private ItemStack mastermaxisvanillaplus$bandolierHeldStack = ItemStack.EMPTY;
    @Unique
    private ItemStack mastermaxisvanillaplus$bandolierHeldSnapshot = ItemStack.EMPTY;
    @Unique
    private int mastermaxisvanillaplus$bandolierHeldSlot = -1;
    @Unique
    private boolean mastermaxisvanillaplus$bandolierHeldActive = false;
    @Unique
    private boolean mastermaxisvanillaplus$accessingBandolier = false;

    @Unique
    private boolean mastermaxisvanillaplus$isBandolierAccessBlocked() {
        if (this.mastermaxisvanillaplus$accessingBandolier) return true;
        this.mastermaxisvanillaplus$accessingBandolier = true;
        return false;
    }

    @Unique
    private void mastermaxisvanillaplus$exitBandolier() {
        this.mastermaxisvanillaplus$accessingBandolier = false;
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void syncActivePotionBandolierSlot(CallbackInfo ci) {
        if (this.mastermaxisvanillaplus$isBandolierAccessBlocked()) return;
        try {
            PlayerEntity self = (PlayerEntity) (Object) this;
            if (PotionBandolierHelper.isBandolierActive(self)) {
                ItemStack bandolierStack = PotionBandolierItem.getEquippedBandolier(self);
                if (bandolierStack.isEmpty()) {
                    mastermaxisvanillaplus$clearBandolierCache();
                    return;
                }

                int activeSlot = PotionBandolierHelper.getSelectedBandolierSlot(self, bandolierStack);
                if (!self.getWorld().isClient
                        && this.mastermaxisvanillaplus$bandolierHeldActive
                        && this.mastermaxisvanillaplus$bandolierHeldSlot == activeSlot
                        && !ItemStack.areEqual(this.mastermaxisvanillaplus$bandolierHeldStack, this.mastermaxisvanillaplus$bandolierHeldSnapshot)) {
                    mastermaxisvanillaplus$flushBandolierHeldToSlot(self);
                }

                mastermaxisvanillaplus$refreshBandolierHeld(self, bandolierStack, activeSlot);
            } else if (this.mastermaxisvanillaplus$bandolierHeldActive) {
                if (!self.getWorld().isClient) {
                    mastermaxisvanillaplus$flushBandolierHeldToSlot(self);
                }
                mastermaxisvanillaplus$clearBandolierCache();
            }
        } finally {
            this.mastermaxisvanillaplus$exitBandolier();
        }
    }

    @Inject(method = "getEquippedStack(Lnet/minecraft/entity/EquipmentSlot;)Lnet/minecraft/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private void getBandolierMainHandStack(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
        if (slot != EquipmentSlot.MAINHAND || this.mastermaxisvanillaplus$isBandolierAccessBlocked()) return;

        try {
            PlayerEntity self = (PlayerEntity) (Object) this;
            if (PotionBandolierHelper.isBandolierActive(self)) {
                ItemStack bandolierStack = PotionBandolierItem.getEquippedBandolier(self);
                if (!bandolierStack.isEmpty()) {
                    int activeSlot = PotionBandolierHelper.getSelectedBandolierSlot(self, bandolierStack);
                    mastermaxisvanillaplus$refreshBandolierHeld(self, bandolierStack, activeSlot);
                    cir.setReturnValue(this.mastermaxisvanillaplus$bandolierHeldStack);
                }
            }
        } finally {
            this.mastermaxisvanillaplus$exitBandolier();
        }
    }

    @Inject(method = "equipStack(Lnet/minecraft/entity/EquipmentSlot;Lnet/minecraft/item/ItemStack;)V", at = @At("HEAD"), cancellable = true)
    private void equipBandolierMainHandStack(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
        if (slot != EquipmentSlot.MAINHAND || this.mastermaxisvanillaplus$isBandolierAccessBlocked()) return;

        try {
            PlayerEntity self = (PlayerEntity) (Object) this;
            if (PotionBandolierHelper.isBandolierActive(self)) {
                ItemStack bandolierStack = PotionBandolierItem.getEquippedBandolier(self);
                if (!bandolierStack.isEmpty()) {
                    ci.cancel();

                    int activeSlot = PotionBandolierHelper.getSelectedBandolierSlot(self, bandolierStack);
                    if (stack.isEmpty() || PotionBandolierItem.isPotion(stack)) {
                        this.mastermaxisvanillaplus$bandolierHeldStack = stack;
                        this.mastermaxisvanillaplus$bandolierHeldSnapshot = stack.copy();
                        this.mastermaxisvanillaplus$bandolierHeldSlot = activeSlot;
                        this.mastermaxisvanillaplus$bandolierHeldActive = true;

                        if (!self.getWorld().isClient) {
                            mastermaxisvanillaplus$saveBandolierSlot(self, activeSlot, stack.copy());
                        }
                    } else {
                        this.mastermaxisvanillaplus$bandolierHeldStack = ItemStack.EMPTY;
                        this.mastermaxisvanillaplus$bandolierHeldSnapshot = ItemStack.EMPTY;
                        this.mastermaxisvanillaplus$bandolierHeldSlot = activeSlot;
                        this.mastermaxisvanillaplus$bandolierHeldActive = true;

                        if (!self.getWorld().isClient) {
                            mastermaxisvanillaplus$saveBandolierSlot(self, activeSlot, ItemStack.EMPTY);
                            if (!self.getInventory().insertStack(stack)) {
                                self.dropItem(stack, false);
                            }
                        }
                    }
                }
            }
        } finally {
            this.mastermaxisvanillaplus$exitBandolier();
        }
    }

    @Unique
    private void mastermaxisvanillaplus$refreshBandolierHeld(PlayerEntity self, ItemStack bandolierStack, int activeSlot) {
        DefaultedList<ItemStack> stored = PotionBandolierItem.getStoredPotions(bandolierStack);
        ItemStack actual = stored.get(activeSlot);

        if (!this.mastermaxisvanillaplus$bandolierHeldActive || this.mastermaxisvanillaplus$bandolierHeldSlot != activeSlot) {
            if (!self.getWorld().isClient && this.mastermaxisvanillaplus$bandolierHeldActive) {
                mastermaxisvanillaplus$flushBandolierHeldToSlot(self);
            }
            this.mastermaxisvanillaplus$bandolierHeldStack = actual.copy();
            this.mastermaxisvanillaplus$bandolierHeldSnapshot = actual.copy();
            this.mastermaxisvanillaplus$bandolierHeldSlot = activeSlot;
            this.mastermaxisvanillaplus$bandolierHeldActive = true;
        } else if (!self.isUsingItem() && !ItemStack.areEqual(actual, this.mastermaxisvanillaplus$bandolierHeldSnapshot)) {
            this.mastermaxisvanillaplus$bandolierHeldStack = actual.copy();
            this.mastermaxisvanillaplus$bandolierHeldSnapshot = actual.copy();
        }
    }

    @Unique
    private void mastermaxisvanillaplus$flushBandolierHeldToSlot(PlayerEntity self) {
        int slot = this.mastermaxisvanillaplus$bandolierHeldSlot;
        if (slot < 0 || slot >= PotionBandolierItem.SLOTS) return;
        if (ItemStack.areEqual(this.mastermaxisvanillaplus$bandolierHeldStack, this.mastermaxisvanillaplus$bandolierHeldSnapshot)) return;

        ItemStack held = this.mastermaxisvanillaplus$bandolierHeldStack;
        if (held.isEmpty() || PotionBandolierItem.isPotion(held)) {
            mastermaxisvanillaplus$saveBandolierSlot(self, slot, held.copy());
            this.mastermaxisvanillaplus$bandolierHeldSnapshot = held.copy();
        } else {
            mastermaxisvanillaplus$saveBandolierSlot(self, slot, ItemStack.EMPTY);
            if (!self.getInventory().insertStack(held.copy())) {
                self.dropItem(held.copy(), false);
            }
            this.mastermaxisvanillaplus$bandolierHeldStack = ItemStack.EMPTY;
            this.mastermaxisvanillaplus$bandolierHeldSnapshot = ItemStack.EMPTY;
        }
    }

    @Unique
    private void mastermaxisvanillaplus$saveBandolierSlot(PlayerEntity self, int slot, ItemStack newStack) {
        if (slot < 0 || slot >= PotionBandolierItem.SLOTS) return;
        AccessoriesCapability cap = AccessoriesCapability.get(self);
        if (cap == null) return;
        AccessoriesContainer belt = cap.getContainers().get("belt");
        if (belt == null) return;
        ItemStack bandolierStack = belt.getAccessories().getStack(0);
        if (!(bandolierStack.getItem() instanceof PotionBandolierItem)) return;

        DefaultedList<ItemStack> potions = PotionBandolierItem.getStoredPotions(bandolierStack);
        potions.set(slot, newStack.isEmpty() ? ItemStack.EMPTY : newStack);
        PotionBandolierItem.setStoredPotions(bandolierStack, potions);
        belt.markChanged();
        if (self instanceof ServerPlayerEntity serverPlayer) {
            ContainerItemHelper.syncPlayerScreenHandlers(serverPlayer);
        }
    }

    @Unique
    private void mastermaxisvanillaplus$clearBandolierCache() {
        this.mastermaxisvanillaplus$bandolierHeldStack = ItemStack.EMPTY;
        this.mastermaxisvanillaplus$bandolierHeldSnapshot = ItemStack.EMPTY;
        this.mastermaxisvanillaplus$bandolierHeldSlot = -1;
        this.mastermaxisvanillaplus$bandolierHeldActive = false;
    }

    @Inject(method = "getProjectileType", at = @At("HEAD"), cancellable = true)
    private void injectCrossbowProjectileType(ItemStack weapon, CallbackInfoReturnable<ItemStack> cir) {
        PlayerEntity player = (PlayerEntity) (Object) this;

        if (weapon.getItem() instanceof BowItem) {
            Predicate<ItemStack> predicate = PrismarineArrowRestItem.getBowProjectilePredicate(weapon);

            ItemStack quiverArrow = net.mastermaxi.mastermaxisvanillaplus.item.QuiverHelper.getArrowForShooting(player, predicate);
            if (!quiverArrow.isEmpty()) {
                cir.setReturnValue(quiverArrow);
                return;
            }

            ItemStack held = RangedWeaponItem.getHeldProjectile(player, predicate);
            if (!held.isEmpty()) {
                cir.setReturnValue(held);
                return;
            }

            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack stack = player.getInventory().getStack(i);
                if (predicate.test(stack)) {
                    cir.setReturnValue(stack);
                    return;
                }
            }

            if (player.getAbilities().creativeMode) {
                cir.setReturnValue(new ItemStack(Items.ARROW));
                return;
            }

            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }

        if (weapon.getItem() instanceof RangedWeaponItem rangedWeapon) {
            ItemStack quiverArrow = net.mastermaxi.mastermaxisvanillaplus.item.QuiverHelper.getArrowForShooting(player, rangedWeapon.getProjectiles());
            if (!quiverArrow.isEmpty()) {
                cir.setReturnValue(quiverArrow);
                return;
            }
        }

        if (weapon.getItem() instanceof CrossbowItem) {
            boolean hasTube = PyrotechnicTubeItem.hasAttachment(weapon);
            Predicate<ItemStack> predicate = PyrotechnicTubeItem.getCrossbowProjectilePredicate(hasTube);

            ItemStack held = RangedWeaponItem.getHeldProjectile(player, predicate);
            if (!held.isEmpty()) {
                cir.setReturnValue(held);
                return;
            }

            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack stack = player.getInventory().getStack(i);
                if (predicate.test(stack)) {
                    cir.setReturnValue(stack);
                    return;
                }
            }

            if (player.getAbilities().creativeMode) {
                cir.setReturnValue(new ItemStack(ItemInit.BOLT));
                return;
            }

            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(method = "dropItem(Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/ItemEntity;", at = @At("HEAD"))
    private void dropStoredItemsFromBeltItems(ItemStack stack, boolean throwRandomly, boolean retainOwnership, CallbackInfoReturnable<net.minecraft.entity.ItemEntity> cir) {
        if (stack.isEmpty()) return;
        PlayerEntity player = (PlayerEntity) (Object) this;
        if (player.getWorld().isClient) return;

        if (stack.getItem() instanceof net.mastermaxi.mastermaxisvanillaplus.item.BeltStorageItem beltItem) {
            beltItem.dropStoredItems(player.getWorld(), player, stack);
        }
    }
}
