package me.Ic0nic.speedSMP.managers;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import me.Ic0nic.speedSMP.SpeedSMP;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class WorldGuardManager {

    private final SpeedSMP plugin;
    private boolean worldGuardEnabled = false;

    public static StateFlag ALLOW_ULTIMATE;
    public static StateFlag ALLOW_PASSIVE;
    public static StateFlag ALLOW_MODIFIED_SPEED;

    public WorldGuardManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    public void registerFlags() {
        try {
            Class.forName("com.sk89q.worldguard.WorldGuard");
            FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();

            ALLOW_ULTIMATE = registerStateFlag(registry, "allow-speedsmp-ultimate", true);
            ALLOW_PASSIVE = registerStateFlag(registry, "allow-speedsmp-passive", true);
            ALLOW_MODIFIED_SPEED = registerStateFlag(registry, "allow-speedsmp-modified-speed", true);
        } catch (ClassNotFoundException | NoClassDefFoundError ignored) {
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to register WorldGuard flags: " + e.getMessage());
        }
    }

    private StateFlag registerStateFlag(FlagRegistry registry, String flagName, boolean defaultValue) {
        try {
            StateFlag flag = new StateFlag(flagName, defaultValue);
            registry.register(flag);
            return flag;
        } catch (FlagConflictException e) {
            Flag<?> existing = registry.get(flagName);
            if (existing instanceof StateFlag stateFlag) {
                return stateFlag;
            }
            return null;
        }
    }

    public void onEnable() {
        worldGuardEnabled = Bukkit.getPluginManager().isPluginEnabled("WorldGuard")
                && ALLOW_ULTIMATE != null
                && ALLOW_PASSIVE != null
                && ALLOW_MODIFIED_SPEED != null;
    }

    public boolean isWorldGuardEnabled() {
        return worldGuardEnabled;
    }

    public boolean isUltimateAllowed(Player player) {
        return isFlagAllowed(player.getLocation(), ALLOW_ULTIMATE);
    }

    public boolean isPassiveAllowed(Player player) {
        return isFlagAllowed(player.getLocation(), ALLOW_PASSIVE);
    }

    public boolean isPassiveAllowed(Player player, Location location) {
        return isFlagAllowed(location, ALLOW_PASSIVE);
    }

    public boolean isModifiedSpeedAllowed(Player player) {
        return isFlagAllowed(player.getLocation(), ALLOW_MODIFIED_SPEED);
    }

    public boolean isModifiedSpeedAllowed(Player player, Location location) {
        return isFlagAllowed(location, ALLOW_MODIFIED_SPEED);
    }

    private boolean isFlagAllowed(Location location, StateFlag flag) {
        if (!worldGuardEnabled || flag == null || location == null) return true;

        try {
            RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
            RegionQuery query = container.createQuery();
            ApplicableRegionSet set = query.getApplicableRegions(BukkitAdapter.adapt(location));

            StateFlag.State state = set.queryState(null, flag);
            if (state == StateFlag.State.DENY) return false;

            return set.testState(null, flag);
        } catch (Throwable t) {
            return true;
        }
    }
}
