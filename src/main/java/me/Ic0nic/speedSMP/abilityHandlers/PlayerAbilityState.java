package me.Ic0nic.speedSMP.abilityHandlers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.*;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A playerAbilityState is an object that holds all player related values and methods for a player
 *
 */
public class PlayerAbilityState {
    public static NamespacedKey speedModifierKey;

    public final Player player;
    public final SpeedSMP plugin;

    private int speed;
    private Style style;



    public final AutoDodgeHandler autoDodgeHandler = new AutoDodgeHandler(this);
    public final SlownessStackCounter slowStackCounter = new SlownessStackCounter(this);
    public final SprintTrackerHandler sprintTrackerHandler = new SprintTrackerHandler(this);
    public final DoubleSpeedHandler doubleSpeedHandler = new DoubleSpeedHandler(this);
    public final Cooldown cooldown = new Cooldown(this);

    private int lastChainedAttack = -1;

    public PlayerAbilityState(Player player, SpeedSMP plugin) {
        this.player = player;
        this.plugin = plugin;
        speed = 0;
        style = Style.EMBER;
        style.abilityHandler.onStyleEquip(this);
    }


    /**
     * sets the speed level of player
     *
     * @param speed speed level to be set to
     * @return if the speed level has successfully been changed
     */
    public boolean setSpeed(int speed) {
        if (speed < plugin.configManager.minLevel() || speed > plugin.configManager.maxLevel()) return false;
        this.speed = speed;
        updateSpeed();
        return true;
    }

    /**
     * retrieves player's speed level
     *
     * @return speed level
     */
    public int getSpeed() {
        return speed;
    }

    /**
     * updates player's movement speed attribute according to the player `speed level` and `speedPerLevel`
     *
     */
    public void updateSpeed() {
        AttributeInstance speedAttr = player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speedAttr == null) return;

        speedAttr.removeModifier(PlayerAbilityState.speedModifierKey);
        speedAttr.removeModifier(SlownessStackCounter.slownessModifierKey);
        speedAttr.removeModifier(DoubleSpeedHandler.doubleSpeedKey);

        speedAttr.addModifier(new AttributeModifier(speedModifierKey, plugin.configManager.speedPerLevel() * speed, AttributeModifier.Operation.ADD_SCALAR));
        speedAttr.addModifier(new AttributeModifier(SlownessStackCounter.slownessModifierKey, slowStackCounter.getAppliedSlowness(), AttributeModifier.Operation.ADD_SCALAR));
        if (doubleSpeedHandler.hasDoubleSpeedOn()) {
            speedAttr.addModifier(new AttributeModifier(DoubleSpeedHandler.doubleSpeedKey, 1 , AttributeModifier.Operation.MULTIPLY_SCALAR_1));
        }



        //speedAttr.setBaseValue(0.1* (1 + (plugin.configManager.speedPerLevel() * (speed * (doubleSpeedHandler.hasDoubleSpeedOn()?2:1)))-slowStackCounter.getAppliedSlowness()));
    }


    /**
     * sets the style of player
     *
     * @param style style to be set to
     * @return if the style has successfully been changed
     */
    public boolean setStyle(Style style) {
        this.style.abilityHandler.onStyleUnequip(this);
        this.style = style;
        this.style.abilityHandler.onStyleEquip(this);
        return true;
    }


    /**
     * retrieves player's style
     *
     * @return  player's style
     */
    public Style getStyle() {
        return style;
    }

    /**
     * Rerolls the player's style randomly
     */
    public void rerollStyle() {
        Style style = Style.values()[(new Random()).nextInt(Style.values().length)];
        setStyle(style);
    }





    public boolean canChainAttack() {
        if (lastChainedAttack != cooldown.getUltimateCooldownStart()) return false;
        lastChainedAttack = -1;
        int ultimateCooldownWindow = cooldown.getUltimateCooldown();
        return getStyle() == Style.STORM && ultimateCooldownWindow <= 30 && ultimateCooldownWindow > 5;
    }
    public void setChainAttack(int tick) {
        lastChainedAttack = tick;
    }




    /**
     * attempts to activate player ultimate
     * @return if player ultimate was activated successfully
     */
    public boolean activateUltimate() {

        if (getSpeed() < plugin.configManager.ultimateLevelRequirement()) {
            return false;
        }

        if (cooldown.isUltimateCooldownActive()) {
            if (canChainAttack()) {

                Style.STORM.abilityHandler.ultimateAbility(this);
                return true;
            }
            plugin.sendMessage(player, Messages.ULTIMATE_COOLDOWN, null);
            plugin.playSound(player, Sounds.STILL_COOLDOWN);
            return false;
        }


        Style style = getStyle();
        if (style.abilityHandler.ultimateAbility(this)) {
            plugin.sendMessage(player, style.configData.getUltimateMessage(), null);
        }

        if (plugin.soundsManager != null) {
            plugin.soundsManager.playSound(player, style.configData.getUltimateSound());
        }

        cooldown.setUltimateCooldown();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.sendMessage(player, Messages.ULTIMATE_COOLDOWN_ENDED, null);
            plugin.playSound(player, Sounds.READY_ULTIMATE);
        }, getStyle().configData.getCooldown());

        return true;
    }


    /**
     * Calls when the player attacks another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttack(EntityDamageByEntityEvent event) {
        getStyle().abilityHandler.onAttack(this, event);
    }

    /**
     * Calls when the player get attacked by another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttacked(EntityDamageByEntityEvent event) {
        getStyle().abilityHandler.onAttacked(this, event);
    }

    /**
     * Calls when the player attempts to attack another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttemptsAttack(EntityDamageByEntityEvent event) {
        getStyle().abilityHandler.onAttemptsAttack(this, event);

    }


    /**
     * Calls when the player is attempted to get attacked by another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttemptsAttacked( EntityDamageByEntityEvent event) {
        getStyle().abilityHandler.onAttemptsAttacked(this, event);
    }


    /**
     * Calls when a player attempts throws a projectile and redirects it to the player's style ability handler method
     * @param event The projectile launch event
     */
    public void onAttemptsLaunchProjectile(ProjectileLaunchEvent event) {
        getStyle().abilityHandler.onAttemptsProjectileLaunch(this, event);

    }

    /**
     * Calls when the player leaves. It properly closes the playerAbilityState
     */
    public void onPlayerLeave() {

        style.abilityHandler.onStyleUnequip(this);
    }
}

