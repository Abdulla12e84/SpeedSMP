package me.Ic0nic.speedSMP.managers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.DoubleSpeedHandler;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.SlownessStackCounter;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;


import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class AbilityManager implements Listener {
    public SpeedSMP plugin;

    public AbilityManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    private final HashMap<Player, PlayerAbilityState> playerAbilityStates = new HashMap<>();

    public PlayerAbilityState getPlayerAbilityState(Player player) {

        return playerAbilityStates.computeIfAbsent(player, (key) -> new PlayerAbilityState(key, plugin));
    }

    public Set<Map.Entry<Player, PlayerAbilityState>> getPlayerAbilityStates() {

        return playerAbilityStates.entrySet();
    }

    public void start() {

        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }


    public void register(Player player) {

        playerAbilityStates.put(player, new PlayerAbilityState(player, plugin));

    }

    public void unRegister(Player player) {
        playerAbilityStates.remove(player).onPlayerLeave();;

        AttributeInstance speedAttr = player.getAttribute(Attribute.MOVEMENT_SPEED);

        if (speedAttr == null) return;

        speedAttr.removeModifier(PlayerAbilityState.speedModifierKey);
        speedAttr.removeModifier(SlownessStackCounter.slownessModifierKey);
        speedAttr.removeModifier(DoubleSpeedHandler.doubleSpeedKey);
    }

    public void applySlowness(Player player) {
        getPlayerAbilityState(player).slowStackCounter.incrementSlowness();
        plugin.abilityManager.getPlayerAbilityState(player).updateSpeed();
        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.abilityManager.getPlayerAbilityState(player).updateSpeed(), 61L);
    }

    /**
     * gets a player's playerAbilityState and call its method activateUltimate()
     * @param player player that uses ultimate
     * @return if player has successfully activated his ultimate
     */
    public boolean activateUltimate(Player player) {
        PlayerAbilityState playerAbilityState = getPlayerAbilityState(player);


        return playerAbilityState.activateUltimate();
    }


    /**
     * handles an attempt to activate an Ultimate
     * @param event player swap hand event
     */
    @EventHandler
    public void onAbilityActivate(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (!player.isSneaking()) return;
        if (!plugin.dataManager.isUltimateHotkeyEnabled(player)) return;

        if (activateUltimate(player))
            event.setCancelled(true);
    }

    /**
     * handles when the player starts sprinting and stops
     * @param event Player Toggle Sprint event
     */
    @EventHandler
    public void onPlayerSprint(PlayerToggleSprintEvent event) {
        PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(event.getPlayer());

        if (playerAbilityState.getSpeed() < playerAbilityState.plugin.configManager.passiveLevelRequirement()) return;

        if (event.isSprinting()) {
            playerAbilityState.sprintTrackerHandler.sprintStarted();
        } else
            playerAbilityState.sprintTrackerHandler.sprintEnded();
    }

    /**
     * Handles when an entity attempts to damage another entity
     * @param event The damage event
     */
    @EventHandler
    public void onPlayerAttemptHit(EntityDamageByEntityEvent event) {


        if (event.getEntity() instanceof Player player) {

            PlayerAbilityState victimAbilityState = plugin.abilityManager.getPlayerAbilityState(player);

            if (victimAbilityState.getSpeed() >= plugin.configManager.passiveLevelRequirement()) {
                if (plugin.configManager.countEntitiesHit() || event.getDamager() instanceof Player) {
                    //victimAbilityState.getStyle().abilityHandler.applyPassive(player, event, plugin);
                    victimAbilityState.onAttemptsAttacked(event);
                }
            }
        }
        if (event.getDamager() instanceof Player player) {

            PlayerAbilityState damagerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);

            if (damagerAbilityState.getSpeed() >= plugin.configManager.passiveLevelRequirement()) {

                if (plugin.configManager.countEntitiesHit() || event.getEntity() instanceof Player) {
                    //damagerAbilityState.getStyle().abilityHandler.applyPassive(player, event, plugin);
                    damagerAbilityState.onAttemptsAttack(event);
                }
            }
        }

    }

    /**
     * Handles when an entity damages another entity
     * @param event The damage event
     */
    @EventHandler(priority = EventPriority.MONITOR,  ignoreCancelled = true)
    public void onPlayerHit(EntityDamageByEntityEvent event) {


        if (event.getEntity() instanceof Player player) {

            PlayerAbilityState victimAbilityState = plugin.abilityManager.getPlayerAbilityState(player);

            if (victimAbilityState.getSpeed() >= plugin.configManager.passiveLevelRequirement()) {
                if (plugin.configManager.countEntitiesHit() || event.getDamager() instanceof Player) {
                    //victimAbilityState.getStyle().abilityHandler.applyPassive(player, event, plugin);
                    victimAbilityState.onAttacked(event);
                }
            }
        }
        if (event.getDamager() instanceof Player player) {

            PlayerAbilityState damagerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);

            if (damagerAbilityState.getSpeed() >= plugin.configManager.passiveLevelRequirement()) {

                if (plugin.configManager.countEntitiesHit() || event.getEntity() instanceof Player) {
                    //damagerAbilityState.getStyle().abilityHandler.applyPassive(player, event, plugin);
                    damagerAbilityState.onAttack(event);
                }
            }
        }

    }

    /**
     * Handles when player launches a projectile
     * @param event The projectile launch event
     */
    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player player)) return;

        getPlayerAbilityState(player).onAttemptsLaunchProjectile(event);



    }


}
