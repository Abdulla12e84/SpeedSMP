package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.HashMap;
import java.util.UUID;

public class ActionBarListener implements Listener {

    // المتغير المسؤول عن تشغيل أو إيقاف الأكشن بار من الكوماند
    public static boolean enabled = true;

    private final String SECOND_SYMBOL = "\ue507";
    public static final HashMap<UUID, Integer> debugCooldowns = new HashMap<>();
    private final HashMap<UUID, Double> phantomDodgeTimers = new HashMap<>();
    private int cooldownTickCounter = 0;

    public ActionBarListener(SpeedSMP plugin) {
        new BukkitRunnable() {
            @Override
            public void run() {
                // إذا تم إطفاء الأكشن بار، لا تفعل شيء واخرج من اللوب
                if (!enabled) return;

                String phantomHex = plugin.getConfig().getString("styles.phantom.color", "#3c455c");
                String emberHex = plugin.getConfig().getString("styles.ember.color", "#FFBF00");
                String stormHex = plugin.getConfig().getString("styles.storm.color", "#00A3E0");

                TextColor phantomColor = TextColor.fromHexString(phantomHex != null ? phantomHex : "#3c455c");
                TextColor emberColor = TextColor.fromHexString(emberHex != null ? emberHex : "#FFBF00");
                TextColor stormColor = TextColor.fromHexString(stormHex != null ? stormHex : "#00A3E0");

                cooldownTickCounter++;
                boolean shouldUpdateCooldown = (cooldownTickCounter >= 10);
                if (shouldUpdateCooldown) {
                    cooldownTickCounter = 0;
                }

                for (Player player : Bukkit.getOnlinePlayers()) {
                    Style playerStyle = plugin.dataManager.getPlayerStyle(player);
                    String firstSymbol = getCooldownSymbol(player, shouldUpdateCooldown);
                    String fullIcons = firstSymbol + " " + SECOND_SYMBOL;

                    if (playerStyle == Style.PHANTOM) {
                        double currentDodgeSeconds = 0.0;
                        if (plugin.abilityManager.hasAutoDodge(player)) {
                            if (!phantomDodgeTimers.containsKey(player.getUniqueId())) {
                                phantomDodgeTimers.put(player.getUniqueId(), 5.0);
                            }
                            double timeLeft = phantomDodgeTimers.get(player.getUniqueId());
                            if (timeLeft > 0.0) {
                                currentDodgeSeconds = timeLeft;
                                phantomDodgeTimers.put(player.getUniqueId(), Math.max(0.0, timeLeft - 0.05));
                            }
                        } else {
                            phantomDodgeTimers.remove(player.getUniqueId());
                        }

                        String formattedTime = String.format("%.1f", currentDodgeSeconds);
                        Component phantomText = Component.text("            " + formattedTime + " 🛡    ")
                                .color(phantomColor)
                                .decorate(TextDecoration.BOLD)
                                .append(Component.text("|      " + fullIcons)
                                        .color(phantomColor)
                                        .decoration(TextDecoration.BOLD, false));

                        player.sendActionBar(phantomText);
                    }
                    else if (playerStyle == Style.EMBER) {
                        int sprintCharge = (int) plugin.abilityManager.getSprintBonusDamage(player);
                        Component emberText = Component.text("            " + sprintCharge + " ☄     ")
                                .color(emberColor)
                                .decorate(TextDecoration.BOLD)
                                .append(Component.text("|      " + fullIcons)
                                        .color(emberColor)
                                        .decoration(TextDecoration.BOLD, false));

                        player.sendActionBar(emberText);
                    }
                    else if (playerStyle == Style.STORM) {
                        Component stormText = Component.text("            5 ⚡     ")
                                .color(stormColor)
                                .decorate(TextDecoration.BOLD)
                                .append(Component.text("|      " + fullIcons)
                                        .color(stormColor)
                                        .decoration(TextDecoration.BOLD, false));

                        player.sendActionBar(stormText);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private String getCooldownSymbol(Player player, boolean updatePercentage) {
        String symbol = "\ue491";
        if (debugCooldowns.containsKey(player.getUniqueId())) {
            int cooldownPercentage = debugCooldowns.get(player.getUniqueId());
            if (cooldownPercentage > 0) {
                String[] cooldownIcons = {
                        "\ue492", "\ue493", "\ue494", "\ue495", "\ue496", "\ue497", "\ue498", "\ue499",
                        "\ue500", "\ue501", "\ue502", "\ue503", "\ue504", "\ue505"
                };
                int index = (int) Math.ceil((cooldownPercentage / 100.0) * (cooldownIcons.length - 1));
                index = Math.max(0, Math.min(index, cooldownIcons.length - 1));
                symbol = cooldownIcons[index];
                if (updatePercentage) {
                    debugCooldowns.put(player.getUniqueId(), cooldownPercentage - 10);
                }
            } else {
                debugCooldowns.remove(player.getUniqueId());
            }
        }
        return symbol;
    }
}