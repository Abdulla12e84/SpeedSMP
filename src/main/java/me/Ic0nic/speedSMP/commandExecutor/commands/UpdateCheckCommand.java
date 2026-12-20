package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;

import java.util.List;

public class UpdateCheckCommand extends AbstractCommand {

    public UpdateCheckCommand(SpeedComExecuter executer) {
        super(executer,
                "speedsmp.update",
                "updatecheck",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp updatecheck <dark_gray>» <white>Check for plugin & resource pack updates")
        );
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return List.of();
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        executer.sendInfoMessage(sender, "Checking for updates...");
        executer.plugin.updateNotifier.checkNow(sender);
        return true;
    }
}
