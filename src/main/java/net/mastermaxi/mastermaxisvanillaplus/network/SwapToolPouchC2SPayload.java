package net.mastermaxi.mastermaxisvanillaplus.network;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record SwapToolPouchC2SPayload(int slotIndex) implements CustomPayload {
    public static final Id<SwapToolPouchC2SPayload> ID = new Id<>(MASTERmaxisVanillaPlus.id("swap_tool_pouch"));
    public static final PacketCodec<PacketByteBuf, SwapToolPouchC2SPayload> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER, SwapToolPouchC2SPayload::slotIndex,
            SwapToolPouchC2SPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
