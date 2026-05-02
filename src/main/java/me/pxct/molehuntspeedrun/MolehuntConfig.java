package me.pxct.molehuntspeedrun;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MolehuntConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public int minMoles = 2;
    public int maxMoles = 3;
    public int preTime = 90;
    public int borderSize = 750;
    public int spreadDistance = 500;
    public boolean irisMode = false;

    public static MolehuntConfig load() {
        Path path = configPath();
        try {
            if (Files.exists(path)) {
                String json = Files.readString(path);
                MolehuntConfig cfg = GSON.fromJson(json, MolehuntConfig.class);
                if (cfg == null) cfg = new MolehuntConfig();
                cfg.save();
                return cfg;
            }
        } catch (IOException e) {
            MolehuntSpeedrun.LOGGER.error("Failed to read config, using defaults", e);
        }
        MolehuntConfig cfg = new MolehuntConfig();
        cfg.save();
        return cfg;
    }

    public void save() {
        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this));
        } catch (IOException e) {
            MolehuntSpeedrun.LOGGER.error("Failed to write config", e);
        }
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("molehunt-speedrun.json");
    }
}
