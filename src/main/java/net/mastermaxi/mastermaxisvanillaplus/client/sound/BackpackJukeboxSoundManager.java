package net.mastermaxi.mastermaxisvanillaplus.client.sound;

import net.minecraft.block.jukebox.JukeboxSong;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BackpackJukeboxSoundManager {
    private static final Map<Integer, BackpackJukeboxSoundInstance> ACTIVE_SOUNDS = new ConcurrentHashMap<>();

    public static void play(PlayerEntity player, RegistryEntry<JukeboxSong> song) {
        stop(player.getId());

        MinecraftClient client = MinecraftClient.getInstance();
        SoundEvent soundEvent = song.value().soundEvent().value();
        BackpackJukeboxSoundInstance soundInstance = new BackpackJukeboxSoundInstance(player, soundEvent);
        ACTIVE_SOUNDS.put(player.getId(), soundInstance);
        client.getSoundManager().play(soundInstance);

        if (player == client.player) {
            client.inGameHud.setRecordPlayingOverlay(song.value().description());
        }
    }

    public static void stop(int entityId) {
        BackpackJukeboxSoundInstance soundInstance = ACTIVE_SOUNDS.remove(entityId);
        if (soundInstance != null) {
            soundInstance.stop();
        }
    }

    public static void stopAll() {
        for (BackpackJukeboxSoundInstance soundInstance : ACTIVE_SOUNDS.values()) {
            soundInstance.stop();
        }
        ACTIVE_SOUNDS.clear();
    }
}
