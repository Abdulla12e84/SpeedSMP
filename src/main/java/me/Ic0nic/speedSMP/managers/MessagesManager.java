package me.Ic0nic.speedSMP.managers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.managers.placeholder.PlaceholderUtil;
import org.bukkit.configuration.file.FileConfiguration;

import org.bukkit.configuration.file.YamlConfiguration;

import org.bukkit.entity.Player;

import org.jetbrains.annotations.Nullable;

import java.io.File;

import java.io.IOException;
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

        messagesFile = new File(plugin.getDataFolder(), "messages.yml");

        if (!messagesFile.exists()) plugin.saveResource("messages.yml", false);

        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);


        defaultMessagesConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(plugin.getResource("messages.yml")));
        messagesConfig.setDefaults(defaultMessagesConfig);
        messagesConfig.options().copyDefaults(true);
        try {
            messagesConfig.save(messagesFile);
        } catch (IOException exception) {
            plugin.getLogger().warning("failed to save default keys for messages.yml");
        }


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

        text = text.replace("{ultimate_shourtcut}", "<key:key.sneak> + <key:key.swapOffhand>");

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

                case "{level}" : replacement = Integer.toString(plugin.abilityManager.getPlayerAbilityState(player).getSpeed()); break;

                case "{style}" : replacement = plugin.abilityManager.getPlayerAbilityState(player).getStyle().getColoredName(); break;

                case "{uncolored_style}" : replacement = plugin.abilityManager.getPlayerAbilityState(player).getStyle().getUncoloredName(); break;

                case "{slowness}" : replacement = Integer.toString(plugin.abilityManager.getPlayerAbilityState(player).slowStackCounter.getSlownessLevel()); break;

                case "{time}" : replacement = String.valueOf(plugin.abilityManager.getPlayerAbilityState(player).cooldown.getUltimateCooldownRemaining()); break;

                case "{target}" :

                    if (target == null) break;

                    replacement = target.getName();

                    break;

                case "{targetLevel}" :

                    if (target == null) break;

                    replacement = Integer.toString(plugin.abilityManager.getPlayerAbilityState(target).getSpeed()); break;

                case "{targetStyle}" :

                    if (target == null) break;

                    replacement = plugin.abilityManager.getPlayerAbilityState(target).getStyle().getColoredName(); break;

                case "{uncolored_targetStyle}" :

                    if (target == null) break;

                    replacement = plugin.abilityManager.getPlayerAbilityState(target).getStyle().getUncoloredName(); break;

                case "{targetSlowness}" :

                    if (target == null) break;

                    replacement = Integer.toString(plugin.abilityManager.getPlayerAbilityState(target).slowStackCounter.getSlownessLevel()); break;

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

        message = PlaceholderUtil.apply(player, message);

        return message;

    }

    public void reload() {

        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);

        loadMessages();

    }

}

