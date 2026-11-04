package me.Ic0nic.speedSMP.enums.abilityHandlers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;


/**
 * Ember Style's {@link AbstractAbilityHandler}
 */
public class EmberAbilityHandler extends AbstractAbilityHandler {
    @Override
    public boolean ultimateAbility(Player player, SpeedSMP plugin) {
        plugin.abilityManager.getPlayerAbilityState(player).doubleSpeedHandler.addDoubleSpeed();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.playSound(player, Sounds.EMBER_ULTIMATE_END);
            plugin.sendMessage(player, Messages.EMBER_ULTIMATE_END, null);

        }, 300L);

        return true;
    }

    @Override
    public void applyPassive(Player player, EntityDamageByEntityEvent event, SpeedSMP plugin) {
        PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);

        if (event.getEntity() == player && player.isSprinting()) {
            playerAbilityState.sprintTrackerHandler.sprintStarted();
        }

        else if (event.getDamager() == player) {

            event.setDamage(event.getDamage() + playerAbilityState.sprintTrackerHandler.getSprintBonusDamage());

            playerAbilityState.sprintTrackerHandler.resetSprint();
        }
    }
}
