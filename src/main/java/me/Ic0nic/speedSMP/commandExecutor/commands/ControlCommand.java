package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class ControlCommand extends AbstractCommand {

    public ControlCommand(SpeedComExecuter executer) {
        super(executer,
                null,
                "control",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp control <dark_gray>» <white>Toggle Shift + F ultimate activation")
        );
    }
    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return List.of();
    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (sender instanceof Player player) {
            if (executer.plugin.dataManager != null) {
                boolean nowEnabled = executer.plugin.dataManager.toggleUltimateHotkey(player);
                if (nowEnabled) {
                    executer.safeSendMessage(player, Messages.ULTIMATE_HOTKEY_ENABLED, null);
                    executer.plugin.playSound(player, Sounds.HOTKEY_ENABLED);
                } else {
                    executer.safeSendMessage(player, Messages.ULTIMATE_HOTKEY_DISABLED, null);
                    executer.plugin.playSound(player, Sounds.HOTKEY_DISABLED);
                }
            } else {
                executer.sendErrorMessage(sender, "Internal Error: dataManager is null!");
                return false;
            }
        } else {
            executer.sendErrorMessage(sender, "Only a player can run this command");
            return false;
        }
        return true;
    }

}
