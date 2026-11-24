package me.Ic0nic.speedSMP.listeners;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.records.ActionBarDisplay;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class ActionBarListener {

    public SpeedSMP plugin;
    public static boolean enabled = true;

    private static final HashMap<UUID, ActionBarDisplay> lastCycleMessage = new HashMap<>();
    private final HashMap<UUID, Double> phantomDodgeTimers = new HashMap<>();
    private int cooldownTickCounter = 0;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    private File actionBarFile;
    FileConfiguration actionBarConfig;
    YamlConfiguration defaultActionBarConfig;

    private final StyleData phantomStyleData, stormStyleData, emberStyleData, chronoStyleData, bulwarkStyleData, confuserStyleData, slimeStyleData, tricksterStyleData, leaperStyleData;
    private String trueSlownessIcon, falseSlownessIcon;

    public ActionBarListener(SpeedSMP plugin) {
        this.plugin = plugin;

        createActionBarConfig();

        phantomStyleData = new StyleData(Style.PHANTOM,this);
        stormStyleData = new StyleData(Style.STORM,this);
        emberStyleData = new StyleData(Style.EMBER,this);
        chronoStyleData = new StyleData(Style.CHRONO, this);
        confuserStyleData = new StyleData(Style.CONFUSER, this);
        bulwarkStyleData = new StyleData(Style.BULWARK, this);
        slimeStyleData = new StyleData(Style.SLIME, this);
        tricksterStyleData = new StyleData(Style.TRICKSTER, this);
        leaperStyleData = new StyleData(Style.LEAPER, this);
        defaultActionBarConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(plugin.getResource("actionbar.yml")));
        reloadActionBarConfig();
    }

    private void createActionBarConfig() {
        actionBarFile = new File(plugin.getDataFolder(), "actionbar.yml");

        if (!actionBarFile.exists()) {
            actionBarFile.getParentFile().mkdirs();

            plugin.saveResource("actionbar.yml", false);
        }

        actionBarConfig = YamlConfiguration.loadConfiguration(actionBarFile);
    }

    public void saveActionBarConfig() {
        try {
            actionBarConfig.save(actionBarFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save actionbar.yml!");
        }
    }

    public void reloadActionBarConfig() {
        if (actionBarFile == null) {
            actionBarFile = new File(plugin.getDataFolder(), "actionbar.yml");
        }
        actionBarConfig = YamlConfiguration.loadConfiguration(actionBarFile);
        phantomStyleData.load();
        stormStyleData.load();
        emberStyleData.load();
        chronoStyleData.load();
        confuserStyleData.load();
        bulwarkStyleData.load();
        slimeStyleData.load();
        tricksterStyleData.load();
        leaperStyleData.load();

        trueSlownessIcon = actionBarConfig.getString("styles.storm.icons.true_slowness_icon", "❄");
        falseSlownessIcon = actionBarConfig.getString("styles.storm.icons.false_slowness_icon", "❌");
    }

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

                PlayerAbilityState playerAbilityState;

                for (Player player : Bukkit.getOnlinePlayers()) {
                    playerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);
                    if (plugin.worldGuardManager.isWorldGuardEnabled()) {
                        boolean speedAllowed = plugin.worldGuardManager.isModifiedSpeedAllowed(player);
                        if (speedAllowed != playerAbilityState.isSpeedAllowedCached()) {
                            playerAbilityState.updateSpeed();
                        }
                        boolean passiveAllowed = plugin.worldGuardManager.isPassiveAllowed(player);
                        if (passiveAllowed != playerAbilityState.isPassiveAllowedCached()) {
                            playerAbilityState.updatePassives();
                        }
                    }
                    Style playerStyle = playerAbilityState.getStyle();

                    int speedLevel = playerAbilityState.getSpeed();
                    String romanSpeed = convertToRoman(speedLevel);

                    boolean hasCooldown = playerAbilityState.cooldown.isUltimateCooldownActive();
                    boolean isPassiveReady = (speedLevel >= plugin.configManager.passiveLevelRequirement());
                    boolean hasRequiredLevelForAbility = (speedLevel >= plugin.configManager.ultimateLevelRequirement());
                    boolean isAbilityReady = hasRequiredLevelForAbility && !hasCooldown;

                    StyleData styleData = phantomStyleData;
                    if (playerStyle == Style.STORM) {
                        styleData = stormStyleData;
                    } else if (playerStyle == Style.EMBER) {
                        styleData = emberStyleData;
                    } else if (playerStyle == Style.CHRONO) {
                        styleData = chronoStyleData;
                    } else if (playerStyle == Style.CONFUSER) {
                        styleData = confuserStyleData;
                    } else if (playerStyle == Style.BULWARK) {
                        styleData = bulwarkStyleData;
                    } else if (playerStyle == Style.SLIME) {
                        styleData = slimeStyleData;
                    } else if (playerStyle == Style.TRICKSTER) {
                        styleData = tricksterStyleData;
                    } else if (playerStyle == Style.LEAPER) {
                        styleData = leaperStyleData;
                    }

                    String selectedFormat;
                    if (!isPassiveReady) {
                        selectedFormat = styleData.INACTIVE_PASSIVE_FORMAT;
                    } else if (!hasRequiredLevelForAbility) {

                        selectedFormat = styleData.INACTIVE_ABILITY_FORMAT;
                    } else {

                        selectedFormat = styleData.FORMAT;
                    }

                    if (selectedFormat == null) {
                        selectedFormat = "%speed% | %passive_num% %passive_icon% | %cooldown_icons% %ability_icon%";
                    }

                    String passiveNum="";

                    if (playerStyle == Style.PHANTOM) {
                        double currentDodgeSeconds = 0.0;
                        if (playerAbilityState.autoDodgeHandler.hasAutoDodge()) {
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
                        passiveNum = String.valueOf((int) playerAbilityState.sprintTrackerHandler.getSprintBonusDamage());
                    } else if (playerStyle == Style.STORM) {
                        int slownessLevel = playerAbilityState.slowStackCounter.getLastSlowedPlayerEffect();
                        passiveNum = slownessLevel >0 ? slownessLevel+"" : falseSlownessIcon;
                    }

                    String passiveIcon = styleData.PASSIVE_ICON != null ? styleData.PASSIVE_ICON : "";
                    String activeAbilityIcon = styleData.ACTIVE_ABILITY != null ? styleData.ACTIVE_ABILITY : "";
                    String inactiveAbilityIcon = styleData.INACTIVE_ABILITY != null ? styleData.INACTIVE_ABILITY : "";
                    String inactiveCooldownIcon = styleData.INACTIVE_COOLDOWN != null ? styleData.INACTIVE_COOLDOWN : "";
                    String chargedCooldownIcon = styleData.CHARGED_COOLDOWN != null ? styleData.CHARGED_COOLDOWN : "";

                    String cooldownIcon = hasCooldown ? getStyleCooldownSymbol(playerStyle,playerAbilityState, styleData.COOLDOWN_ANIMATIONS, shouldUpdateCooldown)
                            : (hasRequiredLevelForAbility ? chargedCooldownIcon : inactiveCooldownIcon);
                    if (cooldownIcon == null) cooldownIcon = "";
                    String abilityIcon = isAbilityReady ? activeAbilityIcon : inactiveAbilityIcon;
                    if (abilityIcon == null) abilityIcon = "";
                    if (passiveNum == null) passiveNum = "";
                    if (romanSpeed == null) romanSpeed = "";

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
        double ticksPassed = PAS.cooldown.getUltimateCooldown();

        double percentage = 1-  (ticksPassed/style.configData.getCooldown());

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
        PASSIVE_ICON = actionBarListener.actionBarConfig.getString(prefix + ".icons.passive_icon", actionBarListener.defaultActionBarConfig.getString(prefix + ".icons.passive_icon", ""));
        if (PASSIVE_ICON == null) PASSIVE_ICON = "";

        ACTIVE_ABILITY = actionBarListener.actionBarConfig.getString(prefix + ".icons.active_ability", actionBarListener.defaultActionBarConfig.getString(prefix + ".icons.active_ability", ""));
        if (ACTIVE_ABILITY == null) ACTIVE_ABILITY = "";

        INACTIVE_ABILITY = actionBarListener.actionBarConfig.getString(prefix + ".icons.inactive_ability", actionBarListener.defaultActionBarConfig.getString(prefix + ".icons.inactive_ability", ""));
        if (INACTIVE_ABILITY == null) INACTIVE_ABILITY = "";

        INACTIVE_COOLDOWN = actionBarListener.actionBarConfig.getString(prefix + ".icons.inactive_cooldown", actionBarListener.defaultActionBarConfig.getString(prefix + ".icons.inactive_cooldown", ""));
        if (INACTIVE_COOLDOWN == null) INACTIVE_COOLDOWN = "";

        CHARGED_COOLDOWN = actionBarListener.actionBarConfig.getString(prefix + ".icons.charged_cooldown", actionBarListener.defaultActionBarConfig.getString(prefix + ".icons.charged_cooldown", ""));
        if (CHARGED_COOLDOWN == null) CHARGED_COOLDOWN = "";

        FORMAT = actionBarListener.actionBarConfig.getString(prefix + ".format", actionBarListener.defaultActionBarConfig.getString(prefix + ".format", ""));
        INACTIVE_PASSIVE_FORMAT = actionBarListener.actionBarConfig.getString(prefix + ".inactive-passive-format", actionBarListener.defaultActionBarConfig.getString(prefix + ".inactive-passive-format", ""));
        INACTIVE_ABILITY_FORMAT = actionBarListener.actionBarConfig.getString(prefix + ".inactive-ability-format", actionBarListener.defaultActionBarConfig.getString(prefix + ".inactive-ability-format", ""));

        COOLDOWN_ANIMATIONS = actionBarListener.actionBarConfig.getStringList(prefix + ".cooldown-animation");
        if (COOLDOWN_ANIMATIONS.isEmpty()) {
            COOLDOWN_ANIMATIONS = actionBarListener.defaultActionBarConfig.getStringList(prefix + ".cooldown-animation");
        }
    }
}

