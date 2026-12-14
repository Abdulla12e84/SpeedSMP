package me.Ic0nic.speedSMP.managers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import org.bukkit.Bukkit;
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

    //private final HashMap<UUID, Integer> speedStats = new HashMap<>();
    //private final HashMap<UUID, Style> styleStats = new HashMap<>();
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
        if (this.data == null || this.dataFile == null) return;


        for (Map.Entry<Player, PlayerAbilityState> entry : plugin.abilityManager.getPlayerAbilityStates()) {
            try {
                this.data.set(entry.getKey().getUniqueId() + ".speed", entry.getValue().getSpeed());

                this.data.set(entry.getKey().getUniqueId() + ".style", entry.getValue().getStyle().toString());
            } catch (Exception e) {
                plugin.getLogger().warning(e.getMessage());
                plugin.getLogger().warning("key for an entry doesn't exist");
            }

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




    public void registerPlayer(Player player) {
        PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);
        if (!data.contains(player.getUniqueId() + ".speed")) {

            playerAbilityState.setSpeed(plugin.configManager.defaultLevel(), false);

        } else {
            playerAbilityState.setSpeed(data.getInt(player.getUniqueId() +".speed"), false);
        }

        if (!data.contains(player.getUniqueId() + ".style")) {
            Style style = Style.values()[(new Random()).nextInt(Style.values().length)];

            playerAbilityState.setStyle(style);

            plugin.sendMessage(player, Messages.STARTER_STYLE,null);
        } else {
            playerAbilityState.setStyle(Style.valueOf(data.getString(player.getUniqueId()+".style")));
        }

        ultimateHotkeyStats.put(player.getUniqueId(), data.getBoolean(player.getUniqueId() + ".ultimateHotkeyEnabled", true));

    }

    public void unRegisterPlayer(Player player) {

        saveData();

        ultimateHotkeyStats.remove(player.getUniqueId());
    }


    public boolean isUltimateHotkeyEnabled(Player player) {
        return ultimateHotkeyStats.getOrDefault(player.getUniqueId(), true);
    }

    public boolean toggleUltimateHotkey(Player player) {
        boolean newState = !isUltimateHotkeyEnabled(player);
        ultimateHotkeyStats.put(player.getUniqueId(), newState);
        return newState;
    }
}
