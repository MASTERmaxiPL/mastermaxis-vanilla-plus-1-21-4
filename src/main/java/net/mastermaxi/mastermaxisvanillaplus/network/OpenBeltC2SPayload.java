package net.mastermaxi.mastermaxisvanillaplus.network;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record OpenBeltC2SPayload() implements CustomPayload {
    public static final Id<OpenBeltC2SPayload> ID = new Id<>(MASTERmaxisVanillaPlus.id("open_belt_key"));
    public static final PacketCodec<PacketByteBuf, OpenBeltC2SPayload> PACKET_CODEC = PacketCodec.unit(new OpenBeltC2SPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
