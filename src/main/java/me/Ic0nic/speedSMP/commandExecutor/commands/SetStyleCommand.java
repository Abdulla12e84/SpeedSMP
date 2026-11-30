package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class SetStyleCommand extends AbstractCommand {

    public SetStyleCommand(SpeedComExecuter executer) {
        super(executer,
                "speedsmp.set",
                "setstyle",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp setstyle <gray><player> <style> <dark_gray>» <white>Set player's style")
        );
    }
    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 2) {
            return getPlayerList();
        } else if (args.length == 3) {
            return Arrays.stream(Style.values()).map(Style::getDisplayName).toList();
        }
        return List.of();
    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length != 3) {
            executer.sendErrorMessage(sender, "Usage: /speedsmp setstyle <player> <style>");
            return false;
        }

        if (!(sender instanceof Player player)) {
            executer.sendErrorMessage(sender, "Only players can use this command.");
            return false;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            executer.sendErrorMessage(sender, "Player not found!");
            return false;
        }
        try {
            Style style = Style.valueOf(args[2].toUpperCase());
            if (executer.plugin.dataManager != null) {

                executer.plugin.abilityManager.getPlayerAbilityState(target).setStyle(style);

                executer.safeSendMessage(sender, Messages.SET_STYLE, target);

                executer.plugin.playSound(player, Sounds.SUCCESS);
            } else {
                executer.sendErrorMessage(sender, "Internal Error: dataManager is null!");
                return false;
            }
        } catch (IllegalArgumentException e) {
            executer.sendErrorMessage(sender, "Invalid style! Choose from available styles.");
            return false;
        }
        return true;
    }
}
