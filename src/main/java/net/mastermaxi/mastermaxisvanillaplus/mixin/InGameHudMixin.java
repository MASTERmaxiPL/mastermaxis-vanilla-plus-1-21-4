package net.mastermaxi.mastermaxisvanillaplus.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.mastermaxi.mastermaxisvanillaplus.fluid.MudWaterFluid;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.mastermaxi.mastermaxisvanillaplus.entity.custom.OstrichEntity;
import net.minecraft.entity.JumpingMount;
import net.minecraft.util.math.MathHelper;
import net.mastermaxi.mastermaxisvanillaplus.item.ViewfinderHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.profiler.Profilers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Function;

@Environment(EnvType.CLIENT)
@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Shadow @Final private MinecraftClient client;
    @Shadow @Final private static Identifier HOTBAR_SELECTION_TEXTURE;
    @Shadow @Final private static Identifier JUMP_BAR_BACKGROUND_TEXTURE;
    @Shadow @Final private static Identifier JUMP_BAR_COOLDOWN_TEXTURE;
    @Shadow @Final private static Identifier JUMP_BAR_PROGRESS_TEXTURE;

    @Unique
    private static final Identifier VIEWFINDER_SCOPE = Identifier.of("mastermaxisvanillaplus", "textures/misc/viewfinder_scope.png");
    @Unique
    private float viewfinderScale = 0.5F;

    @Inject(
            method = "renderMiscOverlays(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
            at = @At("TAIL")
    )
    private void renderViewfinderOverlay(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        float f = tickCounter.getLastFrameDuration();
        if (this.client.options.getPerspective().isFirstPerson() && ViewfinderHelper.isUsingViewfinder(this.client.player)) {
            this.viewfinderScale = MathHelper.lerp(0.5F * f, this.viewfinderScale, 1.125F);
            this.renderViewfinderScopeOverlay(context, this.viewfinderScale);
        } else {
            this.viewfinderScale = 0.5F;
        }
    }

    @WrapOperation(
            method = "renderHotbar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIII)V"
            )
    )
    private void hideStandardHotbarSelectionWhenBandolierActive(
            DrawContext context,
            Function<Identifier, RenderLayer> renderLayers,
            Identifier texture,
            int x,
            int y,
            int width,
            int height,
            Operation<Void> original
    ) {
        if (HOTBAR_SELECTION_TEXTURE.equals(texture)
                && net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler.isOverlayActive()) {
            return;
        }
        original.call(context, renderLayers, texture, x, y, width, height);
    }

    @Inject(method = "renderHeldItemTooltip(Lnet/minecraft/client/gui/DrawContext;)V", at = @At("HEAD"), cancellable = true)
    private void hideStandardTooltipWhenBandolierActive(DrawContext context, CallbackInfo ci) {
        if (net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler.isOverlayActive()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderHotbar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("TAIL"))
    private void renderQuiverArrowsOnHotbar(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (this.client.player == null) return;

        ItemStack quiver = net.mastermaxi.mastermaxisvanillaplus.item.QuiverHelper.getEquippedQuiver(this.client.player);
        if (!quiver.isEmpty()) {
            net.minecraft.util.collection.DefaultedList<ItemStack> arrows = net.mastermaxi.mastermaxisvanillaplus.item.QuiverHelper.getEquippedQuiverArrows(this.client.player);

            int baseX = (context.getScaledWindowWidth() / 2) + 91 + 6;
            if (this.client.player.getMainArm().getOpposite() == net.minecraft.util.Arm.RIGHT && !this.client.player.getOffHandStack().isEmpty()) {
                baseX += 29;
            }
            int y = context.getScaledWindowHeight() - 20;

            int drawnCount = 0;
            for (ItemStack arrow : arrows) {
                if (!arrow.isEmpty()) {
                    int x = baseX + drawnCount * 20;
                    context.drawItem(arrow, x, y);
                    context.drawStackOverlay(this.client.textRenderer, arrow, x, y, String.valueOf(arrow.getCount()));
                    drawnCount++;
                }
            }
            if (drawnCount == 0) {
                ItemStack emptyArrow = new ItemStack(net.minecraft.item.Items.ARROW);
                context.drawItem(emptyArrow, baseX, y);
                context.drawStackOverlay(this.client.textRenderer, emptyArrow, baseX, y, "0");
            }
        }

        renderPotionBandolierOverlay(context);
        renderToolPouchOverlay(context);
        renderBuildingSackOverlay(context);
    }

    @Unique
    private static final Identifier POTION_BANDOLIER_HOTBAR_TEXTURE = Identifier.of("mastermaxisvanillaplus", "textures/gui/container/potion_bandolier_hotbar.png");
    @Unique
    private static final Identifier TOOL_POUCH_HOTBAR_TEXTURE = Identifier.of("mastermaxisvanillaplus", "textures/gui/container/tool_pouch_hotbar.png");
    @Unique
    private static final Identifier BUILDING_SACK_HOTBAR_TEXTURE = Identifier.of("mastermaxisvanillaplus", "textures/gui/container/building_sack_hotbar.png");
    @Unique
    private static final Identifier HOTBAR_SELECTION_SPRITE = Identifier.ofVanilla("hud/hotbar_selection");

    @Unique
    private void renderPotionBandolierOverlay(DrawContext context) {
        if (this.client.player == null) return;
        if (!net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler.isOverlayActive()) return;

        ItemStack bandolierStack = net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem.getEquippedBandolier(this.client.player);
        if (bandolierStack.isEmpty()) return;

        net.minecraft.util.collection.DefaultedList<ItemStack> potions = net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem.getStoredPotions(bandolierStack);
        int selectedIndex = net.mastermaxi.mastermaxisvanillaplus.client.PotionBandolierClientHandler.getSelectedIndex();

        int y = renderBeltHotbarOverlay(context, POTION_BANDOLIER_HOTBAR_TEXTURE, potions, net.mastermaxi.mastermaxisvanillaplus.item.PotionBandolierItem.SLOTS, selectedIndex);

        ItemStack selectedPotion = potions.get(selectedIndex);
        if (!selectedPotion.isEmpty()) {
            net.minecraft.text.Text name = selectedPotion.getName();
            int textWidth = this.client.textRenderer.getWidth(name);
            int textX = (context.getScaledWindowWidth() - textWidth) / 2;
            int textY = y - 12;
            context.drawTextWithShadow(this.client.textRenderer, name, textX, textY, 0xFFFFFF);
        }
    }

    @Unique
    private void renderToolPouchOverlay(DrawContext context) {
        if (this.client.player == null) return;
        if (!net.mastermaxi.mastermaxisvanillaplus.client.ToolPouchClientHandler.isOverlayActive()) return;

        ItemStack toolPouchStack = net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem.getEquippedToolPouch(this.client.player);
        if (toolPouchStack.isEmpty()) return;

        net.minecraft.util.collection.DefaultedList<ItemStack> tools = net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem.getStoredTools(toolPouchStack);
        int selectedIndex = net.mastermaxi.mastermaxisvanillaplus.client.ToolPouchClientHandler.getSelectedIndex();

        int y = renderBeltHotbarOverlay(context, TOOL_POUCH_HOTBAR_TEXTURE, tools, net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem.SLOTS, selectedIndex);

        ItemStack selectedTool = tools.get(selectedIndex);
        if (!selectedTool.isEmpty()) {
            net.minecraft.text.Text name = selectedTool.getName();
            int textWidth = this.client.textRenderer.getWidth(name);
            int textX = (context.getScaledWindowWidth() - textWidth) / 2;
            int textY = y - 12;
            context.drawTextWithShadow(this.client.textRenderer, name, textX, textY, 0xFFFFFF);
        }
    }

    @Unique
    private void renderBuildingSackOverlay(DrawContext context) {
        if (this.client.player == null) return;
        ItemStack sackStack = net.mastermaxi.mastermaxisvanillaplus.item.BuildingSackItem.getEquippedBuildingSack(this.client.player);
        if (sackStack.isEmpty()) return;

        net.mastermaxi.mastermaxisvanillaplus.component.BuildingSackState state = sackStack.getOrDefault(
                net.mastermaxi.mastermaxisvanillaplus.component.ModDataComponentTypes.BUILDING_SACK_STATE,
                net.mastermaxi.mastermaxisvanillaplus.component.BuildingSackState.DEFAULT
        );
        if (!state.active()) return;

        net.minecraft.util.collection.DefaultedList<ItemStack> blocks = net.mastermaxi.mastermaxisvanillaplus.item.BuildingSackItem.getStoredBlocks(sackStack);
        renderBeltHotbarOverlay(context, BUILDING_SACK_HOTBAR_TEXTURE, blocks, net.mastermaxi.mastermaxisvanillaplus.item.BuildingSackItem.SLOTS, -1);
    }

    @Unique
    private int renderBeltHotbarOverlay(DrawContext context, Identifier texture, net.minecraft.util.collection.DefaultedList<ItemStack> items, int slots, int selectedIndex) {
        int startX = (context.getScaledWindowWidth() - 122) / 2;
        int y = context.getScaledWindowHeight() - 22 - 26;

        context.drawTexture(RenderLayer::getGuiTextured, texture, startX, y, 0.0F, 0.0F, 122, 22, 122, 22);

        if (selectedIndex >= 0 && selectedIndex < slots) {
            int selX = startX + selectedIndex * 20 - 1;
            context.drawGuiTexture(RenderLayer::getGuiTextured, HOTBAR_SELECTION_SPRITE, selX, y - 1, 24, 23);
        }

        for (int i = 0; i < slots; i++) {
            ItemStack item = items.get(i);
            if (!item.isEmpty()) {
                int itemX = startX + 3 + i * 20;
                int itemY = y + 3;
                context.drawItem(item, itemX, itemY);
                context.drawStackOverlay(this.client.textRenderer, item, itemX, itemY);
            }
        }
        return y;
    }

    @Unique
    private void renderViewfinderScopeOverlay(DrawContext context, float scale) {
        int size = MathHelper.floor((float) Math.min(context.getScaledWindowWidth(), context.getScaledWindowHeight()) * scale);
        int left = (context.getScaledWindowWidth() - size) / 2;
        int top = (context.getScaledWindowHeight() - size) / 2;
        int right = left + size;
        int bottom = top + size;

        context.drawTexture(RenderLayer::getGuiTextured, VIEWFINDER_SCOPE, left, top, 0.0F, 0.0F, size, size, size, size);

        context.fill(RenderLayer.getGuiOverlay(), 0, bottom, context.getScaledWindowWidth(), context.getScaledWindowHeight(), -90, -16777216);
        context.fill(RenderLayer.getGuiOverlay(), 0, 0, context.getScaledWindowWidth(), top, -90, -16777216);
        context.fill(RenderLayer.getGuiOverlay(), 0, top, left, bottom, -90, -16777216);
        context.fill(RenderLayer.getGuiOverlay(), right, top, context.getScaledWindowWidth(), bottom, -90, -16777216);
    }

    @Inject(method = "renderMountJumpBar", at = @At("HEAD"), cancellable = true)
    private void renderOstrichJumpBar(JumpingMount mount, DrawContext context, int x, CallbackInfo ci) {
        if (mount instanceof OstrichEntity ostrich) {
            ci.cancel();
            Profilers.get().push("jumpBar");
            int k = context.getScaledWindowHeight() - 32 + 3;
            context.drawGuiTexture(RenderLayer::getGuiTextured, JUMP_BAR_BACKGROUND_TEXTURE, x, k, 182, 5);

            if (ostrich.isOstrichSprinting()) {
                context.drawGuiTexture(RenderLayer::getGuiTextured, JUMP_BAR_PROGRESS_TEXTURE, 182, 5, 0, 0, x, k, 182, 5);
            } else if (ostrich.getCooldownTicks() > 0) {
                float ratio = (float) ostrich.getCooldownTicks() / 400.0F;
                int width = MathHelper.clamp((int)(ratio * 182.0F), 0, 182);
                if (width > 0) {
                    context.drawGuiTexture(RenderLayer::getGuiTextured, JUMP_BAR_COOLDOWN_TEXTURE, 182, 5, 0, 0, x, k, width, 5);
                }
            }
            Profilers.get().pop();
        }
    }
    @WrapOperation(
            method = "renderAirBubbles",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIII)V"
            )
    )
    private void tintMudAirBubbles(
            DrawContext context,
            Function<Identifier, RenderLayer> renderLayers,
            Identifier sprite,
            int x,
            int y,
            int width,
            int height,
            Operation<Void> original,
            @Local(argsOnly = true) PlayerEntity player
    ) {
        if (mastermaxisvanillaplus$isInMudWater(player)) {
            context.drawGuiTexture(renderLayers, sprite, x, y, width, height, 0xFFC07030);
        } else {
            original.call(context, renderLayers, sprite, x, y, width, height);
        }
    }

    @Unique
    private static boolean mastermaxisvanillaplus$isInMudWater(PlayerEntity player) {
        if (player == null || player.getWorld() == null) {
            return false;
        }
        BlockPos eyePos = BlockPos.ofFloored(player.getX(), player.getEyeY(), player.getZ());
        if (player.getWorld().getFluidState(eyePos).getFluid() instanceof MudWaterFluid) {
            return true;
        }
        BlockPos pos = player.getBlockPos();
        return player.getWorld().getFluidState(pos).getFluid() instanceof MudWaterFluid;
    }
}
