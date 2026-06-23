package me.Ic0nic.speedSMP;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import javax.annotation.Nullable;
import java.io.File;
import java.util.HashMap;

public class MessagesManager {
    private final SpeedSMP plugin;
    private FileConfiguration messagesConfig;
    private File messagesFile;
    private HashMap<Messages, String> messagesMap =  new HashMap<>();

    public MessagesManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }
    private void loadFile() {
        plugin.saveResource("messages.yml",false);
        messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }
    private void loadMessages() {
        messagesMap.clear();
        for (Messages messages : Messages.values()) {
            messagesMap.put(messages, messagesConfig.getString("messages."+messages.name()));
        }
    }
    public void start() {
        loadFile();
        loadMessages();

    }

    public String getMessage(Messages messageType, Player player, @Nullable Player target) {
        String message = messagesMap.get(messageType.toString());
        message = message.replace("{player}", player.getName())
                .replace("{level}", Integer.toString(plugin.dataManager.getPlayerSpeed(player)))
                .replace("{style}", plugin.dataManager.getPlayerStyle(player).toString());
        if (target != null)
            message = message.replace("{target}", target.getName())
                    .replace("{targetLevel}", Integer.toString(plugin.dataManager.getPlayerSpeed(target)))
                    .replace("{targetStyle}", plugin.dataManager.getPlayerStyle(target).toString());
        return message;
    }



}

enum Messages {
    VIEW, VIEW_OTHER,SET_SPEED,SET_STYLE, WITHDRAW, KILL, DIE, USE_SPEED_JAR;
}

