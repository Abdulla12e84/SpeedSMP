package me.Ic0nic.speedSMP.managers;

import me.Ic0nic.speedSMP.SpeedSMP;
import org.bukkit.Bukkit;

public class VersionManager {

    private final SpeedSMP plugin;

    private boolean is26_2 = false, is21_9 = false;

    public VersionManager(SpeedSMP speedSMP) {
        this.plugin = speedSMP;

        checkVersion();
    }

    private void checkVersion() {
        plugin.getLogger().info("Detected Version : " + Bukkit.getMinecraftVersion());
        String[] version = Bukkit.getMinecraftVersion().split("\\.");
        if (version.length < 2) {
            plugin.getLogger().warning("could not properly parse the minecraft version, length is " + version.length);
            return;
        }
        if (version[0].equals("1"))  {
            if (version[1].equals("21") && Integer.parseInt(version[2]) >= 9) {
                is21_9 = true;
            }
            return;
        }
        if (version[1].equals("1") && version[0].equals("26"))  return;

        is21_9 = true;
        is26_2 = true;
    }


    public boolean is26_2() {
        return is26_2;
    }

    public boolean is21_9() {
        return is21_9;
    }
}
