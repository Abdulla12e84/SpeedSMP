package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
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

        plugin.dataManager.registerPlayer(player);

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

        if (plugin.dataManager.getPlayerSpeed(victim) <= plugin.configManager.minLevel()) return;

        if (killer != null && plugin.dataManager.getPlayerSpeed(killer) < plugin.configManager.maxLevel()) {
            plugin.dataManager.setPlayerSpeed(killer, plugin.dataManager.getPlayerSpeed(killer)+1);

            plugin.sendMessage(killer,Messages.KILL, null);
        } else {
            victim.getWorld().dropItemNaturally(victim.getLocation(),plugin.createSpeedJar());
        }

        plugin.dataManager.setPlayerSpeed(victim, plugin.dataManager.getPlayerSpeed(victim)-1);

        plugin.sendMessage(victim,Messages.DIE, null);

    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR) return;

        ItemStack item = event.getItem();
        if (item == null) return;

        if (item.getItemMeta().getPersistentDataContainer().has(plugin.speedPointKey)) {

            Player player = event.getPlayer();
            if (plugin.dataManager.getPlayerSpeed(player) >= plugin.configManager.maxLevel()) return;

            item.setAmount(item.getAmount() - 1);
            plugin.playSound(player, Sounds.JAR_USE);
            player.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.1);
            plugin.dataManager.setPlayerSpeed(player, plugin.dataManager.getPlayerSpeed(player) + 1);

            plugin.sendMessage(player, Messages.USE_SPEED_JAR, null);

        } else if (item.getItemMeta().getPersistentDataContainer().has(plugin.styleRerollKey)) {

            Player player = event.getPlayer();

            item.setAmount(item.getAmount() - 1);
            plugin.dataManager.rerollStyle(player);
            plugin.sendMessage(player, Messages.USE_STYLE_REROLL, null);
        }
    }

    @EventHandler
    public void onPlayerHit(EntityDamageByEntityEvent event) {

        if (event.getEntity() instanceof Player player) {
            if (plugin.dataManager.getPlayerSpeed(player) >= plugin.configManager.passiveLevelRequirement()) {
                if (plugin.configManager.countEntitiesHit() || event.getDamager() instanceof Player)
                    plugin.dataManager.getPlayerStyle(player).applyPassive(player, event, plugin);
            }
        }
        if (event.getDamager() instanceof Player player) {

            if (plugin.dataManager.getPlayerSpeed(player) >= plugin.configManager.passiveLevelRequirement()) {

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
        if (!plugin.dataManager.isUltimateHotkeyEnabled(player)) return;

        if (plugin.abilityManager.activateUltimate(player))
            event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().title().equals(Component.text("Recipe Speed Jar")) || event.getView().title().equals(Component.text("Recipe Style Reroll")) || event.getView().title().equals(Component.text("\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE000").color(NamedTextColor.WHITE)))
            event.setCancelled(true);
    }

}
