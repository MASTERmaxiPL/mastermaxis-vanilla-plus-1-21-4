package net.mastermaxi.mastermaxisvanillaplus.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler;
import net.mastermaxi.mastermaxisvanillaplus.client.ToolPouchClientHandler;
import net.mastermaxi.mastermaxisvanillaplus.item.ViewfinderHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow @Nullable public ClientPlayerEntity player;
    @Shadow @Final public GameOptions options;

    @Unique
    private boolean mastermaxisvanillaplus$suppressAttackUntilRelease = false;

    @Inject(method = "handleInputEvents()V", at = @At("HEAD"))
    private void handleBeltOverlayInputGuards(CallbackInfo ci) {
        if (this.mastermaxisvanillaplus$suppressAttackUntilRelease && !this.options.attackKey.isPressed()) {
            this.mastermaxisvanillaplus$suppressAttackUntilRelease = false;
        }
        if (ToolPouchClientHandler.isOverlayActive()) {
            for (int i = 0; i < this.options.hotbarKeys.length; i++) {
                while (this.options.hotbarKeys[i].wasPressed()) {
                    if (i < net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem.SLOTS) {
                        ToolPouchClientHandler.setSelectedIndex(i);
                    }
                }
            }
        } else if (PotionBandolierClientHandler.isOverlayActive()) {
            for (int i = 0; i < this.options.hotbarKeys.length; i++) {
                while (this.options.hotbarKeys[i].wasPressed()) {
                    if (i < net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem.SLOTS) {
                        PotionBandolierClientHandler.setSelectedIndex(i);
                    }
                }
            }
            while (this.options.swapHandsKey.wasPressed()) {
                // Prevent swapping hidden hotbar/offhand items while Potion Bandolier hotbar is active
            }
            while (this.options.dropKey.wasPressed()) {
                // Prevent dropping hidden hotbar item while Potion Bandolier hotbar is active
            }
        }
    }

    @Inject(method = "doAttack()Z", at = @At("HEAD"), cancellable = true)
    private void handleLeftClickWithBeltOverlayOrViewfinder(CallbackInfoReturnable<Boolean> cir) {
        if (this.mastermaxisvanillaplus$suppressAttackUntilRelease) {
            cir.setReturnValue(false);
            return;
        }
        if (ToolPouchClientHandler.isOverlayActive()) {
            ToolPouchClientHandler.confirmSelection();
            this.mastermaxisvanillaplus$suppressAttackUntilRelease = true;
            cir.setReturnValue(false);
            return;
        }
        if (PotionBandolierClientHandler.isOverlayActive()) {
            cir.setReturnValue(false);
            return;
        }
        if (ViewfinderHelper.isHoldingChargedViewfinderCrossbow(this.player)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "handleBlockBreaking(Z)V", at = @At("HEAD"), cancellable = true)
    private void cancelBlockBreakingWithBeltOverlayOrViewfinder(boolean breaking, CallbackInfo ci) {
        if (this.mastermaxisvanillaplus$suppressAttackUntilRelease
                || ToolPouchClientHandler.isOverlayActive()
                || PotionBandolierClientHandler.isOverlayActive()
                || ViewfinderHelper.isHoldingChargedViewfinderCrossbow(this.player)) {
            ci.cancel();
        }
    }
}
