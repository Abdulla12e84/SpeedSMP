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
import org.bukkit.Location;

public class WorldGuardHandler {

    private final StateFlag ultimateFlag;
    private final StateFlag passiveFlag;
    private final StateFlag modifiedSpeedFlag;

    public WorldGuardHandler() {
        FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();

        ultimateFlag = registerStateFlag(registry, "allow-speedsmp-ultimate", true);
        passiveFlag = registerStateFlag(registry, "allow-speedsmp-passive", true);
        modifiedSpeedFlag = registerStateFlag(registry, "allow-speedsmp-modified-speed", true);
    }

    public boolean areFlagsRegistered() {
        return ultimateFlag != null && passiveFlag != null && modifiedSpeedFlag != null;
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

    public boolean isUltimateAllowed(Location location) {
        return isFlagAllowed(location, ultimateFlag);
    }

    public boolean isPassiveAllowed(Location location) {
        return isFlagAllowed(location, passiveFlag);
    }

    public boolean isModifiedSpeedAllowed(Location location) {
        return isFlagAllowed(location, modifiedSpeedFlag);
    }

    private boolean isFlagAllowed(Location location, StateFlag flag) {
        if (flag == null || location == null) return true;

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
