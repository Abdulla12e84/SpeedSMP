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

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) return false;

        switch (args[0].toLowerCase()) {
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

            case "setspeed":
                if (args.length == 3 && sender.hasPermission("speedSMP.set")) {
                    plugin.dataManager.setPlayerSpeed(Bukkit.getPlayer(args[1]), Integer.parseInt(args[2]));
                    //plugin.sendMessage(sender,args[1] + "'s speed is set to " + plugin.dataManager.getPlayerSpeed((Player) sender));
                    plugin.sendMessage((Player) sender, Messages.SET_SPEED, Bukkit.getPlayer(args[1]));
                }
                break;

            case "setstyle":
                if (args.length == 3 && sender.hasPermission("speedSMP.set")) {
                    plugin.dataManager.setPlayerStyle(Bukkit.getPlayer(args[1]), Style.valueOf(args[2].toUpperCase()));
                    //plugin.sendMessage(sender,args[1] + "'s speed is set to " + plugin.dataManager.getPlayerSpeed((Player) sender));
                    plugin.sendMessage((Player) sender, Messages.SET_STYLE, Bukkit.getPlayer(args[1]));
                }
                break;

            case "withdraw":
                if (args.length == 2) {
                    int amount = Integer.parseInt(args[1]);
                    if (amount <= plugin.dataManager.getPlayerSpeed((Player) sender)) {
                        ItemStack itemStack = plugin.createSpeedJar();
                        itemStack.setAmount(amount);
                        ((Player) sender).getInventory().addItem(itemStack);
                        plugin.dataManager.setPlayerSpeed((Player) sender, plugin.dataManager.getPlayerSpeed((Player) sender) - amount);
                        //plugin.sendMessage(sender,"your speed is set to " + plugin.dataManager.getPlayerSpeed((Player) sender));
                        plugin.sendMessage((Player) sender, Messages.WITHDRAW,null);
                    }
                }
                break;

            case "reload":
                if (sender.hasPermission("speedSMP.reload")) {
                    plugin.configManager.reload();
                    plugin.messagesManager.reload();
                }
                break;

            // =========================================================
            // 🛠️ تطوير نظام الـ Debug ليدعم تشغيل وإطفاء الأكشن بار
            // =========================================================
            case "debug":
                if (args.length == 2) {
                    if (args[1].equalsIgnoreCase("cooldown")) {
                        if (sender instanceof Player player) {
                            ActionBarListener.debugCooldowns.put(player.getUniqueId(), 100);
                            plugin.sendMessage(player, "Debug cooldown countdown started!");
                        }
                    }
                    else if (args[1].equalsIgnoreCase("actionbar")) {
                        if (sender.hasPermission("speedSMP.debug")) {
                            // عكس حالة الأكشن بار (إذا كان شغال يطفي والعكس)
                            ActionBarListener.enabled = !ActionBarListener.enabled;
                            String status = ActionBarListener.enabled ? "ENABLED" : "DISABLED";
                            plugin.sendMessage(sender, "Action bar has been " + status + "!");
                        }
                    }
                } else {
                    plugin.sendMessage(sender, "Usage: /speedsmp debug <cooldown/actionbar>");
                }
                break;

            case "setcolor":
                if (args.length == 3 && sender.hasPermission("speedSMP.setcolor")) {
                    String styleInput = args[1].toLowerCase();
                    String colorInput = args[2];

                    if (!styleInput.equals("phantom") && !styleInput.equals("ember") && !styleInput.equals("storm")) {
                        plugin.sendMessage(sender, "Unknown style! Available styles: phantom, ember, storm");
                        return true;
                    }

                    if (colorInput.equalsIgnoreCase("default") || colorInput.equalsIgnoreCase("reset")) {
                        plugin.getConfig().set("styles." + styleInput + ".color", null);
                        plugin.saveConfig();
                        plugin.sendMessage(sender, "Successfully reset " + styleInput.toUpperCase() + " style color to default!");
                        return true;
                    }

                    if (!colorInput.startsWith("#") || colorInput.length() != 7) {
                        plugin.sendMessage(sender, "Error! Hex code must look like: #FF0000 or type 'default'");
                        return true;
                    }

                    plugin.getConfig().set("styles." + styleInput + ".color", colorInput);
                    plugin.saveConfig();

                    plugin.sendMessage(sender, "Successfully changed " + styleInput.toUpperCase() + " style color to " + colorInput + "!");
                } else if (args.length != 3) {
                    plugin.sendMessage(sender, "Usage: /speedsmp SetColor <style> <hexcode/default>");
                }
                break;
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 1) {
            return List.of("view", "setSpeed", "setStyle", "SetColor", "withdraw", "reload", "debug");
        }

        String currentSubCommand = args[0].toLowerCase();

        if (args.length == 2) {
            if (currentSubCommand.equals("view") || currentSubCommand.equals("setstyle") || currentSubCommand.equals("setspeed")) {
                return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
            } else if (currentSubCommand.equals("withdraw")) {
                return List.of("<Integer>");
            } else if (currentSubCommand.equals("debug")) {
                // إضافة التلميح الجديد هنا
                return List.of("cooldown", "actionbar");
            } else if (currentSubCommand.equals("setcolor")) {
                return List.of("phantom", "ember", "storm");
            }
        }

        if (args.length == 3) {
            if (currentSubCommand.equals("setspeed")) {
                return List.of("<Integer>");
            } else if (currentSubCommand.equals("setstyle")) {
                return Arrays.stream(Style.values()).map(Style::toString).toList();
            } else if (currentSubCommand.equals("setcolor")) {
                return List.of("#HEXCODE", "default", "#FFFFFF");
            }
        }
        return List.of();
    }
}