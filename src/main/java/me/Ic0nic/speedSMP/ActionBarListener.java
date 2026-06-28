package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class ActionBarListener implements Listener {

    public static boolean enabled = true;

    public static final HashMap<UUID, Integer> debugCooldowns = new HashMap<>();
    private final HashMap<UUID, Double> phantomDodgeTimers = new HashMap<>();
    private int cooldownTickCounter = 0;

    public ActionBarListener(SpeedSMP plugin) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!enabled) return;

                cooldownTickCounter++;
                boolean shouldUpdateCooldown = (cooldownTickCounter >= 10);
                if (shouldUpdateCooldown) {
                    cooldownTickCounter = 0;
                }

                // جلب متطلبات المستويات من ملف config.yml الأساسي
                PlayerAbilityState playerAbilityState;

                for (Player player : Bukkit.getOnlinePlayers()) {
                    playerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);
                    Style playerStyle = plugin.dataManager.getPlayerStyle(player);

                    int speedLevel = plugin.dataManager.getPlayerSpeed(player);
                    String romanSpeed = convertToRoman(speedLevel);

                    // فحص الحالات بشكل منفصل
                    boolean hasCooldown = debugCooldowns.containsKey(player.getUniqueId()) && debugCooldowns.get(player.getUniqueId()) > 0;
                    boolean isPassiveReady = (speedLevel >= plugin.configManager.passiveLevelRequirement());
                    boolean hasRequiredLevelForAbility = (speedLevel >= plugin.configManager.ultimateLevelRequirement());
                    boolean isAbilityReady = hasRequiredLevelForAbility && !hasCooldown;

                    // =========================================================
                    // [1] PHANTOM Style Section
                    // =========================================================
                    if (playerStyle == Style.PHANTOM) {
                        double currentDodgeSeconds = 0.0;
                        if (playerAbilityState.hasAutoDodge()) {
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

                        String selectedFormat;
                        if (!isPassiveReady) {
                            selectedFormat = plugin.getActionBarConfig().getString("styles.phantom.inactive-passive-format");
                        } else if (!hasRequiredLevelForAbility) {
                            // ينتقل هنا فقط إذا كان ليفل اللاعب أقل من المطلوب للقدرة
                            selectedFormat = plugin.getActionBarConfig().getString("styles.phantom.inactive-ability-format");
                        } else {
                            // يستعمل الفورمات العادي حتى لو كان الكول داون يشتغل (الديباج شغال)
                            selectedFormat = plugin.getActionBarConfig().getString("styles.phantom.format");
                        }

                        if (selectedFormat == null) selectedFormat = "%speed% | %dodge_time% %passive_icon% | %cooldown_icons% %ability_icon%";

                        String passiveIcon = plugin.getActionBarConfig().getString("styles.phantom.icons.passive_icon", "🛡");
                        String activeAbilityIcon = plugin.getActionBarConfig().getString("styles.phantom.icons.active_ability", "\ue507");
                        String inactiveAbilityIcon = plugin.getActionBarConfig().getString("styles.phantom.icons.inactive_ability", "\ue508");
                        String inactiveCooldownIcon = plugin.getActionBarConfig().getString("styles.phantom.icons.inactive_cooldown", "\ue490");
                        String chargedCooldownIcon = plugin.getActionBarConfig().getString("styles.phantom.icons.charged_cooldown", "\ue509");

                        String cooldownIcon = hasCooldown ? getStyleCooldownSymbol(player, plugin, "styles.phantom", shouldUpdateCooldown)
                                : (hasRequiredLevelForAbility ? chargedCooldownIcon : inactiveCooldownIcon);
                        String abilityIcon = isAbilityReady ? activeAbilityIcon : inactiveAbilityIcon;

                        String finalBarText = selectedFormat
                                .replace("%speed%", romanSpeed)
                                .replace("%dodge_time%", formattedTime)
                                .replace("%passive_icon%", passiveIcon)
                                .replace("%cooldown_icons%", cooldownIcon)
                                .replace("%ability_icon%", abilityIcon);

                        player.sendActionBar(MiniMessage.miniMessage().deserialize(finalBarText));
                    }
                    // =========================================================
                    // [2] EMBER Style Section
                    // =========================================================
                    else if (playerStyle == Style.EMBER) {
                        int sprintCharge = (int) playerAbilityState.getSprintBonusDamage();

                        String selectedFormat;
                        if (!isPassiveReady) {
                            selectedFormat = plugin.getActionBarConfig().getString("styles.ember.inactive-passive-format");
                        } else if (!hasRequiredLevelForAbility) {
                            selectedFormat = plugin.getActionBarConfig().getString("styles.ember.inactive-ability-format");
                        } else {
                            selectedFormat = plugin.getActionBarConfig().getString("styles.ember.format");
                        }

                        if (selectedFormat == null) selectedFormat = "%speed% | %charge% %passive_icon% | %cooldown_icons% %ability_icon%";

                        String passiveIcon = plugin.getActionBarConfig().getString("styles.ember.icons.passive_icon", "☄");
                        String activeAbilityIcon = plugin.getActionBarConfig().getString("styles.ember.icons.active_ability", "\ue507");
                        String inactiveAbilityIcon = plugin.getActionBarConfig().getString("styles.ember.icons.inactive_ability", "\ue508");
                        String inactiveCooldownIcon = plugin.getActionBarConfig().getString("styles.ember.icons.inactive_cooldown", "\ue490");
                        String chargedCooldownIcon = plugin.getActionBarConfig().getString("styles.ember.icons.charged_cooldown", "\ue509");

                        String cooldownIcon = hasCooldown ? getStyleCooldownSymbol(player, plugin, "styles.ember", shouldUpdateCooldown)
                                : (hasRequiredLevelForAbility ? chargedCooldownIcon : inactiveCooldownIcon);
                        String abilityIcon = isAbilityReady ? activeAbilityIcon : inactiveAbilityIcon;

                        String finalBarText = selectedFormat
                                .replace("%speed%", romanSpeed)
                                .replace("%charge%", String.valueOf(sprintCharge))
                                .replace("%passive_icon%", passiveIcon)
                                .replace("%cooldown_icons%", cooldownIcon)
                                .replace("%ability_icon%", abilityIcon);

                        player.sendActionBar(MiniMessage.miniMessage().deserialize(finalBarText));
                    }
                    // =========================================================
                    // [3] STORM Style Section
                    // =========================================================
                    else if (playerStyle == Style.STORM) {
                        String selectedFormat;
                        if (!isPassiveReady) {
                            selectedFormat = plugin.getActionBarConfig().getString("styles.storm.inactive-passive-format");
                        } else if (!hasRequiredLevelForAbility) {
                            selectedFormat = plugin.getActionBarConfig().getString("styles.storm.inactive-ability-format");
                        } else {
                            selectedFormat = plugin.getActionBarConfig().getString("styles.storm.format");
                        }

                        if (selectedFormat == null) selectedFormat = "%speed% | %slowness% %passive_icon% | %cooldown_icons% %ability_icon%";

                        String passiveIcon = plugin.getActionBarConfig().getString("styles.storm.icons.passive_icon", "⚡");
                        String activeAbilityIcon = plugin.getActionBarConfig().getString("styles.storm.icons.active_ability", "\ue507");
                        String inactiveAbilityIcon = plugin.getActionBarConfig().getString("styles.storm.icons.inactive_ability", "\ue508");
                        String inactiveCooldownIcon = plugin.getActionBarConfig().getString("styles.storm.icons.inactive_cooldown", "\ue490");
                        String chargedCooldownIcon = plugin.getActionBarConfig().getString("styles.storm.icons.charged_cooldown", "\ue509");

                        String trueSlownessIcon = plugin.getActionBarConfig().getString("styles.storm.icons.true_slowness_icon", "❄");
                        String falseSlownessIcon = plugin.getActionBarConfig().getString("styles.storm.icons.false_slowness_icon", "❌");

                        boolean hasSlownessEffect = player.hasPotionEffect(PotionEffectType.SLOWNESS);
                        String slownessDisplay = hasSlownessEffect ? trueSlownessIcon : falseSlownessIcon;

                        String cooldownIcon = hasCooldown ? getStyleCooldownSymbol(player, plugin, "styles.storm", shouldUpdateCooldown)
                                : (hasRequiredLevelForAbility ? chargedCooldownIcon : inactiveCooldownIcon);
                        String abilityIcon = isAbilityReady ? activeAbilityIcon : inactiveAbilityIcon;

                        String finalBarText = selectedFormat
                                .replace("%speed%", romanSpeed)
                                .replace("%slowness%", slownessDisplay)
                                .replace("%passive_icon%", passiveIcon)
                                .replace("%cooldown_icons%", cooldownIcon)
                                .replace("%ability_icon%", abilityIcon);

                        player.sendActionBar(MiniMessage.miniMessage().deserialize(finalBarText));
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private String getStyleCooldownSymbol(Player player, SpeedSMP plugin, String stylePath, boolean updatePercentage) {
        List<String> cooldownIcons = plugin.getActionBarConfig().getStringList(stylePath + ".cooldown-animation");

        if (cooldownIcons.isEmpty()) {
            return "\ue491";
        }

        String symbol = cooldownIcons.get(cooldownIcons.size() - 1);

        if (debugCooldowns.containsKey(player.getUniqueId())) {
            int cooldownPercentage = debugCooldowns.get(player.getUniqueId());

            if (cooldownPercentage > 0) {
                double factor = cooldownPercentage / 100.0;
                int index = (int) (factor * (cooldownIcons.size() - 1));
                index = Math.max(0, Math.min(index, cooldownIcons.size() - 1));

                symbol = cooldownIcons.get(index);

                if (updatePercentage) {
                    debugCooldowns.put(player.getUniqueId(), cooldownPercentage - 10);
                }
            } else {
                debugCooldowns.remove(player.getUniqueId());
            }
        }
        return symbol;
    }

    private String convertToRoman(int number) {
        if (number <= 0) return "0";
        String[] initials = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        if (number < initials.length) {
            return initials[number];
        }
        return String.valueOf(number);
    }
}