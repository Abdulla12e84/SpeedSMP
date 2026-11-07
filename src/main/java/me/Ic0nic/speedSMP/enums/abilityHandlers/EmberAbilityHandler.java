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
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        playerAbilityState.doubleSpeedHandler.addDoubleSpeed();
        Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {
            playerAbilityState.plugin.playSound(playerAbilityState.player, Sounds.EMBER_ULTIMATE_END);
            playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.EMBER_ULTIMATE_END, null);

        }, 300L);

        return true;
    }


    /**
     * resets an ember user sprint when being attacked
     * @param playerAbilityState The victim
     * @param event The damage event
     */
    @Override
    public void onAttacked(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        playerAbilityState.sprintTrackerHandler.resetSprint();
    }

    /**
     * adds the sprint bonus damage and resets the sprint again
     *
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    @Override
    public void onAttemptsAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {

        event.setDamage(event.getDamage() + playerAbilityState.sprintTrackerHandler.getSprintBonusDamage());

        playerAbilityState.sprintTrackerHandler.resetSprint();
    }
}
