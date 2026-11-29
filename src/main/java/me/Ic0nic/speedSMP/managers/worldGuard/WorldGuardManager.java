package me.Ic0nic.speedSMP.managers.worldGuard;

import me.Ic0nic.speedSMP.SpeedSMP;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class WorldGuardManager {

    private WorldGuardHandler worldGuardHandler;
    private final SpeedSMP plugin;
    //private boolean worldGuardEnabled = false;

    public WorldGuardManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    public void registerFlags() {
        Plugin worldGuard = plugin.getServer().getPluginManager().getPlugin("WorldGuard");
        if (worldGuard == null || !worldGuard.isEnabled()) {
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
        /*worldGuardEnabled = worldGuardHandler != null
                && worldGuardHandler.areFlagsRegistered()
                && Bukkit.getPluginManager().isPluginEnabled("WorldGuard");*/

        if (worldGuardHandler != null) {
            worldGuardHandler.onEnable();
        }
    }

    /*public boolean isWorldGuardEnabled() {
        return worldGuardEnabled;
    }

    public boolean isUltimateAllowed(Player player) {
        if (!worldGuardEnabled) return true;
        return worldGuardHandler.isUltimateAllowed(player.getLocation());
    }

    public boolean isPassiveAllowed(Player player) {
        return isPassiveAllowed(player.getLocation());
    }

    public boolean isPassiveAllowed(Location location) {
        if (!worldGuardEnabled) return true;
        return worldGuardHandler.isPassiveAllowed(location);
    }

    public boolean isModifiedSpeedAllowed(Player player) {
        return isModifiedSpeedAllowed(player.getLocation());
    }

    public boolean isModifiedSpeedAllowed( Location location) {
        if (!worldGuardEnabled) return true;
        return worldGuardHandler.isModifiedSpeedAllowed(location);
    }*/


    public enum Flag {
        ULTIMATE, PASSIVE, SPEED, ACTIONBAR;
    }

}
