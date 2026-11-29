package net.mastermaxi.mastermaxisvanillaplus.client.gui.screen;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.mastermaxi.mastermaxisvanillaplus.screen.ToolPouchScreenHandler;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ToolPouchScreen extends AbstractAccessoryContainerScreen<ToolPouchScreenHandler> {

    private static final Identifier TEXTURE = MASTERmaxisVanillaPlus.id("textures/gui/container/tool_pouch.png");

    public ToolPouchScreen(ToolPouchScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title, TEXTURE, 8);
    }
}
