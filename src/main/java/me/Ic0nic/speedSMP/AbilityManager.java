package me.Ic0nic.speedSMP;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.HashMap;

public class AbilityManager {
    public SpeedSMP plugin;

    public AbilityManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    private final HashMap<Player, PlayerAbilityState> playerAbilityStates = new HashMap<>();

    public PlayerAbilityState getPlayerAbilityState(Player player) {
        return playerAbilityStates.computeIfAbsent(player, (k) -> new PlayerAbilityState(player, plugin));
    }

    public void applySlowness(Player player) {
        getPlayerAbilityState(player).incrementSlowness();
        plugin.dataManager.updatePlayerSpeed(player);
        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.dataManager.updatePlayerSpeed(player), 61L);
    }

    public boolean activateUltimate(Player player) {
        PlayerAbilityState playerAbilityState = getPlayerAbilityState(player);

        // التحقق من متطلبات المستوى
        if (plugin.dataManager.getPlayerSpeed(player) < plugin.configManager.ultimateLevelRequirement()) {
            return false;
        }

        // التحقق من الكولداون
        if (playerAbilityState.isUltimateCooldownActive()) {
            if (playerAbilityState.canChainAttack()) {
                // تنفيذ قدرة الستورم للـ Chain Attack
                Style.STORM.ultimateAbility(player, plugin);
                return true;
            }
            return false;
        }

        // جلب الستايل الخاص باللاعب وتنفيذ قدرته
        Style style = plugin.dataManager.getPlayerStyle(player);
        if (!style.ultimateAbility(player, plugin)) {
            return false;
        }

        // إرسال الرسالة والصوت المخصصين لكل ستايل
        plugin.sendMessage(player, style.getUltimateMessage(), null);
        plugin.playSound(player, style.getUltimateSound());

        // تفعيل الكولداون
        playerAbilityState.setUltimateCooldown();
        return true;
    }
}