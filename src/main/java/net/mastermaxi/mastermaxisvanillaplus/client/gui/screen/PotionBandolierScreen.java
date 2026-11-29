package net.mastermaxi.mastermaxisvanillaplus.client.gui.screen;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.mastermaxi.mastermaxisvanillaplus.screen.PotionBandolierScreenHandler;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class PotionBandolierScreen extends AbstractAccessoryContainerScreen<PotionBandolierScreenHandler> {

    private static final Identifier TEXTURE = MASTERmaxisVanillaPlus.id("textures/gui/container/potion_bandolier.png");

    public PotionBandolierScreen(PotionBandolierScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title, TEXTURE, 8);
    }
}
