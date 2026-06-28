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
    private final SpeedSMP plugin;

    public SpeedComExecuter(SpeedSMP plugin) {
        this.plugin = plugin;
        plugin.getCommand("speedsmp").setTabCompleter(this);
        plugin.getCommand("speedsmp").setExecutor(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        // إذا لم يكتب أي شيء بعد الأمر الأساسي
        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "view":
                if (args.length == 1) {
                    if (!(sender instanceof Player)) {
                        sender.sendMessage("Only players can view their own speed!");
                        return true;
                    }
                    plugin.sendMessage((Player) sender, Messages.VIEW, null);
                } else if (args.length == 2) {
                    if (sender.hasPermission("speedSMP.view")) {
                        Player target = Bukkit.getPlayer(args[1]);
                        if (target == null) {
                            sender.sendMessage("§cPlayer not found!");
                            return true;
                        }
                        plugin.sendMessage((Player) sender, Messages.VIEW_OTHER, target);
                    } else {
                        sender.sendMessage("§cYou don't have permission to view other players' speed.");
                    }
                } else {
                    sender.sendMessage("§cUsage: /speedsmp view [player]");
                }
                break;

            case "setspeed":
                if (args.length == 3) {
                    if (sender.hasPermission("speedSMP.set")) {
                        Player target = Bukkit.getPlayer(args[1]);
                        if (target == null) {
                            sender.sendMessage("§cPlayer not found!");
                            return true;
                        }
                        try {
                            int speed = Integer.parseInt(args[2]);
                            plugin.dataManager.setPlayerSpeed(target, speed);
                            plugin.sendMessage((Player) sender, Messages.SET_SPEED, target);
                        } catch (NumberFormatException e) {
                            sender.sendMessage("§cSpeed must be a valid number!");
                        }
                    } else {
                        sender.sendMessage("§cYou don't have permission to set speed.");
                    }
                } else {
                    sender.sendMessage("§cUsage: /speedsmp setspeed <player> <amount>");
                }
                break;

            case "setstyle":
                if (args.length == 3) {
                    if (sender.hasPermission("speedSMP.set")) {
                        Player target = Bukkit.getPlayer(args[1]);
                        if (target == null) {
                            sender.sendMessage("§cPlayer not found!");
                            return true;
                        }
                        try {
                            Style style = Style.valueOf(args[2].toUpperCase());
                            plugin.dataManager.setPlayerStyle(target, style);
                            plugin.sendMessage((Player) sender, Messages.SET_STYLE, target);
                        } catch (IllegalArgumentException e) {
                            sender.sendMessage("§cInvalid style! Choose from available styles.");
                        }
                    } else {
                        sender.sendMessage("§cYou don't have permission to set style.");
                    }
                } else {
                    sender.sendMessage("§cUsage: /speedsmp setstyle <player> <style>");
                }
                break;

            case "withdraw":
                if (!(sender instanceof Player)) {
                    sender.sendMessage("Only players can use withdraw!");
                    return true;
                }
                if (args.length == 2) {
                    try {
                        int amount = Integer.parseInt(args[1]);
                        Player player = (Player) sender;

                        if (amount <= 0) {
                            sender.sendMessage("§cAmount must be greater than 0!");
                            return true;
                        }

                        if (amount <= plugin.dataManager.getPlayerSpeed(player)) {
                            ItemStack itemStack = plugin.createSpeedJar();
                            itemStack.setAmount(amount);
                            player.getInventory().addItem(itemStack);
                            plugin.dataManager.setPlayerSpeed(player, plugin.dataManager.getPlayerSpeed(player) - amount);
                            plugin.sendMessage(player, Messages.WITHDRAW, null);
                        } else {
                            sender.sendMessage("§cYou don't have enough speed to withdraw!");
                        }
                    } catch (NumberFormatException e) {
                        sender.sendMessage("§cAmount must be a valid number!");
                    }
                } else {
                    sender.sendMessage("§cUsage: /speedsmp withdraw <amount>");
                }
                break;

            case "reload":
                if (sender.hasPermission("speedSMP.reload")) {
                    plugin.configManager.reload();
                    plugin.reloadActionBarConfig();
                    plugin.messagesManager.reload();
                    sender.sendMessage("§aSpeed SMP configuration and messages reloaded!");
                } else {
                    sender.sendMessage("§cYou don't have permission to reload this plugin.");
                }
                break;

            case "debug":
                if (!sender.hasPermission("speedSMP.debug")) {
                    sender.sendMessage("§cYou don't have permission to debug.");
                    return true;
                }

                if (args.length >= 2) {
                    String subDebug = args[1].toLowerCase();

                    if (subDebug.equals("cooldown")) {
                        if (sender instanceof Player player) {
                            ActionBarListener.debugCooldowns.put(player.getUniqueId(), 100);
                            plugin.sendMessage(player, "Debug cooldown countdown started!");
                        } else {
                            sender.sendMessage("Only players can debug cooldowns!");
                        }
                    }
                    else if (subDebug.equals("actionbar")) {
                        ActionBarListener.enabled = !ActionBarListener.enabled;
                        String status = ActionBarListener.enabled ? "§aEnabled" : "§cDisabled";
                        sender.sendMessage("§7Action bar has been " + status + "§7!");
                    }
                    // الأمر المضاف حديثاً بناءً على طلبك لفحص رسائل messages.yml
                    else if (subDebug.equals("configmessage")) {
                        if (args.length == 3) {
                            if (sender instanceof Player player) {
                                try {
                                    // جلب اسم الرسالة من الإدخال وتحويله إلى صيغة الـ Enum المخصصة للرسائل
                                    Messages targetMessage = Messages.valueOf(args[2].toUpperCase());
                                    // نقوم بتمرير اللاعب كـ Target ليتم معالجة المتغيرات بشكل صحيح وتجنب مشاكل الـ Null
                                    plugin.sendMessage(player, targetMessage, player);
                                } catch (IllegalArgumentException e) {
                                    sender.sendMessage("§cInvalid message name! Please look closely at messages.yml.");
                                }
                            } else {
                                sender.sendMessage("Only players can test config messages in chat!");
                            }
                        } else {
                            sender.sendMessage("§cUsage: /speedsmp debug configmessage <MESSAGE_KEY>");
                        }
                    }
                    else {
                        sender.sendMessage("§cUsage: /speedsmp debug <cooldown/actionbar/configmessage>");
                    }
                } else {
                    sender.sendMessage("§cUsage: /speedsmp debug <cooldown/actionbar/configmessage>");
                }
                break;

            default:
                sendUsage(sender);
                break;
        }

        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage("§8=================== §bSpeedSMP §8===================");
        sender.sendMessage("§7/speedsmp view [player] §8- §eView player's speed");
        sender.sendMessage("§7/speedsmp withdraw <amount> §8- §eWithdraw speed into a jar");
        if (sender.hasPermission("speedSMP.set")) {
            sender.sendMessage("§7/speedsmp setspeed <player> <amount> §8- §eSet player's speed");
            sender.sendMessage("§7/speedsmp setstyle <player> <style> §8- §eSet player's style");
        }
        if (sender.hasPermission("speedSMP.reload")) {
            sender.sendMessage("§7/speedsmp reload §8- §eReload plugin files");
        }
        if (sender.hasPermission("speedSMP.debug")) {
            sender.sendMessage("§7/speedsmp debug <cooldown/actionbar/configmessage> §8- §eDebug options");
        }
        sender.sendMessage("§8=================================================");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 1) {
            return List.of("view", "setspeed", "setstyle", "withdraw", "reload", "debug");
        }

        String currentSubCommand = args[0].toLowerCase();

        if (args.length == 2) {
            if (currentSubCommand.equals("view") || currentSubCommand.equals("setstyle") || currentSubCommand.equals("setspeed")) {
                return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
            } else if (currentSubCommand.equals("withdraw")) {
                return List.of("<Integer>");
            } else if (currentSubCommand.equals("debug")) {
                return List.of("cooldown", "actionbar", "configmessage");
            }
        }

        if (args.length == 3) {
            if (currentSubCommand.equals("setspeed")) {
                return List.of("<Integer>");
            } else if (currentSubCommand.equals("setstyle")) {
                return Arrays.stream(Style.values()).map(Style::toString).toList();
            }
            // اقتراح تلقائي للمفاتيح الموجودة في الـ Messages Enum عند كتابة أمر الـ configmessage
            else if (currentSubCommand.equals("debug") && args[1].equalsIgnoreCase("configmessage")) {
                return Arrays.stream(Messages.values()).map(Messages::toString).toList();
            }
        }
        return List.of();
    }
}