package me.Ic0nic.speedSMP.commandExecutor;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.commandExecutor.commands.*;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class SpeedComExecuter implements CommandExecutor , TabCompleter {
    public final SpeedSMP plugin;
    private final LinkedHashMap<String, AbstractCommand> commands = new LinkedHashMap<>();
    private static String translateAmpersandCodes(String text) {
        if (text == null) return null;
        return text.replaceAll("(?i)&([0-9A-FK-OR])", "\u00A7$1");
    }

    public SpeedComExecuter(SpeedSMP plugin) {
        this.plugin = plugin;
        PluginCommand pluginCommand = plugin.getCommand("speedSMP");
        if (pluginCommand != null) {
            pluginCommand.setTabCompleter(this);
            pluginCommand.setExecutor(this);
        }

        AbstractCommand command = new ViewCommand(this);
        commands.put(command.getName(), command);

        command = new ActivateUltimateCommand(this);
        commands.put(command.getName(), command);

        command = new ControlCommand(this);
        commands.put(command.getName(), command);

        command = new DebugCommand(this);
        commands.put(command.getName(), command);

        command = new GiveCommand(this);
        commands.put(command.getName(), command);

        command = new InfoCommand(this);
        commands.put(command.getName(), command);

        command = new RecipeCommand(this);
        commands.put(command.getName(), command);

        command = new ReloadCommand(this);
        commands.put(command.getName(), command);

        command = new UpdateCheckCommand(this);
        commands.put(command.getName(), command);

        command = new SetSpeedCommand(this);
        commands.put(command.getName(), command);

        command = new SetStyleCommand(this);
        commands.put(command.getName(), command);

        command = new WithdrawCommand(this);
        commands.put(command.getName(), command);


    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, String[] args) {
        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        AbstractCommand command = commands.get(args[0].toLowerCase());

        if (command == null) {
            sendUsage(sender);
            return false;
        }

        if (!command.hasPermission(sender)) {
            sendErrorMessage(sender,"You don't have permission to run this command.");
            return false;
        }

        return command.execute(sender, args);
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, String[] args) {

        if (args.length == 1) {
            List<String> completions = new ArrayList<>();

            for (AbstractCommand command : commands.values()) {
                if (!command.hasPermission(sender)) continue;
                completions.add(command.getName());
            }

            return org.bukkit.util.StringUtil.copyPartialMatches(args[0], completions, new ArrayList<>());
        }

        String currentSubCommand = args[0].toLowerCase();

        AbstractCommand command = commands.get(currentSubCommand);
        if (command == null) return List.of();
        if (!command.hasPermission(sender)) return List.of();
        return org.bukkit.util.StringUtil.copyPartialMatches(args[args.length-1], command.tabComplete(sender, args), new ArrayList<>());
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

    public void sendSuccessMessage(CommandSender sender, String successDetail) {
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

    public void sendInfoMessage(CommandSender sender, Component infoDetail) {
        String infoFormat = "<aqua>Info : <gray>%message%";

        if (plugin.messagesManager != null) {
            String fromConfig = plugin.messagesManager.getMessage(Messages.INFO_MESSAGE, sender instanceof Player ? (Player) sender : null, null);
            if (fromConfig != null && !fromConfig.isEmpty()) {
                infoFormat = fromConfig;
            }
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Info : ").append(infoDetail));
            return;
        }

        String legacyConverted = translateAmpersandCodes(infoFormat);
        Component format;
        if (legacyConverted.contains("§")) {
            format = LegacyComponentSerializer.legacySection().deserialize(legacyConverted);
        } else if (legacyConverted.contains("<") || legacyConverted.contains(">")) {
            format = MiniMessage.miniMessage().deserialize(legacyConverted);
        } else {
            format = Component.text(legacyConverted);
        }

        if (legacyConverted.contains("%message%")) {
            format = format.replaceText(TextReplacementConfig.builder().matchLiteral("%message%").replacement(infoDetail).build());
        } else {
            format = format.append(Component.space()).append(infoDetail);
        }
        player.sendMessage(format);
    }

    public void safeSendMessage(CommandSender sender, Messages messageKey, Player target) {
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
}
