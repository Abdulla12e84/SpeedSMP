package me.Ic0nic.speedSMP.managers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.EnumMap;
import java.util.Map;

public class SoundsManager {
    private final SpeedSMP plugin;
    private FileConfiguration soundsConfig;
    private YamlConfiguration defaultSoundsConfig;
    private File soundsFile;
    private final Map<Sounds, BukkitSoundWrapper> soundsMap = new EnumMap<>(Sounds.class);

    public SoundsManager(SpeedSMP plugin) { this.plugin = plugin; }

    public void start() { loadFile(); loadSounds(); }
    public void reload() { loadFile(); loadSounds(); }

    private void loadFile() {
        soundsFile = new File(plugin.getDataFolder(), "sounds.yml");
        if (!soundsFile.exists()) plugin.saveResource("sounds.yml", false);
        soundsConfig = YamlConfiguration.loadConfiguration(soundsFile);
        defaultSoundsConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(plugin.getResource("sounds.yml")));

        soundsConfig.setDefaults(defaultSoundsConfig);
        soundsConfig.options().copyDefaults(true);
        try {
            soundsConfig.save(soundsFile);
        } catch (IOException exception) {
            plugin.getLogger().warning("failed to save default keys for sounds.yml");
        }
    }

    private void loadSounds() {
        soundsMap.clear();
        for (Sounds soundEnum : Sounds.values()) {

            String path = "sounds." + soundEnum.name();
            String idString = soundsConfig.getString(path + ".id", "ENTITY_WARDEN_SONIC_BOOM");
            double volume = soundsConfig.getDouble(path + ".volume", 1.0);
            double pitch = soundsConfig.getDouble(path + ".pitch", 1.2);
            boolean isPrivate = soundsConfig.getBoolean(path + ".isPrivate", false);

            Sound bukkitSound = getSoundFromId(idString);
            soundsMap.put(soundEnum, new BukkitSoundWrapper(bukkitSound, (float) volume, (float) pitch, isPrivate));



            plugin.getLogger().info("Loaded sound: " + soundEnum.name() + " with ID: " + idString + " (private: " + isPrivate + ")");
        }
    }

    private Sound getSoundFromId(String id) {
        try {

            String formattedId = id.toLowerCase().replace(".", "_");
            NamespacedKey key = NamespacedKey.minecraft(formattedId);
            Sound sound = Registry.SOUNDS.get(key);
            if (sound != null) return sound;

            NamespacedKey rawKey = NamespacedKey.minecraft(id.toLowerCase());
            Sound rawSound = Registry.SOUNDS.get(rawKey);
            if (rawSound != null) return rawSound;
            return Sound.ENTITY_EXPERIENCE_ORB_PICKUP;
        } catch (Exception e) {
            return Sound.ENTITY_EXPERIENCE_ORB_PICKUP;
        }
    }

    public BukkitSoundWrapper getSoundWrapper(Sounds soundType) { return soundsMap.get(soundType); }

    public void playSound(Player player, Sounds soundType) {
        if (player == null || !player.isOnline()) return;
        BukkitSoundWrapper wrapper = soundsMap.get(soundType);
        if (wrapper == null) return;

        if (wrapper.isPrivate()) {

            player.playSound(player.getLocation(), wrapper.getSound(), wrapper.getVolume(), wrapper.getPitch());
        } else {

            player.getWorld().playSound(player.getLocation(), wrapper.getSound(), wrapper.getVolume(), wrapper.getPitch());
        }
    }

    public static class BukkitSoundWrapper {
        private final Sound sound;
        private final float volume;
        private final float pitch;
        private final boolean isPrivate;

        public BukkitSoundWrapper(Sound sound, float volume, float pitch, boolean isPrivate) {
            this.sound = sound;
            this.volume = volume;
            this.pitch = pitch;
            this.isPrivate = isPrivate;
        }

        public Sound getSound() { return sound; }
        public float getVolume() { return volume; }
        public float getPitch() { return pitch; }
        public boolean isPrivate() { return isPrivate; }
    }
}

