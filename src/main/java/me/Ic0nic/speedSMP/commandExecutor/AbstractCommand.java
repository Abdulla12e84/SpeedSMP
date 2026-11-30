package me.Ic0nic.speedSMP.commandExecutor;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * initial template for command objects
 */
public abstract class AbstractCommand {
    protected final SpeedComExecuter executer;
    // initial permission for the command
    private final String permission;
    // the header of the command "/speedsmp <command>"
    protected final String name;
    // how the command is meant to be used
    protected final Component usage;

    protected AbstractCommand(SpeedComExecuter executer, String permission, String name, Component usage) {
        this.executer = executer;
        this.permission = permission;
        this.name = name.toLowerCase();
        this.usage = usage;
    }

    /**
     * checks if the CommandSender have the initial permission. (some commands might only use permissions if certain commands are met)
     * @param sender command sender
     * @return has permission or not
     */
    public boolean hasPermission(CommandSender sender) {
        if (permission == null) return true;
        return sender.hasPermission(permission);
    }

    /**
     * returns chat suggestions for the command
     * @param sender command sender
     * @param args the incomplete arguments
     * @return a list of string of possible arguments
     */
    public abstract List<String> tabComplete(CommandSender sender, String[] args);

    /**
     * executes the command
     * @param sender command sender
     * @param args arguments of the command
     * @return if the command has been executed successfully
     */
    public abstract boolean execute(CommandSender sender, String[] args) ;


    public String getName() {
        return name;
    }


    protected List<String> getPlayerList() {
        return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
    }

}
