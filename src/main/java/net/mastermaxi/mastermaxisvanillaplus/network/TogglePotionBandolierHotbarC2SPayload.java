package net.mastermaxi.mastermaxisvanillaplus.network;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record TogglePotionBandolierHotbarC2SPayload() implements CustomPayload {
    public static final Id<TogglePotionBandolierHotbarC2SPayload> ID = new Id<>(MASTERmaxisVanillaPlus.id("toggle_potion_bandolier_hotbar"));
    public static final PacketCodec<PacketByteBuf, TogglePotionBandolierHotbarC2SPayload> PACKET_CODEC = PacketCodec.unit(new TogglePotionBandolierHotbarC2SPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
