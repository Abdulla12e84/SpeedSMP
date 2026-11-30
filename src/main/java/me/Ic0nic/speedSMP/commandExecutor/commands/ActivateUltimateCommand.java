package me.Ic0nic.speedSMP.commandExecutor.commands;

import me.Ic0nic.speedSMP.commandExecutor.AbstractCommand;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import me.Ic0nic.speedSMP.enums.Sounds;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class ActivateUltimateCommand extends AbstractCommand {

    public ActivateUltimateCommand(SpeedComExecuter executer) {
        super(executer,
                null,
                "activateultimate",
                MiniMessage.miniMessage().deserialize("<gray>◆ <aqua>/speedsmp activateultimate <dark_gray>» <white>Activate your ultimate")
        );
    }

    @Override
    public boolean hasPermission(CommandSender sender) {
        if (!(sender instanceof Player player)) return false;
        return executer.plugin.abilityManager.getPlayerAbilityState(player).getSpeed() >= executer.plugin.configManager.ultimateLevelRequirement();
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return List.of();
    }



    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (sender instanceof Player player) {
            if (executer.plugin.abilityManager != null) {
                if (!executer.plugin.abilityManager.activateUltimate(player)) {
                    executer.plugin.playSound(player, Sounds.STILL_COOLDOWN);
                    return false;
                }
            } else {
                executer.sendErrorMessage(sender, "Internal Error: abilityManager is null!");
                return false;
            }
        } else {
            executer.sendErrorMessage(sender, "Only a player can run this command");
            return false;
        }
        return true;
    }

}
