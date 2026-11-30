package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.listeners.ActionBarListener;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DebugCommand extends AbstractCommand {
    public DebugCommand(SpeedComExecuter executer) {
        super(executer,
                "speedsmp.debug",
                "debug",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp debug <gray><option> <dark_gray>» <white>Debug plugin systems")
        );
    }
    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (!hasPermission(sender)) return List.of();
        if (args.length == 2) {
            return List.of("actionbar", "configmessage", "sound");
        } else if (args.length == 3) {
            String debugSub = args[1].toLowerCase();
            if (debugSub.equals("configmessage")) {
                return Arrays.stream(Messages.values()).map(Messages::name).toList();
            } else if (debugSub.equals("sound")) {
                return Arrays.stream(Sounds.values()).map(Sounds::name).toList();
            }
        }
        return List.of();
    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length >= 2) {
            String subDebug = args[1].toLowerCase();

            if (subDebug.equals("actionbar")) {
                ActionBarListener.enabled = !ActionBarListener.enabled;
                String status = ActionBarListener.enabled ? "§aEnabled" : "§cDisabled";
                sender.sendMessage("§7Action bar has been " + status + "§7!");
            }
            else if (subDebug.equals("configmessage")) {
                if (args.length == 3) {
                    if (sender instanceof Player player) {
                        try {
                            Messages targetMessage = Messages.valueOf(args[2].toUpperCase());
                            executer.safeSendMessage(player, targetMessage, player);
                        } catch (IllegalArgumentException e) {
                            executer.sendErrorMessage(sender, "Invalid message name! Please look closely at messages.yml.");
                            return false;
                        }
                    } else {
                        executer.sendErrorMessage(sender, "Only players can test config messages in chat!");
                        return false;
                    }
                } else {
                    executer.sendErrorMessage(sender, "Usage: /speedsmp debug configmessage <MESSAGE_KEY>");
                    return false;
                }
            }
            else if (subDebug.equals("sound")) {
                if (args.length == 3) {
                    if (sender instanceof Player player) {
                        try {
                            Sounds targetSound = Sounds.valueOf(args[2].toUpperCase());
                            executer.plugin.playSound(player, targetSound);
                            executer.sendSuccessMessage(sender, "Playing sound: " + targetSound.name());
                        } catch (IllegalArgumentException e) {
                            executer.sendErrorMessage(sender, "Invalid sound name! Please look closely at sounds.yml.");
                            return false;
                        }
                    } else {
                        executer.sendErrorMessage(sender, "Only players can test sounds!");
                        return false;
                    }
                } else {
                    executer.sendErrorMessage(sender, "Usage: /speedsmp debug sound <SOUND_KEY>");
                    return false;
                }
            }
            else {
                executer.sendErrorMessage(sender, "Usage: /speedsmp debug <actionbar/configmessage/sound>");
                return false;
            }
        } else {
            executer.sendErrorMessage(sender, "Usage: /speedsmp debug <actionbar/configmessage/sound>");
            return false;
        }
        return true;
    }
}
