package net.mastermaxi.mastermaxisvanillaplus.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record PotionBandolierState(boolean active, int lastPotionSlot, int savedNormalSlot) {

    public static final Codec<PotionBandolierState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("active", false).forGetter(PotionBandolierState::active),
            Codec.INT.optionalFieldOf("last_potion_slot", 0).forGetter(PotionBandolierState::lastPotionSlot),
            Codec.INT.optionalFieldOf("saved_normal_slot", 0).forGetter(PotionBandolierState::savedNormalSlot)
    ).apply(instance, PotionBandolierState::new));

    public static final PacketCodec<ByteBuf, PotionBandolierState> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.BOOLEAN, PotionBandolierState::active,
            PacketCodecs.INTEGER, PotionBandolierState::lastPotionSlot,
            PacketCodecs.INTEGER, PotionBandolierState::savedNormalSlot,
            PotionBandolierState::new
    );

    public static final PotionBandolierState DEFAULT = new PotionBandolierState(false, 0, 0);
}
