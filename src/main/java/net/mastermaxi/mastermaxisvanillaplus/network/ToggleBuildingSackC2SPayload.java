package net.mastermaxi.mastermaxisvanillaplus.network;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record ToggleBuildingSackC2SPayload() implements CustomPayload {
    public static final Id<ToggleBuildingSackC2SPayload> ID = new Id<>(MASTERmaxisVanillaPlus.id("toggle_building_sack"));
    public static final PacketCodec<PacketByteBuf, ToggleBuildingSackC2SPayload> PACKET_CODEC = PacketCodec.unit(new ToggleBuildingSackC2SPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
