package net.mastermaxi.mastermaxisvanillaplus.network;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record OpenPotionBandolierC2SPayload() implements CustomPayload {
    public static final Id<OpenPotionBandolierC2SPayload> ID = new Id<>(MASTERmaxisVanillaPlus.id("open_potion_bandolier_key"));
    public static final PacketCodec<PacketByteBuf, OpenPotionBandolierC2SPayload> PACKET_CODEC = PacketCodec.unit(new OpenPotionBandolierC2SPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
