package me.Ic0nic.speedSMP.managers;

import me.Ic0nic.speedSMP.SpeedSMP;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class WorldGuardManager {

    private WorldGuardHandler worldGuardHandler;
    private final SpeedSMP plugin;
    private boolean worldGuardEnabled = false;

    public WorldGuardManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    public void registerFlags() {
        if (Bukkit.getPluginManager().getPlugin("WorldGuard") == null) {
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
        worldGuardEnabled = worldGuardHandler != null
                && worldGuardHandler.areFlagsRegistered()
                && Bukkit.getPluginManager().isPluginEnabled("WorldGuard");
    }

    public boolean isWorldGuardEnabled() {
        return worldGuardEnabled;
    }

    public boolean isUltimateAllowed(Player player) {
        if (!worldGuardEnabled) return true;
        return worldGuardHandler.isUltimateAllowed(player.getLocation());
    }

    public boolean isPassiveAllowed(Player player) {
        if (!worldGuardEnabled) return true;
        return worldGuardHandler.isPassiveAllowed(player.getLocation());
    }

    public boolean isPassiveAllowed(Player player, Location location) {
        if (!worldGuardEnabled) return true;
        return worldGuardHandler.isPassiveAllowed(location);
    }

    public boolean isModifiedSpeedAllowed(Player player) {
        if (!worldGuardEnabled) return true;
        return worldGuardHandler.isModifiedSpeedAllowed(player.getLocation());
    }

    public boolean isModifiedSpeedAllowed(Player player, Location location) {
        if (!worldGuardEnabled) return true;
        return worldGuardHandler.isModifiedSpeedAllowed(location);
    }
}
