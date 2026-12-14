package me.Ic0nic.speedSMP.managers.worldGuard.flagHandlers;

import com.sk89q.worldedit.util.Location;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.session.MoveType;
import com.sk89q.worldguard.session.Session;
import com.sk89q.worldguard.session.handler.FlagValueChangeHandler;
import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public abstract class AbstractFlagHandler extends FlagValueChangeHandler<StateFlag.State> {

    protected AbstractFlagHandler(Session session, StateFlag flag) {
        super(session, flag);

    }

    @Override
    protected void onInitialValue(LocalPlayer player, ApplicableRegionSet set, StateFlag.State value) {
        onChange(player, value == StateFlag.State.ALLOW);
    }
    @Override
    protected boolean onSetValue(LocalPlayer player, Location from, Location to, ApplicableRegionSet toSet, StateFlag.State currentValue, StateFlag.State lastValue, MoveType moveType) {
        onChange(player, currentValue == StateFlag.State.ALLOW);
        return true;
    }
    @Override
    protected boolean onAbsentValue(LocalPlayer player, Location from, Location to, ApplicableRegionSet toSet, StateFlag.State lastValue, MoveType moveType) {
        onChange(player, true);
        return true;
    }


    private void onChange(LocalPlayer LocalPlayer, boolean value) {
        SpeedSMP plugin = SpeedSMP.getInstance();
        if (plugin == null || !plugin.isEnabled()) return;
        Player player = Bukkit.getPlayer(LocalPlayer.getUniqueId());
        onChange(plugin.abilityManager.getPlayerAbilityState(player), value);
    }

    /**
     * method runs when a flag value is changed
     * @param playerAbilityState
     * @param value
     */
    protected abstract void onChange(PlayerAbilityState playerAbilityState, boolean value) ;


}
