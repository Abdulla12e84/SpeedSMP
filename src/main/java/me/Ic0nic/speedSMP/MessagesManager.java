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


    public String parseReplacements(String text, Player player, @Nullable Player target) {
        StringBuilder sb = new StringBuilder(text.length());

        int j, appendingIndex=0;
        String replacement;

        for (int i = 0 ; i < text.length(); i++) {

            if (text.charAt(i) != '{') continue;

            j = text.indexOf('}', i);
            if (j == -1) continue;

            replacement = null;

            switch (text.substring(i, j+1)) {
                case "{player}" : replacement = player.getName(); break;
                case "{lel}" : replacement = Integer.toString(plugin.dataManager.getPlayerSpeed(player)); break;
                case "{style}" : replacement = plugin.dataManager.getPlayerStyle(player).toString(); break;
                case "{slowness}" : replacement = Integer.toString(plugin.abilityManager.getPlayerAbilityState(player).getSlownessLevel()); break;
                case  "{target}" :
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

            sb.append(text.substring(appendingIndex,i));

            sb.append(replacement);

            i = j;
            appendingIndex = i+1;

        }
        sb.append(text.substring(appendingIndex));


        return sb.toString();
    }

    public String getMessage(Messages messageType, Player player, @Nullable Player target) {
        String message = messagesMap.get(messageType);

        message = message.replace("{player}", player.getName())
                .replace("{level}", Integer.toString(plugin.dataManager.getPlayerSpeed(player)))
                .replace("{style}", plugin.dataManager.getPlayerStyle(player).toString());
        if (target != null)
            message = message.replace("{target}", target.getName())
                    .replace("{targetLevel}", Integer.toString(plugin.dataManager.getPlayerSpeed(target)))
                    .replace("{targetStyle}", plugin.dataManager.getPlayerStyle(target).toString());
        return message;
    }

    public void reload() {
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
        loadMessages();
    }



}

enum Messages {
    VIEW, VIEW_OTHER,SET_SPEED,SET_STYLE, WITHDRAW, KILL, DIE, USE_SPEED_JAR;
}

