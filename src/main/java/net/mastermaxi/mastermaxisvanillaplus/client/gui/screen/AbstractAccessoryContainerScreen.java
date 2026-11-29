package net.mastermaxi.mastermaxisvanillaplus.client.gui.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public abstract class AbstractAccessoryContainerScreen<T extends ScreenHandler> extends HandledScreen<T> {

    private static final int HIDDEN_TITLE_Y = 1000;

    private final Identifier texture;
    private final int customTitleX;

    protected AbstractAccessoryContainerScreen(T handler, PlayerInventory inventory, Text title, Identifier texture, int titleX) {
        super(handler, inventory, title);
        this.texture = texture;
        this.customTitleX = titleX;
        this.backgroundWidth = 176;
        this.backgroundHeight = 111;
    }

    @Override
    protected void init() {
        super.init();
        this.titleX = this.customTitleX;
        this.titleY = 6;
        this.playerInventoryTitleX = 8;
        this.playerInventoryTitleY = HIDDEN_TITLE_Y;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (this.width - this.backgroundWidth) / 2;
        int y = (this.height - this.backgroundHeight) / 2;
        context.drawTexture(RenderLayer::getGuiTextured, this.texture, x, y, 0.0F, 0.0F, this.backgroundWidth, this.backgroundHeight, 256, 256);
    }
}
