package net.mastermaxi.mastermaxisvanillaplus.client.gui.screen;

import net.mastermaxi.mastermaxisvanillaplus.client.ModClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

public class BeltHudConfigScreen extends Screen {

    @Nullable
    private final Screen parent;

    public BeltHudConfigScreen(@Nullable Screen parent) {
        super(Text.translatable("gui.mastermaxisvanillaplus.belt_config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModClientConfig config = ModClientConfig.getInstance();
        int buttonWidth = 220;
        int buttonX = (this.width - buttonWidth) / 2;
        int startY = this.height / 2 - 36;

        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.showBeltPreview)
                        .build(
                                buttonX,
                                startY,
                                buttonWidth,
                                20,
                                Text.translatable("gui.mastermaxisvanillaplus.belt_config.show_preview"),
                                (button, value) -> {
                                    config.showBeltPreview = value;
                                    ModClientConfig.save();
                                }
                        )
        );

        this.addDrawableChild(
                CyclingButtonWidget.onOffBuilder(config.animateBeltTransition)
                        .build(
                                buttonX,
                                startY + 28,
                                buttonWidth,
                                20,
                                Text.translatable("gui.mastermaxisvanillaplus.belt_config.animate_transition"),
                                (button, value) -> {
                                    config.animateBeltTransition = value;
                                    ModClientConfig.save();
                                }
                        )
        );

        this.addDrawableChild(
                ButtonWidget.builder(ScreenTexts.DONE, button -> this.close())
                        .dimensions(buttonX, startY + 64, buttonWidth, 20)
                        .build()
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 64, 0xFFFFFF);
    }

    @Override
    public void close() {
        ModClientConfig.save();
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
}
