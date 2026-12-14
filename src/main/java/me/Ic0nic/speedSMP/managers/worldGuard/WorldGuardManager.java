package me.Ic0nic.speedSMP.managers.worldGuard;

import me.Ic0nic.speedSMP.SpeedSMP;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class WorldGuardManager {

    private WorldGuardHandler worldGuardHandler;
    private final SpeedSMP plugin;
    private Plugin worldGuard;
    //private boolean worldGuardEnabled = false;

    public WorldGuardManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    public void registerFlags() {
        worldGuard = plugin.getServer().getPluginManager().getPlugin("WorldGuard");
        if (worldGuard == null) {
            plugin.getLogger().info("WorldGuard was not found, region flags are disabled");
            return;
        }

        try {
            worldGuardHandler = new WorldGuardHandler();

            plugin.getLogger().info("Found WorldGuard and loaded its API");
        } catch (Throwable t) {
            plugin.getLogger().warning("This plugin ran into a problem loading the WorldGuard api");
        }
    }

    public void onEnable() {
        if (worldGuardHandler != null && worldGuard.isEnabled()) {
            worldGuardHandler.onEnable();
        }
    }



    public enum Flag {
        ULTIMATE, PASSIVE, SPEED, ACTIONBAR;
    }

}
