package me.Ic0nic.speedSMP.listeners;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

public class EventListener implements Listener {
    private SpeedSMP plugin;
    public EventListener(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        plugin.abilityManager.register(player);
        plugin.dataManager.registerPlayer(player);

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                PlayerAbilityState state = plugin.abilityManager.getPlayerAbilityState(player);
                state.updateSpeed();
                state.updatePassives();
            }
        });
    }

    @EventHandler
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if (!plugin.worldGuardManager.isWorldGuardEnabled()) return;
        Player player = event.getPlayer();
        Location to = event.getTo();
        if (to == null) return;
        boolean fromSpeedAllowed = plugin.worldGuardManager.isModifiedSpeedAllowed(player, event.getFrom());
        boolean toSpeedAllowed = plugin.worldGuardManager.isModifiedSpeedAllowed(player, to);
        boolean fromPassiveAllowed = plugin.worldGuardManager.isPassiveAllowed(player, event.getFrom());
        boolean toPassiveAllowed = plugin.worldGuardManager.isPassiveAllowed(player, to);

        if (fromSpeedAllowed != toSpeedAllowed || fromPassiveAllowed != toPassiveAllowed) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (player.isOnline()) {
                    PlayerAbilityState state = plugin.abilityManager.getPlayerAbilityState(player);
                    if (fromSpeedAllowed != toSpeedAllowed) state.updateSpeed();
                    if (fromPassiveAllowed != toPassiveAllowed) state.updatePassives();
                }
            });
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                PlayerAbilityState state = plugin.abilityManager.getPlayerAbilityState(player);
                state.updateSpeed();
                state.updatePassives();
            }
        });
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.dataManager.unRegisterPlayer(player);
        plugin.abilityManager.unRegister(player);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        PlayerAbilityState victimAbilityState = plugin.abilityManager.getPlayerAbilityState(victim);

        if (victimAbilityState.getSpeed() <= plugin.configManager.minLevel()) return;

        PlayerAbilityState killerAbilityState = plugin.abilityManager.getPlayerAbilityState(killer);

        if (killer != null && killerAbilityState.getSpeed() < plugin.configManager.maxLevel()) {
            killerAbilityState.setSpeed( killerAbilityState.getSpeed()+1);

            plugin.sendMessage(killer, Messages.KILL, null);
        } else {
            victim.getWorld().dropItemNaturally(victim.getLocation(),plugin.createSpeedJar());
        }

        victimAbilityState.setSpeed( victimAbilityState.getSpeed()-1);

        plugin.sendMessage(victim,Messages.DIE, null);

    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR) return;

        ItemStack item = event.getItem();
        if (item == null) return;

        Player player = event.getPlayer();

        PlayerAbilityState playerAbilityState =  plugin.abilityManager.getPlayerAbilityState(player);

        if (item.getItemMeta().getPersistentDataContainer().has(plugin.speedPointKey)) {



            if (playerAbilityState.getSpeed() >= plugin.configManager.maxLevel()) return;

            item.setAmount(item.getAmount() - 1);
            plugin.playSound(player, Sounds.JAR_USE);
            player.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.1);
            playerAbilityState.setSpeed(playerAbilityState.getSpeed()+1);

            plugin.sendMessage(player, Messages.USE_SPEED_JAR, null);

        } else if (item.getItemMeta().getPersistentDataContainer().has(plugin.styleRerollKey)) {


            item.setAmount(item.getAmount() - 1);
            playerAbilityState.rerollStyle();
            plugin.sendMessage(player, Messages.USE_STYLE_REROLL, null);
        }
    }

    /*@EventHandler
    public void onPlayerHit(EntityDamageByEntityEvent event) {


        if (event.getEntity() instanceof Player player) {

            PlayerAbilityState victimAbilityState = plugin.abilityManager.getPlayerAbilityState(player);

            if (victimAbilityState.getSpeed() >= plugin.configManager.passiveLevelRequirement()) {
                if (plugin.configManager.countEntitiesHit() || event.getDamager() instanceof Player)
                    victimAbilityState.getStyle().abilityHandler.applyPassive(player, event, plugin);
            }
        }
        if (event.getDamager() instanceof Player player) {

            PlayerAbilityState damagerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);

            if (damagerAbilityState.getSpeed() >= plugin.configManager.passiveLevelRequirement()) {

                if (plugin.configManager.countEntitiesHit() || event.getEntity() instanceof Player) {
                    damagerAbilityState.getStyle().abilityHandler.applyPassive(player, event, plugin);
                }
            }
        }

    }*/


    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().title().equals(Component.text("Recipe Speed Jar")) || event.getView().title().equals(Component.text("Recipe Style Reroll")) || event.getView().title().equals(Component.text("\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE000").color(NamedTextColor.WHITE)))
            event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!event.hasChangedBlock()) return;
        if (!plugin.worldGuardManager.isWorldGuardEnabled()) return;

        Player player = event.getPlayer();
        boolean fromSpeedAllowed = plugin.worldGuardManager.isModifiedSpeedAllowed(player, event.getFrom());
        boolean toSpeedAllowed = plugin.worldGuardManager.isModifiedSpeedAllowed(player, event.getTo());
        boolean fromPassiveAllowed = plugin.worldGuardManager.isPassiveAllowed(player, event.getFrom());
        boolean toPassiveAllowed = plugin.worldGuardManager.isPassiveAllowed(player, event.getTo());

        if (fromSpeedAllowed != toSpeedAllowed || fromPassiveAllowed != toPassiveAllowed) {
            PlayerAbilityState state = plugin.abilityManager.getPlayerAbilityState(player);
            if (fromSpeedAllowed != toSpeedAllowed) state.updateSpeed();
            if (fromPassiveAllowed != toPassiveAllowed) state.updatePassives();
        }
    }
}
