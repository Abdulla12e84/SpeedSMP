package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import me.Ic0nic.speedSMP.enums.Sounds;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class InfoCommand extends AbstractCommand {

    public InfoCommand(SpeedComExecuter executer) {
        super(executer,
                null,
                "info",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp info <dark_gray>» <white>Open your status menu")
        );
    }
    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return List.of();
    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            executer.sendErrorMessage(sender, "Pack it up, you're not a player");
            return false;
        }

        if (executer.plugin.configManager == null || executer.plugin.configManager.getInfoMenuInv() == null) {
            executer.sendErrorMessage(sender, "Info menu is not initialized!");
            return false;
        }

        player.openInventory(executer.plugin.configManager.createInfoMenu(player));
        executer.plugin.playSound(player, Sounds.OPEN);
        return true;
    }
}
