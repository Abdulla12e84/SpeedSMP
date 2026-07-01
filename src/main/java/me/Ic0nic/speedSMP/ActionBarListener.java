package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class ActionBarListener implements Listener {

    public SpeedSMP plugin;
    public static boolean enabled = true;

    public static final HashMap<UUID, Integer> debugCooldowns = new HashMap<>();
    private final HashMap<UUID, Double> phantomDodgeTimers = new HashMap<>();
    private int cooldownTickCounter = 0;

    // تعريف ملف الأكشن بار الجديد ومتغيراته
    private File actionBarFile;
    FileConfiguration actionBarConfig;
    YamlConfiguration defaultActionBarConfig;


    public StyleData phantomStyleData, stormStyleData, emberStyleData;
    private String trueSlownessIcon, falseSlownessIcon;

    public ActionBarListener(SpeedSMP plugin) {
        this.plugin = plugin;

        // إنشاء وحفظ ملف actionbar.yml الجديد تلقائياً
        createActionBarConfig();

        phantomStyleData = new StyleData(Style.PHANTOM,this);
        stormStyleData = new StyleData(Style.STORM,this);
        emberStyleData = new StyleData(Style.EMBER,this);
        defaultActionBarConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(plugin.getResource("actionbar.yml")));
        reloadActionBarConfig();
    }

    // ====================================================================
    // 🛠️ نظام إدارة ملف actionbar.yml المخصص
    // ====================================================================

    // دالة لإنشاء ملف الأكشن بار بنسخه من الـ resources إذا لم يكن موجوداً
    private void createActionBarConfig() {
        actionBarFile = new File(plugin.getDataFolder(), "actionbar.yml");

        if (!actionBarFile.exists()) {
            actionBarFile.getParentFile().mkdirs();
            // سيقوم بنسخ الملف المجهز مسبقاً داخل مجلد resources في مشروعك
            plugin.saveResource("actionbar.yml", false);
        }

        actionBarConfig = YamlConfiguration.loadConfiguration(actionBarFile);
    }

    // دالة جلب بيانات ملف الـ actionbar.yml للاستخدام في الأكشن بار أو الكوماندات


    // دالة لحفظ الملف في حال عدلت على إعداداته من داخل اللعبة
    public void saveActionBarConfig() {  // useless method
        try {
            actionBarConfig.save(actionBarFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save actionbar.yml!");
        }
    }

    // دالة لعمل ريلود للملف عند كتابة أمر الـ reload
    public void reloadActionBarConfig() {
        if (actionBarFile == null) {
            actionBarFile = new File(plugin.getDataFolder(), "actionbar.yml");
        }
        actionBarConfig = YamlConfiguration.loadConfiguration(actionBarFile);
        phantomStyleData.load();
        stormStyleData.load();
        emberStyleData.load();
        trueSlownessIcon = actionBarConfig.getString("styles.storm.icons.true_slowness_icon", "❄");
        falseSlownessIcon = actionBarConfig.getString("styles.storm.icons.false_slowness_icon", "❌");
    }

    // ====================================================================

    public void start() {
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
                            selectedFormat = phantomStyleData.INACTIVE_PASSIVE_FORMAT;
                        } else if (!hasRequiredLevelForAbility) {
                            // ينتقل هنا فقط إذا كان ليفل اللاعب أقل من المطلوب للقدرة
                            selectedFormat = phantomStyleData.INACTIVE_ABILITY_FORMAT;
                        } else {
                            // يستعمل الفورمات العادي حتى لو كان الكول داون يشتغل (الديباج شغال)
                            selectedFormat = phantomStyleData.FORMAT;
                        }

                        if (selectedFormat == null) selectedFormat = "%speed% | %dodge_time% %passive_icon% | %cooldown_icons% %ability_icon%";

                        String passiveIcon = phantomStyleData.PASSIVE_ICON;
                        String activeAbilityIcon = phantomStyleData.ACTIVE_ABILITY;
                        String inactiveAbilityIcon = phantomStyleData.INACTIVE_ABILITY;
                        String inactiveCooldownIcon = phantomStyleData.INACTIVE_COOLDOWN;
                        String chargedCooldownIcon = phantomStyleData.CHARGED_COOLDOWN;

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
                            selectedFormat = emberStyleData.INACTIVE_PASSIVE_FORMAT;
                        } else if (!hasRequiredLevelForAbility) {
                            // ينتقل هنا فقط إذا كان ليفل اللاعب أقل من المطلوب للقدرة
                            selectedFormat = emberStyleData.INACTIVE_ABILITY_FORMAT;
                        } else {
                            // يستعمل الفورمات العادي حتى لو كان الكول داون يشتغل (الديباج شغال)
                            selectedFormat = emberStyleData.FORMAT;
                        }

                        if (selectedFormat == null) selectedFormat = "%speed% | %charge% %passive_icon% | %cooldown_icons% %ability_icon%";

                        String passiveIcon = emberStyleData.PASSIVE_ICON;
                        String activeAbilityIcon = emberStyleData.ACTIVE_ABILITY;
                        String inactiveAbilityIcon = emberStyleData.INACTIVE_ABILITY;
                        String inactiveCooldownIcon = emberStyleData.INACTIVE_COOLDOWN;
                        String chargedCooldownIcon = emberStyleData.CHARGED_COOLDOWN;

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
                            selectedFormat = stormStyleData.INACTIVE_PASSIVE_FORMAT;
                        } else if (!hasRequiredLevelForAbility) {
                            // ينتقل هنا فقط إذا كان ليفل اللاعب أقل من المطلوب للقدرة
                            selectedFormat = stormStyleData.INACTIVE_ABILITY_FORMAT;
                        } else {
                            // يستعمل الفورمات العادي حتى لو كان الكول داون يشتغل (الديباج شغال)
                            selectedFormat = stormStyleData.FORMAT;
                        }

                        if (selectedFormat == null) selectedFormat = "%speed% | %slowness% %passive_icon% | %cooldown_icons% %ability_icon%";

                        String passiveIcon = stormStyleData.PASSIVE_ICON;
                        String activeAbilityIcon = stormStyleData.ACTIVE_ABILITY;
                        String inactiveAbilityIcon = stormStyleData.INACTIVE_ABILITY;
                        String inactiveCooldownIcon = stormStyleData.INACTIVE_COOLDOWN;
                        String chargedCooldownIcon = stormStyleData.CHARGED_COOLDOWN;

                        int slownessLevel = playerAbilityState.getLastSlowedPlayerEffect();
                        String slownessDisplay = slownessLevel >0 ? trueSlownessIcon : falseSlownessIcon;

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
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private String getStyleCooldownSymbol(Player player, SpeedSMP plugin, String stylePath, boolean updatePercentage) {
        List<String> cooldownIcons = actionBarConfig.getStringList(stylePath + ".cooldown-animation");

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

class StyleData {

    public String PASSIVE_ICON,ACTIVE_ABILITY,INACTIVE_ABILITY,INACTIVE_COOLDOWN,CHARGED_COOLDOWN, FORMAT, INACTIVE_PASSIVE_FORMAT,INACTIVE_ABILITY_FORMAT;
    public List<String> COOLDOWN_ANIMATIONS;
    private final Style style;
    private final ActionBarListener actionBarListener;
    public StyleData(Style style, ActionBarListener listener) {
        this.style = style;
        this.actionBarListener = listener;
    }

    public void load() {
        String prefix = "styles."+style.toString().toLowerCase();
        PASSIVE_ICON = actionBarListener.actionBarConfig.getString(prefix + ".icons.passive_icon", actionBarListener.defaultActionBarConfig.getString(prefix + ".passive_icon"));

        ACTIVE_ABILITY = actionBarListener.actionBarConfig.getString(prefix + ".icons.active_ability", actionBarListener.defaultActionBarConfig.getString(prefix + ".icons.active_ability"));
        INACTIVE_ABILITY = actionBarListener.actionBarConfig.getString(prefix + ".icons.inactive_ability", actionBarListener.defaultActionBarConfig.getString(prefix + ".icons.inactive_ability"));
        INACTIVE_COOLDOWN = actionBarListener.actionBarConfig.getString(prefix + ".icons.inactive_cooldown", actionBarListener.defaultActionBarConfig.getString(prefix + ".icons.inactive_cooldown"));
        CHARGED_COOLDOWN = actionBarListener.actionBarConfig.getString(prefix + ".icons.charged_cooldown", actionBarListener.defaultActionBarConfig.getString(prefix + ".icons.charged_cooldown"));
        FORMAT = actionBarListener.actionBarConfig.getString(prefix + ".format", actionBarListener.defaultActionBarConfig.getString(prefix + ".format"));
        INACTIVE_PASSIVE_FORMAT = actionBarListener.actionBarConfig.getString(prefix + ".inactive-passive-format",actionBarListener.defaultActionBarConfig.getString(prefix + ".inactive-passive-format"));
        INACTIVE_ABILITY_FORMAT = actionBarListener.actionBarConfig.getString(prefix + ".inactive-ability-format",actionBarListener.defaultActionBarConfig.getString(prefix + ".inactive-ability-format"));
        COOLDOWN_ANIMATIONS = actionBarListener.actionBarConfig.getStringList(prefix + ".cooldown-animations");
    }
}