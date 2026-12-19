package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class GiveCommand extends AbstractCommand {

    public GiveCommand(SpeedComExecuter executer) {
        super(executer,
                "speedsmp.give",
                "give",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp give <gray><player> <item> [amount] <dark_gray>» <white>Give custom items")
        );
    }
    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (!hasPermission(sender)) return List.of();
        if (args.length == 2) {
            return getPlayerList();
        } else if (args.length == 3) {
            return List.of("speed_jar", "style_reroll", "digestible_slime");
        } else if (args.length == 4) {
            return List.of("1", "5", "16", "32", "64");
        }
        return List.of();
    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(args.length == 3 || args.length == 4)) {
            executer.sendErrorMessage(sender, "Usage: /speedsmp give <player> <item> [amount]");
            return false;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            executer.sendErrorMessage(sender, "Player not found!");
            return false;
        }

        int amount = 1;
        if (args.length == 4) {
            try {
                amount = Integer.parseInt(args[3]);
                if (amount <= 0) {
                    executer.sendErrorMessage(sender, "Amount must be greater than 0!");
                    return false;
                }
            } catch (NumberFormatException e) {
                executer.sendErrorMessage(sender, "Amount must be a valid number!");
                return false;
            }
        }

        ItemStack itemStack = null;
        if (args[2].equalsIgnoreCase("speed_jar")) {
            itemStack = executer.plugin.createSpeedJar();
        } else if (args[2].equalsIgnoreCase("style_reroll")) {
            itemStack = executer.plugin.createStyleRerollJar();
        } else if (args[2].equalsIgnoreCase("digestible_slime")) {
            itemStack = executer.plugin.digestibleSlimeListener.getDigestableSlimeball();
        }

        if (itemStack != null) {
            itemStack.setAmount(amount);
            target.getInventory().addItem(itemStack);
            executer.sendSuccessMessage(sender, "Successfully gave " + amount + "x item to " + target.getName());
        } else {
            executer.sendErrorMessage(sender, "Invalid item type! Use speed_jar, style_reroll, or digestible_slime.");
            return false;
        }
        return true;
    }
}
