package me.Ic0nic.speedSMP;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class SpeedComExecuter implements CommandExecutor, TabCompleter {
    private SpeedSMP plugin;


    public SpeedComExecuter(SpeedSMP plugin) {
        this.plugin = plugin;
        plugin.getCommand("speedsmp").setTabCompleter(this);
        plugin.getCommand("speedsmp").setExecutor(this);
    }
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        switch (args[0]) {
            case "view":
                if (args.length == 2) {
                    if (sender.hasPermission("speedSMP.view")) {
                        //plugin.sendMessage(sender,args[1] +"'s speed is " + plugin.dataManager.getPlayerSpeed(Bukkit.getPlayer(args[1])) + plugin.dataManager.getPlayerStyle(Bukkit.getPlayer(args[1])).toString());
                        plugin.sendMessage((Player) sender, Messages.VIEW_OTHER, Bukkit.getPlayer(args[1]));
                    }
                } else {
                    //plugin.sendMessage(sender,"Your speed is " + plugin.dataManager.getPlayerSpeed((Player) sender) + plugin.dataManager.getPlayerStyle((Player) sender).toString());
                    plugin.sendMessage((Player) sender, Messages.VIEW, null);
                }
                break;
            case "setSpeed":
                if (args.length == 3 && sender.hasPermission("speedSMP.set")) {
                    plugin.dataManager.setPlayerSpeed(Bukkit.getPlayer(args[1]), Integer.parseInt(args[2]));
                    //plugin.sendMessage(sender,args[1] + "'s speed is set to " + plugin.dataManager.getPlayerSpeed((Player) sender));
                    plugin.sendMessage((Player) sender, Messages.SET_SPEED, Bukkit.getPlayer(args[1]));
                }
                break;
            case "setStyle":
                if (args.length == 3 && sender.hasPermission("speedSMP.set")) {
                    plugin.dataManager.setPlayerStyle(Bukkit.getPlayer(args[1]),Style.valueOf(args[2]));
                    //plugin.sendMessage(sender,args[1] + "'s speed is set to " + plugin.dataManager.getPlayerSpeed((Player) sender));
                    plugin.sendMessage((Player) sender, Messages.SET_STYLE, Bukkit.getPlayer(args[1]));
                }
            case "withdraw":
                if (args.length == 2) {
                    int amount = Integer.parseInt(args[1]);
                    if (amount <= plugin.dataManager.getPlayerSpeed((Player) sender)) {
                        ItemStack itemStack = plugin.createSpeedJar();
                        itemStack.setAmount(amount);
                        ((Player) sender).getInventory().addItem(itemStack);
                        plugin.dataManager.setPlayerSpeed((Player) sender, plugin.dataManager.getPlayerSpeed((Player) sender)-amount);
                        //plugin.sendMessage(sender,"your speed is set to " + plugin.dataManager.getPlayerSpeed((Player) sender));
                        plugin.sendMessage((Player) sender, Messages.WITHDRAW,null);
                    }
                }
                break;
            case "reload":
                if (sender.hasPermission("speedSMP.reload"))
                    plugin.configManager.reload();



        }


        return true;
    }


    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        /*String x = "";
        for (String i : args) {
            x = x + " " + i;
        }
        sender.sendMessage("args size is " + args.length);
        sender.sendMessage(x);*/

        if (args.length == 1) {
            return List.of("view", "setSpeed","setStyle", "withdraw", "reload");
        }

        if (args.length == 2) {
            if (args[0].equals("view") || args[0].equals("setStyle") || args[0].equals("setSpeed")) {
                return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
            } else if (args[0].equals("withdraw")) {
                return List.of("<Integer>");
            }
        }


        if (args.length == 3 ) {
            if (args[0].equals("setSpeed"))
                return List.of("<Integer>");
            else if (args[0].equals("setStyle"))
                return Arrays.stream(Style.values()).map(Style::toString).toList();
        }
        return List.of();
    }
}
