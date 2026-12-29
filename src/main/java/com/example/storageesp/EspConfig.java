package com.example.storageesp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Настройки, хранятся в config/storageesp.json. */
public class EspConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("storageesp.json");

    public static class Entry {
        public boolean enabled;
        public int color; // ARGB

        Entry(boolean enabled, int color) {
            this.enabled = enabled;
            this.color = color;
        }
    }

    public boolean active = false;
    public int maxDistance = 256;
    public float lineWidth = 2.0f;
    private Map<String, Entry> categories = new HashMap<>();

    public Entry get(Category c) {
        return categories.computeIfAbsent(c.name(), k -> new Entry(c.defaultEnabled, c.defaultColor));
    }

    public static EspConfig load() {
        EspConfig config = null;
        if (Files.exists(FILE)) {
            try {
                config = GSON.fromJson(Files.readString(FILE), EspConfig.class);
            } catch (IOException | RuntimeException e) {
                System.err.println("[StorageESP] Не удалось прочитать конфиг: " + e);
            }
        }
        if (config == null) config = new EspConfig();
        if (config.categories == null) config.categories = new HashMap<>();
        config.maxDistance = Math.clamp(config.maxDistance, 16, 1024);
        config.lineWidth = Math.clamp(config.lineWidth, 0.5f, 8f);
        return config;
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[StorageESP] Не удалось сохранить конфиг: " + e);
        }
    }
}
