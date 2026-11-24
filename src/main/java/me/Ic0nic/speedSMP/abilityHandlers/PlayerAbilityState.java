package me.Ic0nic.speedSMP.abilityHandlers;

import com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent;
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
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;

import java.util.ArrayList;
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
    public final BulwarkTankSlownessHandler bulwarkTankSlownessHandler = new BulwarkTankSlownessHandler(this);
    public final SlimeSizeHandler slimeSizeHandler;
    public final Cooldown cooldown = new Cooldown(this);
    public boolean stormDamageBypass = false;
    public final ArrayList<Zombie> summonedZombies = new ArrayList<>();

    private int lastChainedAttack = -1;
    public Player lastAttackedPlayer;

    public PlayerAbilityState(Player player, SpeedSMP plugin) {
        this.player = player;
        this.plugin = plugin;
        speed = 0;
        style = Style.EMBER;

        slimeSizeHandler = new SlimeSizeHandler(this);
        if (isPassiveUnlocked()) {
            style.abilityHandler.onStyleEquip(this);
        }


    }


    /**
     * sets the speed level of player
     *
     * @param speed speed level to be set to
     * @return if the speed level has successfully been changed
     */
    public boolean setSpeed(int speed) {
        if (speed < plugin.configManager.minLevel() || speed > plugin.configManager.maxLevel()) return false;
        boolean wasPassiveUnlocked = isPassiveUnlocked();
        this.speed = speed;
        updateSpeed();
        updatePassives();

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

    private boolean speedAllowedCached = true;

    public boolean isSpeedAllowedCached() {
        return speedAllowedCached;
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

        speedAllowedCached = plugin.worldGuardManager.isModifiedSpeedAllowed(player);
        if (speedAllowedCached) {
            speedAttr.addModifier(new AttributeModifier(speedModifierKey, plugin.configManager.speedPerLevel() * speed, AttributeModifier.Operation.ADD_SCALAR));
            if (doubleSpeedHandler.hasDoubleSpeedOn()) {
                speedAttr.addModifier(new AttributeModifier(DoubleSpeedHandler.doubleSpeedKey, 1, AttributeModifier.Operation.MULTIPLY_SCALAR_1));
            }
        }
        speedAttr.addModifier(new AttributeModifier(SlownessStackCounter.slownessModifierKey, slowStackCounter.getAppliedSlowness(), AttributeModifier.Operation.ADD_SCALAR));
    }


    private boolean passiveAllowedCached = true;

    public boolean isPassiveAllowedCached() {
        return passiveAllowedCached;
    }

    /**
     * updates player's passive abilities/modifiers according to WorldGuard region permissions and level
     */
    public void updatePassives() {
        boolean shouldBeActive = isPassiveUnlocked() && plugin.worldGuardManager.isPassiveAllowed(player);
        if (shouldBeActive != passiveAllowedCached) {
            passiveAllowedCached = shouldBeActive;
            if (shouldBeActive) {
                style.abilityHandler.onStyleEquip(this);
            } else {
                style.abilityHandler.onStyleUnequip(this);
            }
        }
    }

    /**
     * sets the style of player
     *
     * @param style style to be set to
     * @return if the style has successfully been changed
     */
    public boolean setStyle(Style style) {
        if (passiveAllowedCached && isPassiveUnlocked())
            this.style.abilityHandler.onStyleUnequip(this);
        this.style = style;
        passiveAllowedCached = isPassiveUnlocked() && plugin.worldGuardManager.isPassiveAllowed(player);
        if (passiveAllowedCached)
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

        if (!plugin.worldGuardManager.isUltimateAllowed(player)) {
            if (plugin.executor != null) {
                plugin.executor.sendErrorMessage(player, "You cannot use your ultimate ability in this area!");
            }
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
            if (style.sendAutomaticAbilityMessage)
                plugin.sendMessage(player, style.configData.getUltimateMessage(), null);
        } else {
            return false;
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


    public boolean isPassiveUnlocked() {
        return getSpeed() >= plugin.configManager.passiveLevelRequirement();
    }


    /**
     * Calls when the player attacks another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!isPassiveUnlocked() || !plugin.worldGuardManager.isPassiveAllowed(player)) return;
        getStyle().abilityHandler.onAttack(this, event);
    }

    /**
     * Calls when the player get attacked by another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttacked(EntityDamageByEntityEvent event) {
        if (!isPassiveUnlocked() || !plugin.worldGuardManager.isPassiveAllowed(player)) return;
        getStyle().abilityHandler.onAttacked(this, event);
    }

    /**
     * Calls when the player attempts to attack another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttemptsAttack(EntityDamageByEntityEvent event) {
        if (!isPassiveUnlocked() || !plugin.worldGuardManager.isPassiveAllowed(player)) return;
        getStyle().abilityHandler.onAttemptsAttack(this, event);

    }


    /**
     * Calls when the player is attempted to get attacked by another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttemptsAttacked( EntityDamageByEntityEvent event) {
        if (!isPassiveUnlocked() || !plugin.worldGuardManager.isPassiveAllowed(player)) return;
        getStyle().abilityHandler.onAttemptsAttacked(this, event);
    }


    /**
     * Calls when a player attempts throws a projectile and redirects it to the player's style ability handler method
     * @param event The projectile launch event
     */
    public void onAttemptsLaunchProjectile(ProjectileLaunchEvent event) {
        if (!isPassiveUnlocked() || !plugin.worldGuardManager.isPassiveAllowed(player)) return;
        getStyle().abilityHandler.onAttemptsProjectileLaunch(this, event);

    }

    /**
     * Calls when the player leaves. It properly closes the playerAbilityState
     */
    public void onPlayerLeave() {
        if (!isPassiveUnlocked()) return;
        style.abilityHandler.onStyleUnequip(this);
    }


    /**
     * Calls when a player is attempted to get knockbacked by another player and redirects it to the player's style ability handler method
     * @param event knockback event
     */
    public void onAttemptsKnockbacked(EntityKnockbackByEntityEvent event) {
        if (!isPassiveUnlocked() || !plugin.worldGuardManager.isPassiveAllowed(player)) return;
        style.abilityHandler.onAttemptsKnockbacked(this, event);
    }

}

