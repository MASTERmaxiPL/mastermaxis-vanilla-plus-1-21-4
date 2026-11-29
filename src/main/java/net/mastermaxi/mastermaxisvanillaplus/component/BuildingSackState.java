package net.mastermaxi.mastermaxisvanillaplus.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record BuildingSackState(boolean active) {

    public static final Codec<BuildingSackState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("active", false).forGetter(BuildingSackState::active)
    ).apply(instance, BuildingSackState::new));

    public static final PacketCodec<ByteBuf, BuildingSackState> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.BOOLEAN, BuildingSackState::active,
            BuildingSackState::new
    );

    public static final BuildingSackState DEFAULT = new BuildingSackState(false);
}
