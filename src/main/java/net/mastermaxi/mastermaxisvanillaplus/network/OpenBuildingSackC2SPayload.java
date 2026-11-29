package net.mastermaxi.mastermaxisvanillaplus.network;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record OpenBuildingSackC2SPayload() implements CustomPayload {
    public static final Id<OpenBuildingSackC2SPayload> ID = new Id<>(MASTERmaxisVanillaPlus.id("open_building_sack_key"));
    public static final PacketCodec<PacketByteBuf, OpenBuildingSackC2SPayload> PACKET_CODEC = PacketCodec.unit(new OpenBuildingSackC2SPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
