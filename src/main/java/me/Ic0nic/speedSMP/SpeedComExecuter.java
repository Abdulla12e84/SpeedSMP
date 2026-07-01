package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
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
                            return false;
                        }
                        plugin.sendMessage((Player) sender, Messages.VIEW_OTHER, target);
                    } else {
                        sender.sendMessage("§cYou don't have permission to view other players' speed.");
                        return false;
                    }
                } else {
                    sender.sendMessage("§cUsage: /speedsmp view [player]");
                    return false;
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
                        return false;
                    }
                } else {
                    sender.sendMessage("§cUsage: /speedsmp setspeed <player> <amount>");
                    return false;
                }
                break;

            case "setstyle":
                if (args.length == 3) {
                    if (sender.hasPermission("speedSMP.set")) {
                        Player target = Bukkit.getPlayer(args[1]);
                        if (target == null) {
                            sender.sendMessage("§cPlayer not found!");
                            return false;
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
                            return false;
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
                    plugin.actionBarListener.reloadActionBarConfig();
                    plugin.messagesManager.reload();
                    sender.sendMessage("§aSpeed SMP configuration and messages reloaded!");
                } else {
                    sender.sendMessage("§cYou don't have permission to reload this plugin.");
                }
                break;

            case "debug":
                if (!sender.hasPermission("speedSMP.debug")) {
                    sender.sendMessage("§cYou don't have permission to debug.");
                    return false;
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
                                    return false;
                                }
                            } else {
                                sender.sendMessage("Only players can test config messages in chat!");
                                return false;
                            }
                        } else {
                            sender.sendMessage("§cUsage: /speedsmp debug configmessage <MESSAGE_KEY>");
                            return false;
                        }
                    }
                    else {
                        sender.sendMessage("§cUsage: /speedsmp debug <cooldown/actionbar/configmessage>");
                        return false;
                    }
                } else {
                    sender.sendMessage("§cUsage: /speedsmp debug <cooldown/actionbar/configmessage>");
                    return false;
                }
                break;
            case "give":
                if (args.length == 3) {
                    if (sender.hasPermission("speedSMP.give")) {
                        Player target = Bukkit.getPlayer(args[1]);
                        if (target == null) {
                            sender.sendMessage("§cPlayer not found!");
                            return false;
                        }


                        ItemStack itemStack;
                        if (args[2].equalsIgnoreCase("speed_jar")) {
                            itemStack = plugin.createSpeedJar();
                            target.getInventory().addItem(itemStack);
                        }else if (args[2].equalsIgnoreCase("style_reroll")) {
                            itemStack = plugin.createStyleRerollJar();
                            target.getInventory().addItem(itemStack);
                        }

                    } else {
                        sender.sendMessage("§cYou don't have permission to give custom items.");
                        return false;
                    }
                } else {
                    sender.sendMessage("§cUsage: /speedsmp give [player] [item]");
                    return false;
                }
                break;

            case "info":
                if (sender instanceof Player player) {
                    Inventory inventory = Bukkit.createInventory(null, 54, Component.text("\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE000").color(NamedTextColor.WHITE));
                    player.openInventory(inventory);
                } else {
                    sender.sendMessage("§cPack it up, you're not a player");
                }
                break;

            case "recipe":
                if (sender instanceof Player player) {
                    if (args[1].equalsIgnoreCase("speed_jar")) {
                        player.openInventory(plugin.configManager.getRecipeSpeedJarInv());
                    } else if (args[1].equalsIgnoreCase("style_reroll")) {
                        player.openInventory(plugin.configManager.getRecipeStyleRerollInv());
                    } else {
                        sender.sendMessage("§cNot valid");
                        return false;
                    }
                } else {
                    sender.sendMessage("§cPack it up, you're not a player");
                    return false;
                }
                break;

            case "activateultimate":
                if (sender instanceof Player player) {
                    if (!plugin.abilityManager.activateUltimate(player))
                        sender.sendMessage("The ultimate is in cooldown, or you don't have enough level");

                } else {
                    sender.sendMessage("only a player can run this command");
                    return false;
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
            List<String> completions = new ArrayList<>(List.of("view"));
            if (sender.hasPermission("speedsmp.set")) {
                completions.add("setSpeed");
                completions.add("setStyle");
            }
            if (sender.hasPermission("speedSMP.reload")) {
                completions.add("reload");
            }
            if (sender.hasPermission("speedSMP.debug")) {
                completions.add("debug");
            }
            if (sender.hasPermission("speedsmp.give")) {
                completions.add("give");
            }
            if (sender instanceof Player player) {
                completions.add("info");
                completions.add("recipe");
                int level = plugin.dataManager.getPlayerSpeed(player);
                if (level > plugin.configManager.minLevel())
                    completions.add("withdraw");
                if (level >= plugin.configManager.ultimateLevelRequirement())
                    completions.add("activateUltimate");
            }
            return completions;
        }

        String currentSubCommand = args[0].toLowerCase();

        if (args.length == 2) {
            switch (currentSubCommand) {
                case "view":
                    if (sender.hasPermission("speedSMP.view")) {
                        return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
                    }
                    break;
                case "setspeed", "setstyle":
                    if (sender.hasPermission("speedSMP.set")) {
                        return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
                    }
                    break;
                case "give":
                    if (sender.hasPermission("speedSMP.give")) {
                        return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();
                    }
                    break;
                case "withdraw":
                    if (sender instanceof Player player) {
                        if (plugin.dataManager.getPlayerSpeed(player) > plugin.configManager.minLevel())
                            return List.of("<Integer>");
                    }
                    break;
                case "debug":
                    if (sender.hasPermission("speedSMP.debug")) {
                        return List.of("cooldown", "actionbar", "configmessage");
                    }
                    break;
                case "recipe" :
                    if (sender instanceof Player) {
                        return List.of("speed_Jar", "style_Reroll");
                    }
                    break;
            }
        }

        if (args.length == 3) {

            switch (currentSubCommand) {
                case "setspeed":
                    if (sender.hasPermission("speedSMP.set")) {
                        return List.of("<Integer>");
                    }
                    break;
                case "setstyle":
                    if (sender.hasPermission("speedSMP.set")) {
                        return Arrays.stream(Style.values()).map(Style::toString).toList();
                    }
                    break;
                case "debug","configmessage":
                    // اقتراح تلقائي للمفاتيح الموجودة في الـ Messages Enum عند كتابة أمر الـ configmessage
                    if (sender.hasPermission("speedSMP.debug")) {
                        return Arrays.stream(Messages.values()).map(Messages::toString).toList();
                    }
                    break;
                case "give":
                    if (sender.hasPermission("speedSMP.give")) {
                        return List.of("speed_Jar", "style_Reroll");
                    }
                    break;
            }

        }
        return List.of();
    }
}