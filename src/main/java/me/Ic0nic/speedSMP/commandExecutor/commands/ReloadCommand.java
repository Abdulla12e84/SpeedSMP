package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class ReloadCommand extends AbstractCommand {

    public ReloadCommand(SpeedComExecuter executer) {
        super(executer,
                "speedsmp.reload",
                "reload",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp reload <dark_gray>» <white>Reload plugin files")
        );
    }
    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return List.of();
    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {

        try {
            if (executer.plugin.configManager != null) executer.plugin.configManager.reload();
            if (executer.plugin.actionBarListener != null) executer.plugin.actionBarListener.reloadActionBarConfig();
            if (executer.plugin.messagesManager != null) executer.plugin.messagesManager.reload();
            if (executer.plugin.soundsManager != null) executer.plugin.soundsManager.reload();
            for (Player player : Bukkit.getOnlinePlayers()) {
                PlayerAbilityState state = executer.plugin.abilityManager.getPlayerAbilityState(player);
                if (state != null && state.getStyle() != null && state.getStyle().abilityHandler != null) {
                    state.getStyle().abilityHandler.onStyleEquip(state);
                }
            }
            executer.sendSuccessMessage(sender, "Speed SMP configuration and messages reloaded!");
        } catch (Exception e) {
            executer.sendErrorMessage(sender, "An error occurred during reload. Check server log.");
            e.printStackTrace();
        }
        return true;
    }
}
