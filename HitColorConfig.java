package dev.custom.hitcolor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Settings, stored in config/customhitcolor.json. */
public final class HitColorConfig {
    /** Colour settings for one target (body or armor). */
    public static final class Target {
        public boolean enabled = true;
        public int rgb = 0xFF0000;
        public float strength = 0.45f;
    }

    public Target body = new Target();
    public Target armor = new Target();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("customhitcolor.json");
    private static HitColorConfig instance;

    public static HitColorConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static HitColorConfig load() {
        if (Files.exists(FILE)) {
            try {
                HitColorConfig c = GSON.fromJson(Files.readString(FILE), HitColorConfig.class);
                if (c != null) {
                    if (c.body == null) c.body = new Target();
                    if (c.armor == null) c.armor = new Target();
                    return c;
                }
            } catch (IOException | RuntimeException e) {
                System.err.println("[customhitcolor] Could not read config, using defaults: " + e);
            }
        }
        return new HitColorConfig();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[customhitcolor] Could not save config: " + e);
        }
    }
}
