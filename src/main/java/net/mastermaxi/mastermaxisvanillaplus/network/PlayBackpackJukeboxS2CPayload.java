package net.mastermaxi.mastermaxisvanillaplus.network;

import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;
import net.minecraft.block.jukebox.JukeboxSong;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.entry.RegistryEntry;

public record PlayBackpackJukeboxS2CPayload(int entityId, RegistryEntry<JukeboxSong> song) implements CustomPayload {
    public static final Id<PlayBackpackJukeboxS2CPayload> ID = new Id<>(MASTERmaxisVanillaPlus.id("play_backpack_jukebox"));
    public static final PacketCodec<RegistryByteBuf, PlayBackpackJukeboxS2CPayload> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, PlayBackpackJukeboxS2CPayload::entityId,
            JukeboxSong.ENTRY_PACKET_CODEC, PlayBackpackJukeboxS2CPayload::song,
            PlayBackpackJukeboxS2CPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
