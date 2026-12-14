package me.Ic0nic.speedSMP.managers.worldGuard;

import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import com.sk89q.worldguard.session.SessionManager;
import me.Ic0nic.speedSMP.managers.worldGuard.flagHandlers.*;

public class WorldGuardHandler {

    private final StateFlag ultimateFlag;
    private final StateFlag passiveFlag;
    private final StateFlag modifiedSpeedFlag;
    private final StateFlag actionBarFlag;

    public WorldGuardHandler() {
        FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();

        ultimateFlag = registerStateFlag(registry, "allow-speedsmp-ultimate", true);
        passiveFlag = registerStateFlag(registry, "allow-speedsmp-passive", true);
        modifiedSpeedFlag = registerStateFlag(registry, "allow-speedsmp-modified-speed", true);
        actionBarFlag = registerStateFlag(registry, "allow-speedsmp-actionbar", true);
    }

    public boolean areFlagsRegistered() {
        return ultimateFlag != null && passiveFlag != null && modifiedSpeedFlag != null && actionBarFlag != null;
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
        SessionManager sessionManager = WorldGuard.getInstance().getPlatform().getSessionManager();

        sessionManager.registerHandler(new UltimateFlagHandler.Factory(ultimateFlag),null);
        sessionManager.registerHandler(new ModifiedSpeedFlagHandler.Factory(modifiedSpeedFlag),null);
        sessionManager.registerHandler(new PassiveFlagHandler.Factory(passiveFlag),null);
        sessionManager.registerHandler(new ActionBarFlagHandler.Factory(actionBarFlag),null);
    }





}
