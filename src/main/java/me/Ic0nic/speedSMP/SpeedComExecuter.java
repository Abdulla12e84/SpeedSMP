package me.Ic0nic.speedSMP;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.listeners.ActionBarListener;
import me.Ic0nic.speedSMP.enums.Messages;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SpeedComExecuter implements CommandExecutor, TabCompleter {
    private final SpeedSMP plugin;

    private static String translateAmpersandCodes(String text) {
        if (text == null) return null;
        return text.replaceAll("(?i)&([0-9A-FK-OR])", "\u00A7$1");
    }

    public SpeedComExecuter(SpeedSMP plugin) {
        this.plugin = plugin;
        if (plugin.getCommand("speedsmp") != null) {
            plugin.getCommand("speedsmp").setTabCompleter(this);
            plugin.getCommand("speedsmp").setExecutor(this);
        }
    }

    public void sendErrorMessage(CommandSender sender, String errorDetail) {
        String errorFormat = "<red>Error  : <gray>%message%";

        if (plugin.messagesManager != null) {
            String fromConfig = plugin.messagesManager.getMessage(Messages.ERROR_MESSAGE, sender instanceof Player ? (Player) sender : null, null);
            if (fromConfig != null && !fromConfig.isEmpty()) {
                errorFormat = fromConfig;
            }
        }

        String finalMessage = errorFormat.contains("%message%") ? errorFormat.replace("%message%", errorDetail) : errorFormat + " " + errorDetail;

        if (sender instanceof Player player) {
            String legacyConverted = translateAmpersandCodes(finalMessage);

            plugin.playSound(player, Sounds.ERROR);

            if (legacyConverted.contains("§")) {
                player.sendMessage(LegacyComponentSerializer.legacySection().deserialize(legacyConverted));
            } else if (legacyConverted.contains("<") || legacyConverted.contains(">")) {
                player.sendMessage(MiniMessage.miniMessage().deserialize(legacyConverted));
            } else {
                player.sendMessage(Component.text(legacyConverted));
            }
        } else {
            sender.sendMessage("§cError : " + errorDetail.replaceAll("§[0-9a-fk-or]", ""));
        }
    }

    private void sendSuccessMessage(CommandSender sender, String successDetail) {
        String successFormat = "<green>Success : <gray>%message%";

        if (plugin.messagesManager != null) {
            String fromConfig = plugin.messagesManager.getMessage(Messages.SUCCESS_MESSAGE, sender instanceof Player ? (Player) sender : null, null);
            if (fromConfig != null && !fromConfig.isEmpty()) {
                successFormat = fromConfig;
            }
        }

        String finalMessage = successFormat.contains("%message%") ? successFormat.replace("%message%", successDetail) : successFormat + " " + successDetail;

        if (sender instanceof Player player) {
            plugin.playSound(player, Sounds.SUCCESS);

            String legacyConverted = translateAmpersandCodes(finalMessage);

            if (legacyConverted.contains("§")) {
                player.sendMessage(LegacyComponentSerializer.legacySection().deserialize(legacyConverted));
            } else if (legacyConverted.contains("<") || legacyConverted.contains(">")) {
                player.sendMessage(MiniMessage.miniMessage().deserialize(legacyConverted));
            } else {
                player.sendMessage(Component.text(legacyConverted));
            }
        } else {
            sender.sendMessage("§aSuccess : " + successDetail.replaceAll("§[0-9a-fk-or]", ""));
        }
    }

    public void sendInfoMessage(CommandSender sender, String infoDetail) {
        String infoFormat = "<aqua>Info : <gray>%message%";

        if (plugin.messagesManager != null) {
            String fromConfig = plugin.messagesManager.getMessage(Messages.INFO_MESSAGE, sender instanceof Player ? (Player) sender : null, null);
            if (fromConfig != null && !fromConfig.isEmpty()) {
                infoFormat = fromConfig;
            }
        }

        String finalMessage = infoFormat.contains("%message%") ? infoFormat.replace("%message%", infoDetail) : infoFormat + " " + infoDetail;

        if (sender instanceof Player player) {
            String legacyConverted = translateAmpersandCodes(finalMessage);

            if (legacyConverted.contains("§")) {
                player.sendMessage(LegacyComponentSerializer.legacySection().deserialize(legacyConverted));
            } else if (legacyConverted.contains("<") || legacyConverted.contains(">")) {
                player.sendMessage(MiniMessage.miniMessage().deserialize(legacyConverted));
            } else {
                player.sendMessage(Component.text(legacyConverted));
            }
        } else {
            sender.sendMessage("§bInfo : " + infoDetail.replaceAll("§[0-9a-fk-or]", ""));
        }
    }

    private void safeSendMessage(CommandSender sender, Messages messageKey, Player target) {
        if (sender instanceof Player player) {
            try {
                plugin.sendMessage(player, messageKey, target);
            } catch (Exception e) {
                sendErrorMessage(sender, "Message key " + messageKey.name() + " causing an internal error!");
                e.printStackTrace();
            }
        } else {
            sender.sendMessage("§a[SpeedSMP] Command executed successfully (Console).");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "view":
                if (args.length == 1) {
                    if (!(sender instanceof Player)) {
                        sendErrorMessage(sender, "Only players can view their own speed!");
                        return true;
                    }
                    safeSendMessage(sender, Messages.VIEW, null);
                } else if (args.length == 2) {
                    if (sender.hasPermission("speedSMP.view")) {
                        Player target = Bukkit.getPlayer(args[1]);
                        if (target == null) {
                            sendErrorMessage(sender, "Player not found!");
                            return true;
                        }
                        safeSendMessage(sender, Messages.VIEW_OTHER, target);
                    } else {
                        sendErrorMessage(sender, "You don't have permission to view other players' speed.");
                        return true;
                    }
                } else {
                    sendErrorMessage(sender, "Usage: /speedsmp view [player]");
                    return true;
                }
                break;

            case "setspeed":
                if (args.length == 3) {
                    if (sender.hasPermission("speedSMP.set")) {

                        if (!(sender instanceof Player player)) {
                            sendErrorMessage(sender, "Only players can use this command.");
                            return true;
                        }

                        Player target = Bukkit.getPlayer(args[1]);
                        if (target == null) {
                            sendErrorMessage(sender, "Player not found!");
                            return true;
                        }
                        try {
                            int speed = Integer.parseInt(args[2]);
                            if (plugin.dataManager != null) {
                                plugin.abilityManager.getPlayerAbilityState(target).setSpeed( speed);
                                safeSendMessage(sender, Messages.SET_SPEED, target);

                                plugin.playSound(player, Sounds.SUCCESS);

                            } else {
                                sendErrorMessage(sender, "Internal Error: dataManager is null!");
                            }
                        } catch (NumberFormatException e) {
                            sendErrorMessage(sender, "Speed must be a valid number!");
                        }
                    } else {
                        sendErrorMessage(sender, "You don't have permission to set speed.");
                    }
                } else {
                    sendErrorMessage(sender, "Usage: /speedsmp setspeed <player> <amount>");
                }
                break;

            case "setstyle":
                if (args.length == 3) {
                    if (sender.hasPermission("speedSMP.set")) {

                        if (!(sender instanceof Player player)) {
                            sendErrorMessage(sender, "Only players can use this command.");
                            return true;
                        }

                        Player target = Bukkit.getPlayer(args[1]);
                        if (target == null) {
                            sendErrorMessage(sender, "Player not found!");
                            return true;
                        }
                        try {
                            Style style = Style.valueOf(args[2].toUpperCase());
                            if (plugin.dataManager != null) {

                                plugin.abilityManager.getPlayerAbilityState(target).setStyle(style);

                                safeSendMessage(sender, Messages.SET_STYLE, target);

                                plugin.playSound(player, Sounds.SUCCESS);
                            } else {
                                sendErrorMessage(sender, "Internal Error: dataManager is null!");
                            }
                        } catch (IllegalArgumentException e) {
                            sendErrorMessage(sender, "Invalid style! Choose from available styles.");
                        }
                    } else {
                        sendErrorMessage(sender, "You don't have permission to set style.");
                    }
                } else {
                    sendErrorMessage(sender, "Usage: /speedsmp setstyle <player> <style>");
                }
                break;

            case "withdraw":
                if (!(sender instanceof Player)) {
                    sendErrorMessage(sender, "Only players can use withdraw!");
                    return true;
                }
                if (args.length == 2) {
                    try {
                        int amount = Integer.parseInt(args[1]);
                        Player player = (Player) sender;

                        if (amount <= 0) {
                            sendErrorMessage(sender, "Amount must be greater than 0!");
                            return true;
                        }

                        PlayerAbilityState playerAbilityState =  plugin.abilityManager.getPlayerAbilityState(player);

                        if (plugin.dataManager != null) {
                            if (amount <= playerAbilityState.getSpeed()) {
                                ItemStack itemStack = plugin.createSpeedJar();
                                if (itemStack != null) {
                                    itemStack.setAmount(amount);
                                    player.getInventory().addItem(itemStack);

                                    playerAbilityState.setSpeed(playerAbilityState.getSpeed() - amount);

                                    safeSendMessage(player, Messages.WITHDRAW, null);
                                    plugin.playSound(player, Sounds.WITHDRAW);
                                } else {
                                    sendErrorMessage(sender, "Internal Error: Speed Jar item is not configured!");
                                }
                            } else {
                                sendErrorMessage(sender, "You don't have enough speed to withdraw!");
                            }
                        } else {
                            sendErrorMessage(sender, "Internal Error: dataManager is null!");
                        }
                    } catch (NumberFormatException e) {
                        sendErrorMessage(sender, "Amount must be a valid number!");
                    }
                } else {
                    sendErrorMessage(sender, "Usage: /speedsmp withdraw <amount>");
                }
                return true;

            case "reload":
                if (sender.hasPermission("speedSMP.reload")) {
                    try {
                        if (plugin.configManager != null) plugin.configManager.reload();
                        if (plugin.actionBarListener != null) plugin.actionBarListener.reloadActionBarConfig();
                        if (plugin.messagesManager != null) plugin.messagesManager.reload();
                        if (plugin.soundsManager != null) plugin.soundsManager.reload();
                        sendSuccessMessage(sender, "Speed SMP configuration and messages reloaded!");
                    } catch (Exception e) {
                        sendErrorMessage(sender, "An error occurred during reload. Check server log.");
                        e.printStackTrace();
                    }
                } else {
                    sendErrorMessage(sender, "You don't have permission to reload this plugin.");
                }
                return true;

            case "debug":
                if (!sender.hasPermission("speedSMP.debug")) {
                    sendErrorMessage(sender, "You don't have permission to debug.");
                    return true;
                }

                if (args.length >= 2) {
                    String subDebug = args[1].toLowerCase();

                    if (subDebug.equals("actionbar")) {
                        ActionBarListener.enabled = !ActionBarListener.enabled;
                        String status = ActionBarListener.enabled ? "§aEnabled" : "§cDisabled";
                        sender.sendMessage("§7Action bar has been " + status + "§7!");
                    }
                    else if (subDebug.equals("configmessage")) {
                        if (args.length == 3) {
                            if (sender instanceof Player player) {
                                try {
                                    Messages targetMessage = Messages.valueOf(args[2].toUpperCase());
                                    safeSendMessage(player, targetMessage, player);
                                } catch (IllegalArgumentException e) {
                                    sendErrorMessage(sender, "Invalid message name! Please look closely at messages.yml.");
                                }
                            } else {
                                sendErrorMessage(sender, "Only players can test config messages in chat!");
                                return true;
                            }
                        } else {
                            sendErrorMessage(sender, "Usage: /speedsmp debug configmessage <MESSAGE_KEY>");
                            return true;
                        }
                    }
                    else if (subDebug.equals("sound")) {
                        if (args.length == 3) {
                            if (sender instanceof Player player) {
                                try {
                                    Sounds targetSound = Sounds.valueOf(args[2].toUpperCase());
                                    plugin.playSound(player, targetSound);
                                    sendSuccessMessage(sender, "Playing sound: " + targetSound.name());
                                } catch (IllegalArgumentException e) {
                                    sendErrorMessage(sender, "Invalid sound name! Please look closely at sounds.yml.");
                                }
                            } else {
                                sendErrorMessage(sender, "Only players can test sounds!");
                                return true;
                            }
                        } else {
                            sendErrorMessage(sender, "Usage: /speedsmp debug sound <SOUND_KEY>");
                            return true;
                        }
                    }
                    else {
                        sendErrorMessage(sender, "Usage: /speedsmp debug <actionbar/configmessage/sound>");
                        return true;
                    }
                } else {
                    sendErrorMessage(sender, "Usage: /speedsmp debug <actionbar/configmessage/sound>");
                    return true;
                }
                break;

            case "give":
                if (args.length == 3 || args.length == 4) {
                    if (sender.hasPermission("speedsmp.give")) {
                        Player target = Bukkit.getPlayer(args[1]);
                        if (target == null) {
                            sendErrorMessage(sender, "Player not found!");
                            return true;
                        }

                        int amount = 1;
                        if (args.length == 4) {
                            try {
                                amount = Integer.parseInt(args[3]);
                                if (amount <= 0) {
                                    sendErrorMessage(sender, "Amount must be greater than 0!");
                                    return true;
                                }
                            } catch (NumberFormatException e) {
                                sendErrorMessage(sender, "Amount must be a valid number!");
                                return true;
                            }
                        }

                        ItemStack itemStack = null;
                        if (args[2].equalsIgnoreCase("speed_jar")) {
                            itemStack = plugin.createSpeedJar();
                        } else if (args[2].equalsIgnoreCase("style_reroll")) {
                            itemStack = plugin.createStyleRerollJar();
                        }

                        if (itemStack != null) {
                            itemStack.setAmount(amount);
                            target.getInventory().addItem(itemStack);
                            sendSuccessMessage(sender, "Successfully gave " + amount + "x item to " + target.getName());
                        } else {
                            sendErrorMessage(sender, "Invalid item type! Use speed_jar or style_reroll.");
                        }
                    } else {
                        sendErrorMessage(sender, "You don't have permission to give custom items.");
                        return true;
                    }
                } else {
                    sendErrorMessage(sender, "Usage: /speedsmp give <player> <item> [amount]");
                    return true;
                }
                break;

            case "info":
                if (sender instanceof Player player) {
                    if (plugin.configManager != null && plugin.configManager.getInfoMenuInv() != null) {
                        player.openInventory(plugin.configManager.getInfoMenuInv());
                        plugin.playSound(player, Sounds.OPEN);
                    } else {
                        sendErrorMessage(sender, "Info menu is not initialized!");
                    }
                } else {
                    sendErrorMessage(sender, "Pack it up, you're not a player");
                }
                return true;

            case "recipe":
                if (sender instanceof Player player) {
                    if (args.length < 2) {
                        sendErrorMessage(sender, "Usage: /speedsmp recipe <speed_jar/style_reroll>");
                        return true;
                    }

                    if (args[1].equalsIgnoreCase("speed_jar")) {
                        if (plugin.configManager != null && plugin.configManager.getRecipeSpeedJarInv() != null) {
                            player.openInventory(plugin.configManager.getRecipeSpeedJarInv());
                            plugin.playSound(player, Sounds.OPEN);
                        } else {
                            sendErrorMessage(sender, "Recipe inventory is not initialized!");
                        }
                    } else if (args[1].equalsIgnoreCase("style_reroll")) {
                        if (plugin.configManager != null && plugin.configManager.getRecipeStyleRerollInv() != null) {
                            player.openInventory(plugin.configManager.getRecipeStyleRerollInv());
                            plugin.playSound(player, Sounds.OPEN);
                        } else {
                            sendErrorMessage(sender, "Recipe inventory is not initialized!");
                        }
                    } else {
                        sendErrorMessage(sender, "Not a valid recipe type!");
                        return true;
                    }
                } else {
                    sendErrorMessage(sender, "Pack it up, you're not a player");
                    return true;
                }
                break;

            case "activateultimate":
                if (sender instanceof Player player) {
                    if (plugin.abilityManager != null) {
                        if (!plugin.abilityManager.activateUltimate(player)) {
                            plugin.playSound(player, Sounds.STILL_COOLDOWN);
                        }
                    } else {
                        sendErrorMessage(sender, "Internal Error: abilityManager is null!");
                    }
                } else {
                    sendErrorMessage(sender, "Only a player can run this command");
                    return true;
                }
                break;

            case "control":
                if (sender instanceof Player player) {
                    if (plugin.dataManager != null) {
                        boolean nowEnabled = plugin.dataManager.toggleUltimateHotkey(player);
                        if (nowEnabled) {
                            safeSendMessage(player, Messages.ULTIMATE_HOTKEY_ENABLED, null);
                            plugin.playSound(player, Sounds.HOTKEY_ENABLED);
                        } else {
                            safeSendMessage(player, Messages.ULTIMATE_HOTKEY_DISABLED, null);
                            plugin.playSound(player, Sounds.HOTKEY_DISABLED);
                        }
                    } else {
                        sendErrorMessage(sender, "Internal Error: dataManager is null!");
                    }
                } else {
                    sendErrorMessage(sender, "Only a player can run this command");
                    return true;
                }
                break;

            default:
                sendUsage(sender);
                break;
        }

        return true;
    }

    private void sendUsage(CommandSender sender) {
        if (sender instanceof Player player) {
            MiniMessage mm = MiniMessage.miniMessage();

            player.sendMessage(mm.deserialize(""));
            plugin.soundsManager.playSound(player, Sounds.SUCCESS);

            player.sendMessage(mm.deserialize("<dark_gray>╭─────── <gradient:#00E5FF:#0099FF><bold>SpeedSMP</bold></gradient> <dark_gray>──────────"));
            player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp view <gray>[player] <dark_gray>» <white>View a player's speed"));
            player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp withdraw <gray><amount> <dark_gray>» <white>Withdraw speed into a jar"));
            player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp recipe <gray><type> <dark_gray>» <white>View custom recipes"));
            player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp info <dark_gray>» <white>Open your status menu"));
            player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp activateultimate <dark_gray>» <white>Activate your ultimate"));
            player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp control <dark_gray>» <white>Toggle Shift + F ultimate activation"));

            if (sender.hasPermission("speedsmp.set")) {
                player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp setspeed <gray><player> <amount> <dark_gray>» <white>Set player's speed"));
                player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp setstyle <gray><player> <style> <dark_gray>» <white>Set player's style"));
            }

            if (sender.hasPermission("speedsmp.give")) {
                player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp give <gray><player> <item> [amount] <dark_gray>» <white>Give custom items"));
            }

            if (sender.hasPermission("speedsmp.reload")) {
                player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp reload <dark_gray>» <white>Reload plugin files"));
            }

            if (sender.hasPermission("speedsmp.debug")) {
                player.sendMessage(mm.deserialize("<gray>◆ <aqua>/speedsmp debug <gray><option> <dark_gray>» <white>Debug plugin systems"));
            }

            player.sendMessage(mm.deserialize("<dark_gray>╰─────────────────────────"));
        } else {
            sender.sendMessage("§8╭──────────────────── §b§lSpeedSMP §8────────────────────");
            sender.sendMessage("§7◆ §b/speedsmp view [player] §8» §fView a player's speed");
            sender.sendMessage("§7◆ §b/speedsmp withdraw <amount> §8» §fWithdraw speed into a jar");
            sender.sendMessage("§7◆ §b/speedsmp recipe <type> §8» §fView custom recipes");
            sender.sendMessage("§7◆ §b/speedsmp info §8» §fOpen your status menu");
            sender.sendMessage("§7◆ §b/speedsmp activateultimate §8» §fActivate your ultimate");
            sender.sendMessage("§7◆ §b/speedsmp control §8» §fToggle Shift + F ultimate activation");
            sender.sendMessage("§7◆ §b/speedsmp setspeed <player> <amount> §8» §fSet player's speed");
            sender.sendMessage("§7◆ §b/speedsmp setstyle <player> <style> §8» §fSet player's style");
            sender.sendMessage("§7◆ §b/speedsmp give <player> <item> [amount] §8» §fGive custom items");
            sender.sendMessage("§7◆ §b/speedsmp reload §8» §fReload plugin files");
            sender.sendMessage("§7◆ §b/speedsmp debug <option> §8» §fDebug plugin systems");
            sender.sendMessage("§8╰────────────────────────────────────────────────────────");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.add("view");

            if (sender.hasPermission("speedsmp.set")) {
                completions.add("setspeed");
                completions.add("setstyle");
            }
            if (sender.hasPermission("speedsmp.give")) {
                completions.add("give");
            }
            if (sender.hasPermission("speedsmp.reload")) {
                completions.add("reload");
            }
            if (sender.hasPermission("speedsmp.debug")) {
                completions.add("debug");
            }
            if (sender instanceof Player player) {
                completions.add("info");
                completions.add("recipe");
                completions.add("control");
                int level = plugin.abilityManager.getPlayerAbilityState(player).getSpeed();
                if (level > plugin.configManager.minLevel()) {
                    completions.add("withdraw");
                }
                if (level >= plugin.configManager.ultimateLevelRequirement()) {
                    completions.add("activateultimate");
                }
            }

            return org.bukkit.util.StringUtil.copyPartialMatches(args[0], completions, new ArrayList<>());
        }

        String currentSubCommand = args[0].toLowerCase();

        if (args.length == 2) {
            switch (currentSubCommand) {
                case "view":
                    if (sender.hasPermission("speedsmp.view")) {
                        completions.addAll(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
                    }
                    break;
                case "setspeed", "setstyle":
                    if (sender.hasPermission("speedsmp.set")) {
                        completions.addAll(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
                    }
                    break;
                case "give":
                    if (sender.hasPermission("speedsmp.give")) {
                        completions.addAll(Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
                    }
                    break;
                case "withdraw":
                    if (sender instanceof Player player) {
                        int currentSpeed = plugin.abilityManager.getPlayerAbilityState(player).getSpeed();
                        if (currentSpeed > plugin.configManager.minLevel()) {
                            completions.addAll(List.of("1", "5", "10", String.valueOf(currentSpeed)));
                        }
                    }
                    break;
                case "debug":
                    if (sender.hasPermission("speedsmp.debug")) {
                        completions.addAll(List.of("actionbar", "configmessage", "sound"));
                    }
                    break;
                case "recipe":
                    if (sender instanceof Player) {
                        completions.addAll(List.of("speed_jar", "style_reroll"));
                    }
                    break;
            }
            return org.bukkit.util.StringUtil.copyPartialMatches(args[1], completions, new ArrayList<>());
        }

        if (args.length == 3) {
            switch (currentSubCommand) {
                case "setspeed":
                    if (sender.hasPermission("speedsmp.set")) {
                        completions.addAll(List.of("1", "5", "10", "20"));
                    }
                    break;
                case "setstyle":
                    if (sender.hasPermission("speedsmp.set")) {
                        completions.addAll(Arrays.stream(Style.values()).map(Style::getDisplayName).toList());
                    }
                    break;
                case "give":
                    if (sender.hasPermission("speedsmp.give")) {
                        completions.addAll(List.of("speed_jar", "style_reroll"));
                    }
                    break;
                case "debug":
                    if (sender.hasPermission("speedsmp.debug")) {
                        String debugSub = args[1].toLowerCase();
                        if (debugSub.equals("configmessage")) {
                            completions.addAll(Arrays.stream(Messages.values()).map(Messages::name).toList());
                        } else if (debugSub.equals("sound")) {
                            completions.addAll(Arrays.stream(Sounds.values()).map(Sounds::name).toList());
                        }
                    }
                    break;
            }
            return org.bukkit.util.StringUtil.copyPartialMatches(args[2], completions, new ArrayList<>());
        }

        if (args.length == 4) {
            if (currentSubCommand.equals("give") && sender.hasPermission("speedsmp.give")) {
                completions.addAll(List.of("1", "5", "16", "32", "64"));
                return org.bukkit.util.StringUtil.copyPartialMatches(args[3], completions, new ArrayList<>());
            }
        }

        return List.of();
    }
}
