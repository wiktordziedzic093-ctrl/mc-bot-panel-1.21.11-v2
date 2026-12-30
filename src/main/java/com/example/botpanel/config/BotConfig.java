package com.example.botpanel.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BotConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance()
            .getConfigDir().resolve("bot_panel_config.json");

    public int rocketCooldownMs = 3000;
    public String mapMode = "EVENT";
    public int minWoodPercent = 20;
    public int playerRadius = 24;
    public boolean autoEat = true;
    public boolean nightOwl = false;
    public double mineReach = 3.0;
    public int mineDelayTicks = 20;
    public boolean avoidCobwebs = true;
    public boolean priorityWood = false;
    public String guiSlotMode = "01";
    public String webhookUrl = "";
    public List<String> zones = new ArrayList<>(List.of("Duchy - Strefa A", "Duchy - Strefa B"));

    public static BotConfig load() {
        if (!Files.exists(PATH)) {
            BotConfig cfg = new BotConfig();
            cfg.save();
            return cfg;
        }
        try {
            BotConfig cfg = GSON.fromJson(Files.readString(PATH), BotConfig.class);
            return cfg != null ? cfg : new BotConfig();
        } catch (IOException e) {
            return new BotConfig();
        }
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }
}
