package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class SetSpeedCommand extends AbstractCommand {

    public SetSpeedCommand(SpeedComExecuter executer) {
        super(executer,
                "speedsmp.set",
                "setspeed",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp setspeed <gray><player> <amount> <dark_gray>» <white>Set player's speed")
        );
    }
    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 2) {
            return getPlayerList();
        } else if (args.length == 3) {
            return List.of("1", "5", "10", "20");
        }
        return List.of();
    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (args.length != 3) {
            executer.sendErrorMessage(sender, "Usage: /speedsmp setspeed <player> <amount>");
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
            int speed = Integer.parseInt(args[2]);
            if (executer.plugin.dataManager != null) {
                executer.plugin.abilityManager.getPlayerAbilityState(target).setSpeed( speed);
                executer.safeSendMessage(sender, Messages.SET_SPEED, target);

                executer.plugin.playSound(player, Sounds.SUCCESS);

            } else {
                executer.sendErrorMessage(sender, "Internal Error: dataManager is null!");
                return false;
            }
        } catch (NumberFormatException e) {
            executer.sendErrorMessage(sender, "Speed must be a valid number!");
            return false;
        }
        return true;
    }
}
