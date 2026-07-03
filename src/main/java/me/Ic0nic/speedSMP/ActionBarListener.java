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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class ActionBarListener implements Listener {

    public SpeedSMP plugin;
    public static boolean enabled = true;

    private static final HashMap<UUID, ActionBarDisplay> lastCycleMessage = new HashMap<>();
    private final HashMap<UUID, Double> phantomDodgeTimers = new HashMap<>();
    private int cooldownTickCounter = 0;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    // تعريف ملف الأكشن بار الجديد ومتغيراته
    private File actionBarFile;
    FileConfiguration actionBarConfig;
    YamlConfiguration defaultActionBarConfig;


    private final StyleData phantomStyleData, stormStyleData, emberStyleData;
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

    public void     start() {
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
                    boolean hasCooldown = playerAbilityState.isUltimateCooldownActive();
                    boolean isPassiveReady = (speedLevel >= plugin.configManager.passiveLevelRequirement());
                    boolean hasRequiredLevelForAbility = (speedLevel >= plugin.configManager.ultimateLevelRequirement());
                    boolean isAbilityReady = hasRequiredLevelForAbility && !hasCooldown;


                    StyleData styleData = phantomStyleData;
                    if (playerStyle == Style.STORM) {
                        styleData = stormStyleData;
                    } else if (playerStyle == Style.EMBER) {
                        styleData = emberStyleData;
                    }


                    String selectedFormat;
                    if (!isPassiveReady) {
                        selectedFormat = styleData.INACTIVE_PASSIVE_FORMAT;
                    } else if (!hasRequiredLevelForAbility) {
                        // ينتقل هنا فقط إذا كان ليفل اللاعب أقل من المطلوب للقدرة
                        selectedFormat = styleData.INACTIVE_ABILITY_FORMAT;
                    } else {
                        // يستعمل الفورمات العادي حتى لو كان الكول داون يشتغل (الديباج شغال)
                        selectedFormat = styleData.FORMAT;
                    }

                    if (selectedFormat == null) {
                        selectedFormat = "%speed% | %passive_num% %passive_icon% | %cooldown_icons% %ability_icon%";
                    }

                    String passiveNum="";


                    if (playerStyle == Style.PHANTOM) {
                        double currentDodgeSeconds = 0.0;
                        if (playerAbilityState.hasAutoDodge()) {
                            if (!phantomDodgeTimers.containsKey(player.getUniqueId())) {
                                phantomDodgeTimers.put(player.getUniqueId(), 5.0);
                            }
                            double timeLeft = phantomDodgeTimers.get(player.getUniqueId());
                            if (timeLeft > 0.0) {
                                currentDodgeSeconds = timeLeft;
                                phantomDodgeTimers.put(player.getUniqueId(), Math.max(0.0, timeLeft - 0.1));
                            }
                        } else {
                            phantomDodgeTimers.remove(player.getUniqueId());
                        }

                        passiveNum = String.format("%.1f", currentDodgeSeconds);
                    } else if (playerStyle == Style.EMBER) {
                        passiveNum = String.valueOf((int) playerAbilityState.getSprintBonusDamage());
                    } else if (playerStyle == Style.STORM) {
                        int slownessLevel = playerAbilityState.getLastSlowedPlayerEffect();
                        passiveNum = slownessLevel >0 ? slownessLevel+"" : falseSlownessIcon;
                    }

                    String passiveIcon = styleData.PASSIVE_ICON;
                    String activeAbilityIcon = styleData.ACTIVE_ABILITY;
                    String inactiveAbilityIcon = styleData.INACTIVE_ABILITY;
                    String inactiveCooldownIcon = styleData.INACTIVE_COOLDOWN;
                    String chargedCooldownIcon = styleData.CHARGED_COOLDOWN;

                    String cooldownIcon = hasCooldown ? getStyleCooldownSymbol(playerStyle,playerAbilityState, styleData.COOLDOWN_ANIMATIONS, shouldUpdateCooldown)
                            : (hasRequiredLevelForAbility ? chargedCooldownIcon : inactiveCooldownIcon);
                    String abilityIcon = isAbilityReady ? activeAbilityIcon : inactiveAbilityIcon;

                    String finalBarText = selectedFormat
                            .replace("%speed%", romanSpeed)
                            .replace("%passive_num%", passiveNum)
                            .replace("%passive_icon%", passiveIcon)
                            .replace("%cooldown_icons%", cooldownIcon)
                            .replace("%ability_icon%", abilityIcon);

                    ActionBarDisplay lastCycle = lastCycleMessage.get(player.getUniqueId());
                    if (lastCycle == null || !lastCycle.format().equals(finalBarText)) {
                        lastCycle = new ActionBarDisplay(finalBarText, miniMessage.deserialize(finalBarText));
                        lastCycleMessage.put(player.getUniqueId(), lastCycle);
                    }

                    player.sendActionBar(lastCycle.display());
                }
            }
        }.runTaskTimer(plugin, 0L, plugin.configManager.actionBarUpdate());
    }

    private String getStyleCooldownSymbol(Style style, PlayerAbilityState PAS, List<String> cooldownIcons, boolean updatePercentage) {

        if (cooldownIcons.isEmpty()) {
            return "\ue491";
        }
        double ticksPassed = PAS.getUltimateCooldown();

        double percentage = 1-  (ticksPassed/style.cooldown);

        int index = (int)Math.floor(percentage * cooldownIcons.size());

        index = Math.clamp(index, 0, cooldownIcons.size()-1);
        return cooldownIcons.get(index);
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
        COOLDOWN_ANIMATIONS = actionBarListener.actionBarConfig.getStringList(prefix + ".cooldown-animation");
        if (COOLDOWN_ANIMATIONS.isEmpty()) {
            COOLDOWN_ANIMATIONS = actionBarListener.defaultActionBarConfig.getStringList(prefix + ".cooldown-animation");
        }
    }
}

record ActionBarDisplay(String format, Component display) {}