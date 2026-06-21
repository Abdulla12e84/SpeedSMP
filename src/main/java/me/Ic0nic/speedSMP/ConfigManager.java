package me.Ic0nic.speedSMP;

import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {
    private final SpeedSMP plugin;
    private FileConfiguration config;

    private int MAX_LEVEL=5, MIN_LEVEL=1, DEFAULT_LEVEL=1;
    private double SPEED_PER_LEVEL=0.1;

    public ConfigManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    public void start() {
        plugin.saveDefaultConfig();

        config = plugin.getConfig();
        loadConfig();

    }

    private void loadConfig() {
        MAX_LEVEL = config.getInt("max-level");
        MIN_LEVEL = config.getInt("min-level");
        DEFAULT_LEVEL = config.getInt("default-level");
        SPEED_PER_LEVEL = config.getDouble("speed-per-level");


    }

    public int maxLevel() {
        return MAX_LEVEL;
    }

    public int minLevel() {
        return MIN_LEVEL;
    }

    public int defaultLevel() {
        return DEFAULT_LEVEL;
    }

    public double speedPerLevel() {
        return SPEED_PER_LEVEL;
    }

    public void end() {

    }
    public void reload() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        loadConfig();
    }
}
