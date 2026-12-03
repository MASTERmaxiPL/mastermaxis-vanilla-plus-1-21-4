package net.mastermaxi.mastermaxisvanillaplus.network;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record TogglePotionBandolierC2SPayload(boolean active, int slotIndex) implements CustomPayload {
    public static final Id<TogglePotionBandolierC2SPayload> ID = new Id<>(MASTERmaxisVanillaPlus.id("toggle_potion_bandolier"));
    public static final PacketCodec<PacketByteBuf, TogglePotionBandolierC2SPayload> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.BOOLEAN, TogglePotionBandolierC2SPayload::active,
            PacketCodecs.INTEGER, TogglePotionBandolierC2SPayload::slotIndex,
            TogglePotionBandolierC2SPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
