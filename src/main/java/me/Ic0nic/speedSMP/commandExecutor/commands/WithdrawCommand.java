package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class WithdrawCommand extends AbstractCommand {

    public WithdrawCommand(SpeedComExecuter executer) {
        super(executer,
                null,
                "withdraw",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp withdraw <gray><amount> <dark_gray>» <white>Withdraw speed into a jar")
        );
    }


    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length != 2) return List.of();
        if (!(sender instanceof Player player)) return List.of();
        return List.of("1", "5", "10", String.valueOf(executer.plugin.abilityManager.getPlayerAbilityState(player).getSpeed()));

    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {

        if (!(sender instanceof Player player)) {
            executer.sendErrorMessage(sender, "Only players can use withdraw!");
            return false;
        }
        if (args.length != 2) {
            executer.sendErrorMessage(sender, "Usage: /speedsmp withdraw <amount>");
            return false;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            executer.sendErrorMessage(sender, "Amount must be a valid number!");
            return false;
        }
        if (amount <= 0) {
            executer.sendErrorMessage(sender, "Amount must be greater than 0!");
            return false;
        }

        PlayerAbilityState playerAbilityState = executer.plugin.abilityManager.getPlayerAbilityState(player);
        if (amount > playerAbilityState.getSpeed()) {
            executer.sendErrorMessage(sender, "You don't have enough speed to withdraw!");
            return false;
        }

        if (player.getInventory().firstEmpty() == -1) {
            executer.sendErrorMessage(sender, "Free your inventory before withdrawing.");
            return false;
        }

        ItemStack itemStack = executer.plugin.createSpeedJar();
        if (itemStack == null) {
            executer.sendErrorMessage(sender, "Internal Error: Speed Jar item is not configured!");
            return false;
        }


        itemStack.setAmount(amount);
        player.getInventory().addItem(itemStack);

        playerAbilityState.setSpeed(playerAbilityState.getSpeed() - amount);

        executer.safeSendMessage(player, Messages.WITHDRAW, null);
        executer.plugin.playSound(player, Sounds.WITHDRAW);

        return true;
    }


    @Override
    public boolean hasPermission(CommandSender sender) {
        if (!(sender instanceof Player player)) return false;
        return executer.plugin.abilityManager.getPlayerAbilityState(player).getSpeed() > executer.plugin.configManager.minLevel();
    }
}
