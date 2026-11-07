package me.Ic0nic.speedSMP.enums.abilityHandlers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;


/***
 * This class will have all behavioral methods for style enums
 */
public abstract class AbstractAbilityHandler {

    public Style style;

    public void start(Style style) { this.style = style; }



    public boolean ultimateAbility(Player player, SpeedSMP plugin) {
        return ultimateAbility(plugin.abilityManager.getPlayerAbilityState(player));
    }

    /**
     * Handles using the style's active ability
     * @param playerAbilityState The playerAbilityState that activates the
     * @return If ability has been triggered successfully
     */
    public abstract boolean ultimateAbility(PlayerAbilityState playerAbilityState);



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

    /**
     * Calls when a player attempts throws a projectile
     * @param playerAbilityState The thrower
     * @param event The Projectile event
     */
    public void onAttemptsProjectileLaunch(PlayerAbilityState playerAbilityState, ProjectileLaunchEvent event) {
    }

    /**
     * Calls when a player's style is set to this style or when this style user logs on
     * @param playerAbilityState player's abilityState
     */
    public void onStyleEquip(PlayerAbilityState playerAbilityState) {

    }

    /**
     * Calls when a player's style is set to another style or when this style user logs off
     * @param playerAbilityState player's abilityState
     */
    public void onStyleUnequip(PlayerAbilityState playerAbilityState) {

    }

}
