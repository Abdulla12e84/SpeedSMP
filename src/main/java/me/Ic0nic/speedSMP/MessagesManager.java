package me.Ic0nic.speedSMP;


import org.bukkit.configuration.file.FileConfiguration;

import org.bukkit.configuration.file.YamlConfiguration;

import org.bukkit.entity.Player;


import javax.annotation.Nullable;

import java.io.File;

import java.io.InputStreamReader;

import java.util.HashMap;


public class MessagesManager {

    private final SpeedSMP plugin;

    private FileConfiguration messagesConfig;

    private File messagesFile;

    private HashMap<Messages, String> messagesMap =  new HashMap<>();

    private YamlConfiguration defaultMessagesConfig ;


    public MessagesManager(SpeedSMP plugin) {

        this.plugin = plugin;

    }


    private void loadFile() {

        plugin.saveResource("messages.yml", false);

        messagesFile = new File(plugin.getDataFolder(), "messages.yml");

        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);

        defaultMessagesConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(plugin.getResource("messages.yml")));

    }


    private void loadMessages() {

        messagesMap.clear();

        for (Messages messages : Messages.values()) {

            messagesMap.put(messages, messagesConfig.getString("messages." + messages.name(), defaultMessagesConfig.getString("messages." + messages.name())));

        }

    }


    public void start() {

        loadFile();

        loadMessages();

    }


    public String parseReplacements(String text, Player player, @Nullable Player target) {

        if (text == null) return "";

        StringBuilder sb = new StringBuilder(text.length());


        int j, appendingIndex = 0;

        String replacement;


        for (int i = 0 ; i < text.length(); i++) {

            if (text.charAt(i) != '{') continue;


            j = text.indexOf('}', i);

            if (j == -1) continue;


            replacement = null;


            switch (text.substring(i, j + 1)) {

                case "{player}" : replacement = player.getName(); break;

                case "{level}" : replacement = Integer.toString(plugin.dataManager.getPlayerSpeed(player)); break;

                case "{style}" : replacement = plugin.dataManager.getPlayerStyle(player).toString(); break;

                case "{slowness}" : replacement = Integer.toString(plugin.abilityManager.getPlayerAbilityState(player).getSlownessLevel()); break;

                case "{time}" : replacement = String.valueOf(plugin.abilityManager.getPlayerAbilityState(player).getUltimateCooldownRemaining()); break;

                case "{target}" :

                    if (target == null) break;

                    replacement = target.getName();

                    break;

                case "{targetLevel}" :

                    if (target == null) break;

                    replacement = Integer.toString(plugin.dataManager.getPlayerSpeed(target)); break;

                case "{targetStyle}" :

                    if (target == null) break;

                    replacement = plugin.dataManager.getPlayerStyle(target).toString(); break;

                case "{targetSlowness}" :

                    if (target == null) break;

                    replacement = Integer.toString(plugin.abilityManager.getPlayerAbilityState(target).getSlownessLevel()); break;

            }


            if (replacement == null) continue;


            sb.append(text.substring(appendingIndex, i));

            sb.append(replacement);


            i = j;

            appendingIndex = i + 1;

        }

        sb.append(text.substring(appendingIndex));


        return sb.toString();

    }


    public String getMessage(Messages messageType, Player player, @Nullable Player target) {

        String message = messagesMap.get(messageType);

        if (message == null) return "";

        message = parseReplacements(message, player, target);

        return message;

    }


    public void reload() {

        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);

        loadMessages();

    }

}


enum Messages {

    VIEW,

    VIEW_OTHER,

    SET_SPEED,

    SET_STYLE,

    WITHDRAW,

    KILL,

    DIE,

    USE_SPEED_JAR,

    USE_STYLE_REROLL,

    STARTER_STYLE,

    MAX_SPEED_REACHED,

    ERROR_MESSAGE,

    SUCCESS_MESSAGE,

    ULTIMATE_ACTIVATED,

    ULTIMATE_COOLDOWN,

    MISSED_STORM_ULTIMATE,

    EMBER_ULTIMATE,

    PHANTOM_ULTIMATE,

    EMBER_ULTIMATE_END,

    PHANTOM_ULTIMATE_END,
    ULTIMATE_COOLDOWN_ENDED,

    ULTIMATE_HOTKEY_ENABLED,

    ULTIMATE_HOTKEY_DISABLED,

    STORM_ULTIMATE;

}