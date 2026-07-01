package me.Ic0nic.speedSMP;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import javax.annotation.Nullable;
import java.io.File;
import java.io.InputStreamReader;
import java.util.HashMap;

public class SoundsManager {
    private final SpeedSMP plugin;
    private FileConfiguration soundsConfig;
    private File soundsFile;
    private HashMap<Messages, String> soundsMap =  new HashMap<>();
    private YamlConfiguration defaultSoundsConfig ;

    public SoundsManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    private void loadFile() {
        plugin.saveResource("sounds.yml", false);
        soundsFile = new File(plugin.getDataFolder(), "sounds.yml");
        soundsConfig = YamlConfiguration.loadConfiguration(soundsFile);
        defaultSoundsConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(plugin.getResource("sounds.yml")));
    }

    private void loadSounds() {
        soundsMap.clear();
        for (Messages sounds : Messages.values()) {
            soundsMap.put(sounds, soundsConfig.getString("sounds." + sounds.name(), defaultSoundsConfig.getString("sounds." + sounds.name())));
        }
    }

    public void start() {
        loadFile();
        loadSounds();
    }

    public Sound getSound(Sounds soundType) {

        return Registry.SOUNDS.get(NamespacedKey.minecraft(soundsMap.get(soundType).toString().toLowerCase()));
    }

    public void reload() {
        soundsConfig = YamlConfiguration.loadConfiguration(soundsFile);
        loadSounds();
    }
}

enum Sounds {
    VIEW, VIEW_OTHER, SET_SPEED, SET_STYLE, WITHDRAW, KILL, DIE, USE_SPEED_JAR, STARTER_STYLE, MAX_SPEED_REACHED, ERROR_MESSAGE, SUCCESS_MESSAGE, ULTIMATE_ACTIVATED, MISSED_ULTIMATE;
}