package net.mastermaxi.mastermaxisvanillaplus.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.mastermaxi.mastermaxisvanillaplus.MASTERmaxisVanillaPlus;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModClientConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("mastermaxisvanillaplus-client.json");

    private static ModClientConfig instance = new ModClientConfig();

    public boolean showBeltPreview = true;
    public boolean animateBeltTransition = true;

    public static ModClientConfig getInstance() {
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ModClientConfig loaded = GSON.fromJson(reader, ModClientConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                MASTERmaxisVanillaPlus.LOGGER.warn("Failed to load client config, using defaults", e);
                instance = new ModClientConfig();
            }
        } else {
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            MASTERmaxisVanillaPlus.LOGGER.warn("Failed to save client config", e);
        }
    }
}
