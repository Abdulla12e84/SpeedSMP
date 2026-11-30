package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import me.Ic0nic.speedSMP.enums.Sounds;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class RecipeCommand extends AbstractCommand {
    public RecipeCommand(SpeedComExecuter executer) {
        super(executer,
                null,
                "recipe",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp recipe <gray><type> <dark_gray>» <white>View custom recipes")
        );
    }
    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length != 2) return List.of();
        return List.of("speed_jar", "style_reroll");
    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            executer.sendErrorMessage(sender, "Pack it up, you're not a player");
            return false;
        }
        if (args.length < 2) {
            executer.sendErrorMessage(sender, "Usage: /speedsmp recipe <speed_jar/style_reroll>");
            return false;
        }

        if (args[1].equalsIgnoreCase("speed_jar")) {
            if (executer.plugin.configManager != null && executer.plugin.configManager.getRecipeSpeedJarInv() != null) {
                player.openInventory(executer.plugin.configManager.getRecipeSpeedJarInv());
                executer.plugin.playSound(player, Sounds.OPEN);
            } else {
                executer.sendErrorMessage(sender, "Recipe inventory is not initialized!");
                return false;
            }
        } else if (args[1].equalsIgnoreCase("style_reroll")) {
            if (executer.plugin.configManager != null && executer.plugin.configManager.getRecipeStyleRerollInv() != null) {
                player.openInventory(executer.plugin.configManager.getRecipeStyleRerollInv());
                executer.plugin.playSound(player, Sounds.OPEN);
            } else {
                executer.sendErrorMessage(sender, "Recipe inventory is not initialized!");
                return false;
            }
        } else {
            executer.sendErrorMessage(sender, "Not a valid recipe type!");
            return false;
        }
        return true;
    }
}
