package me.Ic0nic.speedSMP.listeners;

import io.papermc.paper.datacomponent.DataComponentTypes;
import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;

public class EventListener implements Listener {
    private final SpeedSMP plugin;
    public EventListener(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        if (player.isOp()) {
            plugin.versionManager.sendVersionMessage(player);
            plugin.packetManager.sendPacketMessage(player);
        }
        plugin.abilityManager.register(player);
        plugin.dataManager.registerPlayer(player);

        PlayerAbilityState state = plugin.abilityManager.getPlayerAbilityState(player);
        if (state != null && state.getStyle() != null && state.getStyle().abilityHandler != null) {
            state.getStyle().abilityHandler.onStyleEquip(state);
        }

    }



    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PlayerAbilityState state = plugin.abilityManager.getPlayerAbilityState(player);
        if (state != null && state.getStyle() != null && state.getStyle().abilityHandler != null) {
            state.getStyle().abilityHandler.onStyleUnequip(state);
        }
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
            if (item.hasData(DataComponentTypes.CONSUMABLE)) return;
            onPlayerUseSpeedJar(playerAbilityState,item,player);

        } else if (item.getItemMeta().getPersistentDataContainer().has(plugin.styleRerollKey)) {

            event.setCancelled(true);
            plugin.styleCardListener.open(player, event.getHand());
        }
    }

    @EventHandler
    public void onSpeedJarConsume(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (!item.getItemMeta().getPersistentDataContainer().has(plugin.speedPointKey)) return;
        if (!onPlayerUseSpeedJar(plugin.abilityManager.getPlayerAbilityState(event.getPlayer()), item, event.getPlayer()))
            event.setCancelled(true);
    }

    private boolean onPlayerUseSpeedJar(PlayerAbilityState playerAbilityState, ItemStack item, Player player) {
        if (playerAbilityState.getSpeed() >= plugin.configManager.maxLevel()) return false;

        item.setAmount(item.getAmount() - 1);
        plugin.playSound(player, Sounds.JAR_USE);
        player.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.1);
        playerAbilityState.setSpeed(playerAbilityState.getSpeed()+1);

        plugin.sendMessage(player, Messages.USE_SPEED_JAR, null);
        return true;
    }



    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().title().equals(Component.text("Recipe Speed Jar")) || event.getView().title().equals(Component.text("Recipe Style Reroll")) || event.getView().title().equals(Component.text("\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE000").color(NamedTextColor.WHITE)))
            event.setCancelled(true);
    }

}
