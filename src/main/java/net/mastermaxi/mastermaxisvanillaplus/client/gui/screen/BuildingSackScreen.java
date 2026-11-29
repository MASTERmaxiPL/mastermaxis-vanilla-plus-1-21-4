package net.mastermaxi.mastermaxisvanillaplus.client.gui.screen;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.mastermaxi.mastermaxisvanillaplus.screen.BuildingSackScreenHandler;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class BuildingSackScreen extends AbstractAccessoryContainerScreen<BuildingSackScreenHandler> {

    private static final Identifier TEXTURE = MASTERmaxisVanillaPlus.id("textures/gui/container/building_sack.png");

    public BuildingSackScreen(BuildingSackScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title, TEXTURE, 8);
    }
}
