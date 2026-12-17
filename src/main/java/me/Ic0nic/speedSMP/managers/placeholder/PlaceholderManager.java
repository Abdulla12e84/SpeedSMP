package me.Ic0nic.speedSMP.managers.placeholder;

import me.Ic0nic.speedSMP.SpeedSMP;

public class PlaceholderManager {

    private final SpeedSMP plugin;
    private SpeedSMPExpansion expansion;

    public PlaceholderManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI") == null) {
            plugin.getLogger().info("PlaceholderAPI was not found, placeholders are disabled");
            return;
        }

        PlaceholderUtil.setAvailable(true);

        try {
            expansion = new SpeedSMPExpansion(plugin);
            expansion.register();

            plugin.getLogger().info("Found PlaceholderAPI and registered the %speedsmp_...% placeholders");
        } catch (Throwable t) {
            expansion = null;
            plugin.getLogger().warning("This plugin ran into a problem loading the PlaceholderAPI api");
        }
    }

    public void end() {
        PlaceholderUtil.setAvailable(false);
        if (expansion == null) return;

        try {
            expansion.unregister();
        } catch (Throwable ignored) {
        }
        expansion = null;
    }
}
