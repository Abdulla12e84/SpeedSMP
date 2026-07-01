package me.Ic0nic.speedSMP;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.InputStreamReader;
import java.util.EnumMap;
import java.util.Map;

public class SoundsManager {
    private final SpeedSMP plugin;
    private FileConfiguration soundsConfig;
    private File soundsFile;
    private final Map<Sounds, BukkitSoundWrapper> soundsMap = new EnumMap<>(Sounds.class);

    public SoundsManager(SpeedSMP plugin) { this.plugin = plugin; }

    public void start() { loadFile(); loadSounds(); }

    public void reload() { soundsConfig = YamlConfiguration.loadConfiguration(soundsFile); loadSounds(); }

    private void loadFile() {
        soundsFile = new File(plugin.getDataFolder(), "sounds.yml");
        if (!soundsFile.exists()) plugin.saveResource("sounds.yml", false);
        soundsConfig = YamlConfiguration.loadConfiguration(soundsFile);
    }

    private void loadSounds() {
        soundsMap.clear();
        YamlConfiguration defaultSoundsConfig = null;
        var resourceStream = plugin.getResource("sounds.yml");
        if (resourceStream != null) defaultSoundsConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(resourceStream));

        for (Sounds soundEnum : Sounds.values()) {
            String path = "sounds." + soundEnum.name();
            String idString = soundsConfig.getString(path + ".id", defaultSoundsConfig != null ? defaultSoundsConfig.getString(path + ".id", "ENTITY_WARDEN_SONIC_BOOM") : "ENTITY_WARDEN_SONIC_BOOM");
            double volume = soundsConfig.getDouble(path + ".volume", defaultSoundsConfig != null ? defaultSoundsConfig.getDouble(path + ".volume", 1.0) : 1.0);
            double pitch = soundsConfig.getDouble(path + ".pitch", defaultSoundsConfig != null ? defaultSoundsConfig.getDouble(path + ".pitch", 1.2) : 1.2);

            Sound bukkitSound = getSoundFromId(idString);
            if (bukkitSound == null) {
                plugin.getLogger().warning("Invalid sound ID: '" + idString + "'. Defaulting to Warden sound.");
                bukkitSound = Sound.ENTITY_WARDEN_SONIC_BOOM;
            }
            soundsMap.put(soundEnum, new BukkitSoundWrapper(bukkitSound, (float) volume, (float) pitch));
        }
    }

    @SuppressWarnings("deprecation")
    private Sound getSoundFromId(String id) {
        try {
            if (id.contains(":")) {
                NamespacedKey key = NamespacedKey.fromString(id.toLowerCase());
                if (key != null) {
                    Sound sound = Registry.SOUNDS.get(key);
                    if (sound != null) return sound;
                }
            }
            return Sound.valueOf(id.toUpperCase().replace(".", "_"));
        } catch (Exception e) { return null; }
    }

    public BukkitSoundWrapper getSoundWrapper(Sounds soundType) { return soundsMap.get(soundType); }

    public void playSound(Player player, Sounds soundType) {
        if (player == null || !player.isOnline()) return;
        BukkitSoundWrapper wrapper = soundsMap.get(soundType);
        if (wrapper != null) player.playSound(player.getLocation(), wrapper.getSound(), wrapper.getVolume(), wrapper.getPitch());
    }

    public static class BukkitSoundWrapper {
        private final Sound sound;
        private final float volume;
        private final float pitch;
        public BukkitSoundWrapper(Sound sound, float volume, float pitch) { this.sound = sound; this.volume = volume; this.pitch = pitch; }
        public Sound getSound() { return sound; }
        public float getVolume() { return volume; }
        public float getPitch() { return pitch; }
    }
}