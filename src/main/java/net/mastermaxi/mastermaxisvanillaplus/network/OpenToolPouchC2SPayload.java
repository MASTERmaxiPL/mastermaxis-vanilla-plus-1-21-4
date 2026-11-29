package net.mastermaxi.mastermaxisvanillaplus.network;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record OpenToolPouchC2SPayload() implements CustomPayload {
    public static final Id<OpenToolPouchC2SPayload> ID = new Id<>(MASTERmaxisVanillaPlus.id("open_tool_pouch_key"));
    public static final PacketCodec<PacketByteBuf, OpenToolPouchC2SPayload> PACKET_CODEC = PacketCodec.unit(new OpenToolPouchC2SPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
