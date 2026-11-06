package me.Ic0nic.speedSMP.abilityHandlers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.AutoDodgeHandler;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.DoubleSpeedHandler;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.SlownessStackCounter;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.SprintTrackerHandler;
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

    private AtomicInteger ultimateCooldown ;
    private int lastChainedAttack = -1;
    public boolean doubleSpeed;

    public PlayerAbilityState(Player player, SpeedSMP plugin) {
        this.player = player;
        this.plugin = plugin;
        doubleSpeed = false;
        speed = 0;
        style = Style.EMBER;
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
        this.style = style;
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



    public void setUltimateCooldown() {
        if (ultimateCooldown == null)
            ultimateCooldown = new AtomicInteger(Bukkit.getCurrentTick());
        else
            ultimateCooldown.set(Bukkit.getCurrentTick());
    }

    public boolean isUltimateCooldownActive() {

        if (ultimateCooldown == null) return false;

        return Bukkit.getCurrentTick()-ultimateCooldown.get() <= getStyle().configData.getCooldown();
    }

    public boolean canChainAttack() {
        if (lastChainedAttack != ultimateCooldown.get()) return false;
        lastChainedAttack = -1;
        int ultimateCooldownWindow = getUltimateCooldown();
        return getStyle() == Style.STORM && ultimateCooldownWindow <= 30 && ultimateCooldownWindow > 5;
    }
    public void setChainAttack(int tick) {
        lastChainedAttack = tick;
    }

    public int getUltimateCooldown() {
        if (ultimateCooldown == null) return 1201;

        return Bukkit.getCurrentTick()-ultimateCooldown.get();
    }

    public double getUltimateCooldownRemaining() {
        if (ultimateCooldown == null) return 0;
        return Math.floor((getStyle().configData.getCooldown()-(Bukkit.getCurrentTick()-ultimateCooldown.get()))/2.)/10;
    }

    /**
     * attempts to activate player ultimate
     * @return if player ultimate was activated successfully
     */
    public boolean activateUltimate() {

        if (getSpeed() < plugin.configManager.ultimateLevelRequirement()) {
            return false;
        }

        if (isUltimateCooldownActive()) {
            if (canChainAttack()) {

                Style.STORM.abilityHandler.ultimateAbility(player, plugin);
                return true;
            }
            plugin.sendMessage(player, Messages.ULTIMATE_COOLDOWN, null);
            plugin.playSound(player, Sounds.STILL_COOLDOWN);
            return false;
        }


        Style style = getStyle();
        if (style.abilityHandler.ultimateAbility(player, plugin)) {
            plugin.sendMessage(player, style.configData.getUltimateMessage(), null);
        }

        if (plugin.soundsManager != null) {
            plugin.soundsManager.playSound(player, style.configData.getUltimateSound());
        }

        setUltimateCooldown();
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
    public void onAttack( EntityDamageByEntityEvent event) {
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
}

