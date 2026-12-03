package net.mastermaxi.mastermaxisvanillaplus.network;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record SelectPotionBandolierSlotC2SPayload(int slotIndex) implements CustomPayload {
    public static final Id<SelectPotionBandolierSlotC2SPayload> ID = new Id<>(MASTERmaxisVanillaPlus.id("select_potion_bandolier_slot"));
    public static final PacketCodec<PacketByteBuf, SelectPotionBandolierSlotC2SPayload> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER, SelectPotionBandolierSlotC2SPayload::slotIndex,
            SelectPotionBandolierSlotC2SPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
