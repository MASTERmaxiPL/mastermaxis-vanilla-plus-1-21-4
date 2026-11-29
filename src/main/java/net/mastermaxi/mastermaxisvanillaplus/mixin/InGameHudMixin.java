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

        renderToolPouchOverlay(context);
        renderBuildingSackOverlay(context);
    }

    @Unique
    private static final Identifier TOOL_POUCH_HOTBAR_TEXTURE = Identifier.of("mastermaxisvanillaplus", "textures/gui/container/tool_pouch_hotbar.png");
    @Unique
    private static final Identifier BUILDING_SACK_HOTBAR_TEXTURE = Identifier.of("mastermaxisvanillaplus", "textures/gui/container/building_sack_hotbar.png");
    @Unique
    private static final Identifier HOTBAR_SELECTION_SPRITE = Identifier.ofVanilla("hud/hotbar_selection");

    @Unique
    private void renderToolPouchOverlay(DrawContext context) {
        if (!net.mastermaxi.mastermaxisvanillaplus.client.ToolPouchClientHandler.isOverlayActive()) return;

        ItemStack toolPouchStack = net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem.getEquippedToolPouch(this.client.player);
        if (toolPouchStack.isEmpty()) return;

        net.minecraft.util.collection.DefaultedList<ItemStack> tools = net.mastermaxi.mastermaxisvanillaplus.item.ToolPouchItem.getStoredTools(toolPouchStack);
        int selectedIndex = net.mastermaxi.mastermaxisvanillaplus.client.ToolPouchClientHandler.getSelectedIndex();

        int startX = (context.getScaledWindowWidth() - 122) / 2;
        int y = context.getScaledWindowHeight() - 22 - 26;

        context.drawTexture(RenderLayer::getGuiTextured, TOOL_POUCH_HOTBAR_TEXTURE, startX, y, 0.0F, 0.0F, 122, 22, 122, 22);

        int selX = startX + selectedIndex * 20 - 1;
        context.drawGuiTexture(RenderLayer::getGuiTextured, HOTBAR_SELECTION_SPRITE, selX, y - 1, 24, 23);

        for (int i = 0; i < 6; i++) {
            ItemStack tool = tools.get(i);
            if (!tool.isEmpty()) {
                int itemX = startX + 3 + i * 20;
                int itemY = y + 3;
                context.drawItem(tool, itemX, itemY);
                context.drawStackOverlay(this.client.textRenderer, tool, itemX, itemY);
            }
        }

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

        int startX = (context.getScaledWindowWidth() - 122) / 2;
        int y = context.getScaledWindowHeight() - 22 - 26;

        context.drawTexture(RenderLayer::getGuiTextured, BUILDING_SACK_HOTBAR_TEXTURE, startX, y, 0.0F, 0.0F, 122, 22, 122, 22);

        for (int i = 0; i < 6; i++) {
            ItemStack block = blocks.get(i);
            if (!block.isEmpty()) {
                int itemX = startX + 3 + i * 20;
                int itemY = y + 3;
                context.drawItem(block, itemX, itemY);
                context.drawStackOverlay(this.client.textRenderer, block, itemX, itemY);
            }
        }
    }

    @Unique
    private void renderViewfinderScopeOverlay(DrawContext context, float scale) {
        float f = (float)Math.min(context.getScaledWindowWidth(), context.getScaledWindowHeight());
        float h = Math.min((float)context.getScaledWindowWidth() / f, (float)context.getScaledWindowHeight() / f) * scale;
        int i = MathHelper.floor(f * h);
        int j = MathHelper.floor(f * h);
        int k = (context.getScaledWindowWidth() - i) / 2;
        int l = (context.getScaledWindowHeight() - j) / 2;
        int m = k + i;
        int n = l + j;

        context.drawTexture(RenderLayer::getGuiTextured, VIEWFINDER_SCOPE, k, l, 0.0F, 0.0F, i, j, i, j);

        context.fill(RenderLayer.getGuiOverlay(), 0, n, context.getScaledWindowWidth(), context.getScaledWindowHeight(), -90, -16777216);
        context.fill(RenderLayer.getGuiOverlay(), 0, 0, context.getScaledWindowWidth(), l, -90, -16777216);
        context.fill(RenderLayer.getGuiOverlay(), 0, l, k, n, -90, -16777216);
        context.fill(RenderLayer.getGuiOverlay(), m, l, context.getScaledWindowWidth(), n, -90, -16777216);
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
