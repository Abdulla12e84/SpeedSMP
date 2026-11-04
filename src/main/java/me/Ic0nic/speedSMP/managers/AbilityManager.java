package me.Ic0nic.speedSMP.managers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class AbilityManager {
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


    public void register(Player player) {

        playerAbilityStates.put(player, new PlayerAbilityState(player, plugin));
    }

    public void unRegister(Player player) {
        playerAbilityStates.remove(player);
    }

    public void applySlowness(Player player) {
        getPlayerAbilityState(player).slowStackCounter.incrementSlowness();
        plugin.abilityManager.getPlayerAbilityState(player).updateSpeed();
        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.abilityManager.getPlayerAbilityState(player).updateSpeed(), 61L);
    }

    public boolean activateUltimate(Player player) {
        PlayerAbilityState playerAbilityState = getPlayerAbilityState(player);

        if (plugin.abilityManager.getPlayerAbilityState(player).getSpeed() < plugin.configManager.ultimateLevelRequirement()) {
            return false;
        }

        if (playerAbilityState.isUltimateCooldownActive()) {
            if (playerAbilityState.canChainAttack()) {

                Style.STORM.abilityHandler.ultimateAbility(player, plugin);
                return true;
            }
            plugin.sendMessage(player, Messages.ULTIMATE_COOLDOWN, null);
            plugin.playSound(player, Sounds.STILL_COOLDOWN);
            return false;
        }


        Style style = playerAbilityState.getStyle();
        if (style.abilityHandler.ultimateAbility(player, plugin)) {
            plugin.sendMessage(player, style.configData.getUltimateMessage(), null);
        }

        if (plugin.soundsManager != null) {
            plugin.soundsManager.playSound(player, style.configData.getUltimateSound());
        }

        playerAbilityState.setUltimateCooldown();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.sendMessage(player, Messages.ULTIMATE_COOLDOWN_ENDED, null);
            plugin.playSound(player, Sounds.READY_ULTIMATE);
        }, playerAbilityState.getStyle().configData.getCooldown());

        return true;
    }
}
