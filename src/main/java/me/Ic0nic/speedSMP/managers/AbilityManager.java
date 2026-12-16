package me.Ic0nic.speedSMP.managers;

import com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent;
import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.BulwarkTankSlownessHandler;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.SlownessStackCounter;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.abilityHandlers.EmberAbilityHandler;
import me.Ic0nic.speedSMP.enums.abilityHandlers.SlimeAbilityHandler;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;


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
        playerAbilityStates.remove(player).onPlayerLeave();

        AttributeInstance speedAttr = player.getAttribute(Attribute.MOVEMENT_SPEED);

        if (speedAttr == null) return;

        speedAttr.removeModifier(PlayerAbilityState.speedModifierKey);
        speedAttr.removeModifier(SlownessStackCounter.slownessModifierKey);
        speedAttr.removeModifier(EmberAbilityHandler.key);
        speedAttr.removeModifier(BulwarkTankSlownessHandler.key);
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
        if (!plugin.dataManager.isUltimateHotkeyEnabled(player)) return;
        if (!player.isSneaking()) return;
        event.setCancelled(true);
        activateUltimate(player);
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


    /**
     * Handles when a player knockbacks another player
     * @param event The knockback event
     */
    @EventHandler
    public void onPlayerAttemptsKnockBackPlayer(EntityKnockbackByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;


        getPlayerAbilityState(victim).onAttemptsKnockbacked(event);
    }

    /**
     * detects when a trickster gets invisibilty or not
     * @param event
     */
    @EventHandler
    public void onPlayerPotionEffect(EntityPotionEffectEvent event) {
        PotionEffectType type = event.getNewEffect() != null ? event.getNewEffect().getType() : event.getOldEffect().getType();
        if (type != PotionEffectType.INVISIBILITY) return;

        if (!(((EntityEvent)event).getEntity() instanceof Player player)) return;
        PlayerAbilityState victimAbilityState = plugin.abilityManager.getPlayerAbilityState(player);
        if (victimAbilityState.getStyle() != Style.TRICKSTER) return;
        if (!victimAbilityState.isPassiveUnlocked()) return;

        plugin.packetManager.refreshArmor(victimAbilityState);
        plugin.actionBarListener.refreshActionBar(victimAbilityState);

    }

    /**
     * prevents zombies from targeting their summoner
     * @param event
     */
    @EventHandler
    public void onEntityTarget(EntityTargetLivingEntityEvent event) {
        if (!(event.getEntity() instanceof Zombie zombie)) return;

        String uuid = zombie.getPersistentDataContainer().get(((SlimeAbilityHandler) Style.SLIME.abilityHandler).key, PersistentDataType.STRING);
        if (uuid == null) return;

        org.bukkit.entity.LivingEntity target = event.getTarget();
        if (target == null) return; // zombie is dropping its target

        Player owner = Bukkit.getPlayer(java.util.UUID.fromString(uuid));
        if (owner != null) {
            org.bukkit.entity.LivingEntity allowed = getPlayerAbilityState(owner).slimeTarget;
            if (allowed != null && allowed.isValid() && allowed.getUniqueId().equals(target.getUniqueId())) return;
        }

        event.setCancelled(true);
    }

    /**
     * Tracks who the owner of slime zombies attacked or got attacked by, and sends the zombies after them
     * @param event the damage event
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSlimeCombat(EntityDamageByEntityEvent event) {
        SlimeAbilityHandler slime = (SlimeAbilityHandler) Style.SLIME.abilityHandler;

        org.bukkit.entity.LivingEntity attacker = null;
        if (event.getDamager() instanceof org.bukkit.entity.LivingEntity living) {
            attacker = living;
        } else if (event.getDamager() instanceof org.bukkit.entity.Projectile projectile
                && projectile.getShooter() instanceof org.bukkit.entity.LivingEntity shooter) {
            attacker = shooter;
        }

        // the owner attacked something
        if (attacker instanceof Player owner && event.getEntity() instanceof org.bukkit.entity.LivingEntity victim) {
            PlayerAbilityState state = getPlayerAbilityState(owner);
            if (!state.summonedZombies.isEmpty() && !slime.isOwnZombieOrOwner(state, victim)) {
                slime.setTarget(state, victim);
            }
        }

        // the owner got attacked by something
        if (attacker != null && event.getEntity() instanceof Player owner) {
            PlayerAbilityState state = getPlayerAbilityState(owner);
            if (!state.summonedZombies.isEmpty() && !slime.isOwnZombieOrOwner(state, attacker)) {
                slime.setTarget(state, attacker);
            }
        }
    }

    /**
     * Removes leftover slime ultimate zombies when their chunk loads
     */
    @org.bukkit.event.EventHandler
    public void onEntitiesLoad(org.bukkit.event.world.EntitiesLoadEvent event) {
        NamespacedKey slimeKey = ((SlimeAbilityHandler) Style.SLIME.abilityHandler).key;
        for (org.bukkit.entity.Entity entity : event.getEntities()) {
            if (entity instanceof Zombie zombie
                    && zombie.getPersistentDataContainer().has(slimeKey, PersistentDataType.STRING)) {
                zombie.remove();
            }
        }
    }
}