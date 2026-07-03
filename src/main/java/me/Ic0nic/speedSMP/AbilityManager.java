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
        // التصحيح: أضفنا (k -> ...) لاستقبال المفتاح (اللاعب)
        return playerAbilityStates.computeIfAbsent(player, (key) -> new PlayerAbilityState(key, plugin));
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
            plugin.sendMessage(player, "<red>Ultimate is in cooldown : " + playerAbilityState.getUltimateCooldownRemaining()+"s left");
            return false;
        }

        // جلب الستايل الخاص باللاعب وتنفيذ قدرته
        Style style = plugin.dataManager.getPlayerStyle(player);
        if (!style.ultimateAbility(player, plugin)) {
            return false;
        }

        // إرسال الرسالة والصوت المخصصين لكل ستايل
        plugin.sendMessage(player, style.getUltimateMessage(), null);

        // تعديل: استخدام الـ soundsManager مباشرة كما هو موجود في SpeedSMP.java الخاص بك
        if (plugin.soundsManager != null) {
            plugin.soundsManager.playSound(player, style.getUltimateSound());
        }

        // تفعيل الكولداون
        playerAbilityState.setUltimateCooldown();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            plugin.sendMessage(player, Messages.ULTIMATE_COOLDOWN_ENDED, null);
        }, plugin.dataManager.getPlayerStyle(player).cooldown);

        return true;
    }
}