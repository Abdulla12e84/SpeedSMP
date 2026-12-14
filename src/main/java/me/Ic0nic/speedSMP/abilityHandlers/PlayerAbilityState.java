package me.Ic0nic.speedSMP.abilityHandlers;

import com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent;
import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.*;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.managers.worldGuard.WorldGuardManager;
import me.Ic0nic.speedSMP.enums.abilityHandlers.EmberAbilityHandler;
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
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.util.Random;

/**
 * A playerAbilityState is an object that holds all player related values and methods for a player
 *
 */
public class PlayerAbilityState {
    public static NamespacedKey speedModifierKey;

    public final Player player;
    public final SpeedSMP plugin;

    public final HashMap<WorldGuardManager.Flag, Boolean> flags = new HashMap<>();

    private int speed;
    private Style style;



    public final AutoDodgeHandler autoDodgeHandler = new AutoDodgeHandler(this);
    public final SlownessStackCounter slowStackCounter = new SlownessStackCounter(this);
    public final SprintTrackerHandler sprintTrackerHandler = new SprintTrackerHandler(this);
    public final EmberDataHandler emberDataHandler = new EmberDataHandler(this);
    public final BulwarkTankSlownessHandler bulwarkTankSlownessHandler = new BulwarkTankSlownessHandler(this);
    public final SlimeSizeHandler slimeSizeHandler;
    public final TricksterDataHandler tricksterDataHandler;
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

        flags.put(WorldGuardManager.Flag.ACTIONBAR, true);
        flags.put(WorldGuardManager.Flag.PASSIVE, true);
        flags.put(WorldGuardManager.Flag.ULTIMATE, true);
        flags.put(WorldGuardManager.Flag.SPEED, true);

        slimeSizeHandler = new SlimeSizeHandler(this);
        tricksterDataHandler = new TricksterDataHandler(this);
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
        return setSpeed(speed, true);
    }

    /**
     * sets the speed level of player
     *
     * @param speed  speed level to be set to
     * @param notify whether the passive/ultimate "unlocked" messages may be sent
     *               (false when loading saved data on join)
     * @return if the speed level has successfully been changed
     */
    public boolean setSpeed(int speed, boolean notify) {
        if (speed < plugin.configManager.minLevel() || speed > plugin.configManager.maxLevel()) return false;
        boolean wasPassiveUnlocked = isPassiveUnlocked();
        boolean wasUltimateUnlocked = this.speed >= plugin.configManager.ultimateLevelRequirement();
        this.speed = speed;
        updateSpeed();
        boolean isPassiveUnlocked = isPassiveUnlocked();
        boolean isUltimateUnlocked = this.speed >= plugin.configManager.ultimateLevelRequirement();

        if (wasPassiveUnlocked != isPassiveUnlocked) {
            if (isPassiveUnlocked) {
                style.abilityHandler.onStyleUnequip(this);
                style.abilityHandler.onStyleEquip(this);
                if (notify)
                    plugin.sendMessage(player, Messages.valueOf(style.name() + "_PASSIVE_UNLOCKED"), null);
            } else {
                style.abilityHandler.onStyleUnequip(this);
            }
        }

        if (notify && !wasUltimateUnlocked && isUltimateUnlocked) {
            plugin.sendMessage(player, Messages.valueOf(style.name() + "_ULTIMATE_UNLOCKED"), null);
        }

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
        


        if (flags.get(WorldGuardManager.Flag.SPEED)) {
            speedAttr.addModifier(new AttributeModifier(speedModifierKey, plugin.configManager.speedPerLevel() * speed, AttributeModifier.Operation.ADD_SCALAR));
        }
        speedAttr.addModifier(new AttributeModifier(SlownessStackCounter.slownessModifierKey, slowStackCounter.getAppliedSlowness(), AttributeModifier.Operation.ADD_SCALAR));
    }
        /*if (emberDataHandler.hasSpeedBuffOn()) {
            speedAttr.addModifier(new AttributeModifier(EmberDataHandler.key, 1 , AttributeModifier.Operation.MULTIPLY_SCALAR_1));
        }*/


    private boolean passiveAllowedCached = true;



    /**
     * sets the style of player
     *
     * @param style style to be set to
     * @return if the style has successfully been changed
     */
    public boolean setStyle(Style style) {
        if (isPassiveUnlocked())
            this.style.abilityHandler.onStyleUnequip(this);
        this.style = style;
        if (isPassiveUnlocked())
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
        ArrayList<Style> styles = new ArrayList<>(Arrays.asList(Style.values()));
        styles.removeIf(s -> !s.isEnabled());
        setStyle(styles.get(new Random().nextInt(styles.size())));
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

        if (!flags.get(WorldGuardManager.Flag.ULTIMATE)) {
            if (plugin.executor != null) {
                plugin.executor.sendErrorMessage(player, "You cannot use your ultimate ability in this area!");
            }
            return false;
        }

        if (cooldown.isUltimateCooldownActive()) {
            if (canChainAttack()) {

                Style.STORM.abilityHandler.ultimateAbility(this);
                return true;
            } else if (tricksterDataHandler.isActive()) {
                Style.TRICKSTER.abilityHandler.ultimateAbility(this);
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
        return getSpeed() >= plugin.configManager.passiveLevelRequirement() && flags.get(WorldGuardManager.Flag.PASSIVE);
    }


    /**
     * Calls when the player attacks another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!isPassiveUnlocked()) return;
        getStyle().abilityHandler.onAttack(this, event);
    }

    /**
     * Calls when the player get attacked by another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttacked(EntityDamageByEntityEvent event) {
        if (!isPassiveUnlocked()) return;
        getStyle().abilityHandler.onAttacked(this, event);
    }

    /**
     * Calls when the player attempts to attack another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttemptsAttack(EntityDamageByEntityEvent event) {
        if (!isPassiveUnlocked()) return;
        getStyle().abilityHandler.onAttemptsAttack(this, event);

    }


    /**
     * Calls when the player is attempted to get attacked by another entity and redirects it to the player's style ability handler method
     * @param event The damage event
     */
    public void onAttemptsAttacked( EntityDamageByEntityEvent event) {
        if (!isPassiveUnlocked()) return;
        getStyle().abilityHandler.onAttemptsAttacked(this, event);
    }


    /**
     * Calls when a player attempts throws a projectile and redirects it to the player's style ability handler method
     * @param event The projectile launch event
     */
    public void onAttemptsLaunchProjectile(ProjectileLaunchEvent event) {
        if (!isPassiveUnlocked()) return;
        getStyle().abilityHandler.onAttemptsProjectileLaunch(this, event);

    }

    /**
     * Calls when the player leaves. It properly closes the playerAbilityState
     */
    public void onPlayerLeave() {
        style.abilityHandler.onStyleUnequip(this);
        if (bulwarkTankSlownessHandler.actionBarRefresher != null)
            bulwarkTankSlownessHandler.actionBarRefresher.cancel();

        if (sprintTrackerHandler.gracePeriodTask != null)
            sprintTrackerHandler.gracePeriodTask.cancel();

        if (sprintTrackerHandler.chargeTask != null)
            sprintTrackerHandler.chargeTask.cancel();
    }


    /**
     * Calls when a player is attempted to get knockbacked by another player and redirects it to the player's style ability handler method
     * @param event knockback event
     */
    public void onAttemptsKnockbacked(EntityKnockbackByEntityEvent event) {
        if (!isPassiveUnlocked()) return;
        style.abilityHandler.onAttemptsKnockbacked(this, event);
    }

    /**
     * calls when a flag is changed (WorldGuard plugin support)
     *
     */
    public void changeFlag(WorldGuardManager.Flag flag, boolean value) {
        if (flag == WorldGuardManager.Flag.PASSIVE) {
            boolean wasPassiveUnlocked = isPassiveUnlocked();
            flags.put(flag, value);
            boolean isPassiveUnlocked = isPassiveUnlocked();

            if (isPassiveUnlocked != wasPassiveUnlocked) {
                style.abilityHandler.onStyleUnequip(this);
                if (isPassiveUnlocked) {
                    style.abilityHandler.onStyleEquip(this);
                }
            }
        } else if (flag == WorldGuardManager.Flag.SPEED) {
            flags.put(flag, value);
            updateSpeed();


        }else {
            flags.put(flag, value);
        }




    }

}

