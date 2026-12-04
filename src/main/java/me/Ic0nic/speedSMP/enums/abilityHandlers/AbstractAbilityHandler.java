package me.Ic0nic.speedSMP.enums.abilityHandlers;

import com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent;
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
     * This method is called when
     *
     *  - this style's user logs on with passive unlocked
     *
     *  - a player's style is set to this style with passive unlocked
     *
     *  - a player unlocks the passive by gaining speed
     *
     * @param playerAbilityState player's abilityState
     */
    public void onStyleEquip(PlayerAbilityState playerAbilityState) {

    }

    /**
     * This method is called when
     *
     *  - this style's user logs off (even if passive is locked)
     *
     *  - a player's style is set to a different style with passive unlocked
     *
     *  - a player's passive is locked by losing speed
     * @param playerAbilityState player's abilityState
     */
    public void onStyleUnequip(PlayerAbilityState playerAbilityState) {

    }

    /**
     * Calls when a player is attempted to get knockbacked by another player
     * @param playerAbilityState Victim
     * @param event knockback event
     */
    public void onAttemptsKnockbacked(PlayerAbilityState playerAbilityState, EntityKnockbackByEntityEvent event) {

    }

    /**
     * produces the passive number that is displayed in actionbar
     * @param playerAbilityState
     * @return
     */
    public String getPassiveDisplay(PlayerAbilityState playerAbilityState) {
        return "";
    }
}
