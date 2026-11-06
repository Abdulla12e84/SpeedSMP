package me.Ic0nic.speedSMP.enums.abilityHandlers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;


/***
 * This class will have all behavioral methods for style enums
 */
public abstract class AbstractAbilityHandler {

    public Style style;

    public void start(Style style) { this.style = style; }

    public abstract boolean ultimateAbility(Player player, SpeedSMP plugin);



    /**
     * Calls when the player attacks another entity
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    public void onAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {

    }

    /**
     * Calls when the player get attacked by another entity
     * @param playerAbilityState The victim
     * @param event The damage event
     */
    public void onAttacked(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {

    }

    /**
     * Calls when the player attempts to attack another entity
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    public void onAttemptsAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {

    }


    /**
     * Calls when the player is attempted to get attacked by another entity
     * @param playerAbilityState The victim
     * @param event The damage event
     */
    public void onAttemptsAttacked(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {

    }
}
