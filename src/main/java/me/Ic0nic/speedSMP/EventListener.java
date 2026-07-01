package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;

public class EventListener implements Listener {
    private SpeedSMP plugin;
    public EventListener(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) { // setting up Players
        Player player = event.getPlayer();
        //player.sendMessage("You have joined the game!, this is speed smp v1.3");
        plugin.dataManager.registerPlayer(player);


    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.dataManager.unRegisterPlayer(player);
        plugin.abilityManager.unRegister(player);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) { // Drops the speed point, or give it to the killer
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        if (plugin.dataManager.getPlayerSpeed(victim) <= plugin.configManager.minLevel()) return;


        if (killer != null && plugin.dataManager.getPlayerSpeed(killer) < plugin.configManager.maxLevel()) {
            plugin.dataManager.setPlayerSpeed(killer, plugin.dataManager.getPlayerSpeed(killer)+1);
            //plugin.sendMessage(killer,"Your new speed level is " + plugin.dataManager.getPlayerSpeed(killer)+".speed");
            plugin.sendMessage(killer,Messages.KILL, null);
        } else {
            victim.getWorld().dropItemNaturally(victim.getLocation(),plugin.createSpeedJar());
        }

        plugin.dataManager.setPlayerSpeed(victim, plugin.dataManager.getPlayerSpeed(victim)-1);
        //plugin.sendMessage(victim,"Your new speed level is " + plugin.dataManager.getPlayerSpeed(victim));
        plugin.sendMessage(victim,Messages.DIE, null);

    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) { // Registers when a speed Jar is used
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR) return;

        ItemStack item = event.getItem();

        if (item.getItemMeta().getPersistentDataContainer().has(plugin.speedPointKey)) { // use speed jar


            Player player = event.getPlayer();
            if (plugin.dataManager.getPlayerSpeed(player) >= plugin.configManager.maxLevel()) return;

            item.setAmount(item.getAmount() - 1);
            player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
            player.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.1);
            plugin.dataManager.setPlayerSpeed(player, plugin.dataManager.getPlayerSpeed(player) + 1);
            //plugin.sendMessage(player,"You have consumed a speed jar, your new level is " + plugin.dataManager.getPlayerSpeed(player));
            plugin.sendMessage(player, Messages.USE_SPEED_JAR, null);

        } else if (item.getItemMeta().getPersistentDataContainer().has(plugin.styleRerollKey)) { // use style Rerolll

            Player player = event.getPlayer();

            item.setAmount(item.getAmount() - 1);
            plugin.dataManager.rerollStyle(player);
            plugin.sendMessage(player,"You have used a style reroll, your new style is " + plugin.dataManager.getPlayerStyle(player));
        }
    }

    // make the hit counter
    //public HashMap<Player, HitCount> hits = new HashMap<>();

    @EventHandler
    public void onPlayerHit(EntityDamageByEntityEvent event) {
        //if (event.getEntity() instanceof Player) return;
        //if (event.getDamager() instanceof Player) return;

        if (event.getEntity() instanceof Player player) {
            if (plugin.dataManager.getPlayerSpeed(player) >= plugin.configManager.passiveLevelRequirement()) {
                if (plugin.configManager.countEntitiesHit() || event.getDamager() instanceof Player)
                    plugin.dataManager.getPlayerStyle(player).applyPassive(player, event, plugin);
            }
        }
        if (event.getDamager() instanceof Player player) {
            //plugin.getLogger().info("player attacks smth");
            if (plugin.dataManager.getPlayerSpeed(player) >= plugin.configManager.passiveLevelRequirement()) {
                //plugin.getLogger().info("enough level for passive");
                if (plugin.configManager.countEntitiesHit() || event.getEntity() instanceof Player) {
                    plugin.dataManager.getPlayerStyle(player).applyPassive(player, event, plugin);
                }
            }
        }



    }

    @EventHandler
    public void onPlayerSprint(PlayerToggleSprintEvent event) {
        if (plugin.dataManager.getPlayerStyle(event.getPlayer()) != Style.EMBER|| plugin.dataManager.getPlayerSpeed(event.getPlayer()) < plugin.configManager.passiveLevelRequirement()) return;
        PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(event.getPlayer());
        if (event.isSprinting()) {
            playerAbilityState.sprintStarted();
        } else
            playerAbilityState.sprintEnded();
    }

    @EventHandler
    public void onAbilityActivate(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        if (plugin.abilityManager.activateUltimate(player))
            event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().title().equals(Component.text("Recipe Speed Jar")) || event.getView().title().equals(Component.text("Recipe Style Reroll")) || event.getView().title().equals(Component.text("\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE000").color(NamedTextColor.WHITE)))
            event.setCancelled(true);
    }

}
