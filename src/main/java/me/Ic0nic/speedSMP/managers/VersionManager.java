package me.Ic0nic.speedSMP.managers;

import me.Ic0nic.speedSMP.SpeedSMP;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class VersionManager {

    private final SpeedSMP plugin;

    private boolean is26_2 = false, is21_9 = true, is26_4 = false;

    public VersionManager(SpeedSMP speedSMP) {
        this.plugin = speedSMP;

        checkVersion();


        if (!is26_2) {
            plugin.getLogger().warning("server version needs to be 26.2+ for some features to work");
        }
    }

    private void checkVersion() {
        plugin.getLogger().info("Detected Version : " + Bukkit.getMinecraftVersion());
        String[] version = Bukkit.getMinecraftVersion().split("\\.");
        if (version.length < 2) {
            plugin.getLogger().warning("could not properly parse the minecraft version, length is " + version.length);
            return;
        }



        int majorV = Integer.parseInt(version[0]), minorV = Integer.parseInt(version[1]);
        if (majorV== 1) return;
        if (majorV > 26) {
            is26_2 = true;
            is26_4 = true;
            return;
        }

        if (minorV == 4) {
            is26_2 = true;
            is26_4 = true;
        } else if (minorV >= 2) {
            is26_2 = true;
        }




    }


    public boolean is26_2() {
        return is26_2;
    }

    public boolean is21_9() {
        return is21_9;
    }
    public boolean is26_4() {
        return  is26_4;
    }

    private final Component versionMessage = MiniMessage.miniMessage().deserialize("<gradient:#12D1E2:#268CE0>SpeedSMP</gradient> <#555555>≫</#555555> This plugin requires 26.2+ for some features to work");
    public void sendVersionMessage(Player player) {
        if (is26_2) return;

        player.sendMessage(versionMessage);
    }
}
