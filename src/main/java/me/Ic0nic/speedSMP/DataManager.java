package me.Ic0nic.speedSMP;

import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class DataManager {
    private final SpeedSMP plugin;
    private File dataFile ;
    private YamlConfiguration data;
    private final HashMap<UUID, Integer> speedStats = new HashMap<>();
    private final HashMap<UUID, Style> styleStats = new HashMap<>();
    private final HashMap<UUID, Boolean> ultimateHotkeyStats = new HashMap<>();

    public  DataManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    public void start() {
        dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdir();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }




        data =  YamlConfiguration.loadConfiguration(dataFile);

        Bukkit.getScheduler().runTaskTimer(this.plugin, () ->
            saveData()
        ,6000L,6000L);
    }

    public void end() {
        saveData();
    }

    public void saveData() {
        for (Map.Entry<UUID, Integer> entry : speedStats.entrySet()) {
            this.data.set(entry.getKey().toString() + ".speed", entry.getValue());
        }

        for (Map.Entry<UUID, Style> entry : styleStats.entrySet()) {
            this.data.set(entry.getKey().toString() + ".style", entry.getValue().toString());
        }

        for (Map.Entry<UUID, Boolean> entry : ultimateHotkeyStats.entrySet()) {
            this.data.set(entry.getKey().toString() + ".ultimateHotkeyEnabled", entry.getValue());
        }

        try {
            this.data.save(this.dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean setPlayerSpeed(Player player, int speed) { // set Player Speed
        if (speed < plugin.configManager.minLevel() || speed > plugin.configManager.maxLevel()) return false;
        speedStats.put(player.getUniqueId(), speed);
        updatePlayerSpeed(player);
        return true;
    }

    public boolean setPlayerStyle(Player player, Style style) { // set player style
         styleStats.put(player.getUniqueId(), style);
         return true;
    }


    public int getPlayerSpeed(Player player) { // get player speed
        return speedStats.get(player.getUniqueId());
    }
    public Style getPlayerStyle(Player player) { // get player speed
        return styleStats.get(player.getUniqueId());
    }

    public void updatePlayerSpeed(Player player) { // update their movement speed
        AttributeInstance speed = player.getAttribute(Attribute.MOVEMENT_SPEED);
        PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);

        // Forumla : Base speed * (1 +(PercentPerLevel*Level(double the level if has double speed))-SlownessApplied)
        speed.setBaseValue(0.1* (1 + (plugin.configManager.speedPerLevel() * (getPlayerSpeed(player) * (playerAbilityState.hasDoubleSpeedOn()?2:1)))-playerAbilityState.getAppliedSlowness()));
    }


    public void registerPlayer(Player player) {
        if (!data.contains(player.getUniqueId().toString() + ".speed")) {
            //player.sendMessage("i see, it's ur first time playing!");
            speedStats.put(player.getUniqueId(), plugin.configManager.defaultLevel()); // default
        } else {
            speedStats.put(player.getUniqueId(), data.getInt(player.getUniqueId().toString()+".speed"));
        }

        if (!data.contains(player.getUniqueId().toString() + ".style")) {
            Style style = Style.values()[(new Random()).nextInt(Style.values().length)];
            styleStats.put(player.getUniqueId(), style);
            //player.sendMessage("Your starter style is " + style);
            plugin.sendMessage(player,Messages.STARTER_STYLE,null);
        } else {
            styleStats.put(player.getUniqueId(), Style.valueOf(data.getString(player.getUniqueId().toString()+".style")));

        }

        ultimateHotkeyStats.put(player.getUniqueId(), data.getBoolean(player.getUniqueId().toString() + ".ultimateHotkeyEnabled", true));

        updatePlayerSpeed(player);
    }

    public void unRegisterPlayer(Player player) {

        saveData();
        speedStats.remove(player.getUniqueId());
    }

    public void rerollStyle(Player player) {
        Style style = Style.values()[(new Random()).nextInt(Style.values().length)];
        styleStats.put(player.getUniqueId(), style);
    }

    public boolean isUltimateHotkeyEnabled(Player player) { // whether shift+F activates the ultimate for this player
        return ultimateHotkeyStats.getOrDefault(player.getUniqueId(), true);
    }

    public boolean toggleUltimateHotkey(Player player) { // flips the preference and returns the new state
        boolean newState = !isUltimateHotkeyEnabled(player);
        ultimateHotkeyStats.put(player.getUniqueId(), newState);
        return newState;
    }
}
