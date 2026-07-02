package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class AbilityManager {
    public SpeedSMP plugin;
    public AbilityManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    private final HashMap<Player, PlayerAbilityState> playerAbilityStates = new HashMap<>();



    public PlayerAbilityState getPlayerAbilityState(Player player) {
        return playerAbilityStates.computeIfAbsent(player, (k) -> new PlayerAbilityState(player,plugin));
    }

    public void unRegister(Player player) {
        playerAbilityStates.remove(player);
    }



    public void applySlowness(Player player) {

        getPlayerAbilityState(player).incrementSlowness();

        plugin.dataManager.updatePlayerSpeed(player);

        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.dataManager.updatePlayerSpeed(player), 61L);


    }


    public boolean activateUltimate(Player player) {


        PlayerAbilityState playerAbilityState = getPlayerAbilityState(player);
        if (plugin.dataManager.getPlayerSpeed(player) < plugin.configManager.ultimateLevelRequirement()) return false;
        if (playerAbilityState.isUltimateCooldownActive()) {
            if (playerAbilityState.canChainAttack()) {

                Style.STORM.ultimateAbility(player,plugin);

                return true;
            }
            plugin.sendMessage(player, "<red>Ultimate is in cooldown : " + playerAbilityState.getUltimateCooldownRemaining()+"s left");
            return false;
        }

        if (!plugin.dataManager.getPlayerStyle(player).ultimateAbility(player, plugin)) return false;
        plugin.sendMessage(player,"ULTIMATE ACTIVATED!");
        getPlayerAbilityState(player).setUltimateCooldown();
        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.sendMessage(player,Messages.ULTIMATE_COOLDOWN_ENDED,null),plugin.dataManager.getPlayerStyle(player).cooldown);

        return true;
    }
}