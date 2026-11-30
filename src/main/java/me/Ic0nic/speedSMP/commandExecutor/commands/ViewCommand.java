package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import me.Ic0nic.speedSMP.enums.Messages;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class ViewCommand extends AbstractCommand {

    public ViewCommand(SpeedComExecuter executer) {
        super(executer,
                null,
                "view",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp view <gray>[player] <dark_gray>» <white>View a player's speed")
                );
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        ArrayList<String> completions = new ArrayList<>();
        if (args.length == 2) {
            if (sender.hasPermission("speedsmp.view")) {
                completions.addAll(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
            }
        }

        return completions;
    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length == 1) {
            if (!(sender instanceof Player)) {
                executer.sendErrorMessage(sender, "Only players can view their own speed!");
                return false;
            }
            executer.safeSendMessage(sender, Messages.VIEW, null);
        } else if (args.length == 2) {
            if (sender.hasPermission("speedSMP.view")) {
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    executer.sendErrorMessage(sender, "Player not found!");
                    return false;
                }
                executer.safeSendMessage(sender, Messages.VIEW_OTHER, target);
            } else {
                executer.sendErrorMessage(sender, "You don't have permission to view other players' speed.");
                return false;
            }
        } else {
            executer.sendErrorMessage(sender, "Usage: /speedsmp view [player]");
            return false;
        }
        return true;
    }
}
