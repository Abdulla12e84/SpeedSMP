package me.Ic0nic.speedSMP;

import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager {
    private final SpeedSMP plugin;
    private FileConfiguration config;

    private int MAX_LEVEL=5, MIN_LEVEL=1, DEFAULT_LEVEL=1, PASSIVE_LEVEL_REQUIREMENT=3,ULTIMATE_LEVEL_REQUIREMENT=5;
    private double SPEED_PER_LEVEL=0.1;
    private boolean COUNT_ENTITIES_HIT=true;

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
        PASSIVE_LEVEL_REQUIREMENT = config.getInt("passive-level-requirement");
        COUNT_ENTITIES_HIT = config.getBoolean("count-entities-hit");
        ULTIMATE_LEVEL_REQUIREMENT = config.getInt("ultimate-level-requirement");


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
    public int passiveLevelRequirement() {return PASSIVE_LEVEL_REQUIREMENT;}
    public boolean countEntitiesHit() {return COUNT_ENTITIES_HIT;}

    public double speedPerLevel() {
        return SPEED_PER_LEVEL;
    }
    public int ultimateLevelRequirement() {return ULTIMATE_LEVEL_REQUIREMENT;}

    public void end() {

    }
    public void reload() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        loadConfig();
    }
}
