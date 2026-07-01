package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.List;

import javax.annotation.Nullable;
import java.util.List;


public final class SpeedSMP extends JavaPlugin {
    public DataManager dataManager = new DataManager(this);
    public ConfigManager configManager = new ConfigManager(this);
    public SoundsManager soundsManager = new SoundsManager(this);
    public AbilityManager abilityManager = new AbilityManager(this);
    public MessagesManager messagesManager = new MessagesManager(this);


    public SpeedComExecuter executor;
    public ActionBarListener actionBarListener;
    public final NamespacedKey speedPointKey = new NamespacedKey(this, "speedPoint");
    public final NamespacedKey styleRerollKey = new NamespacedKey(this, "styleReroll");


    @Override
    public void onEnable() {
        // Plugin startup logic
        configManager.start();
        dataManager.start();
        messagesManager.start();
        soundsManager.start();



        actionBarListener = new ActionBarListener(this);
        getServer().getPluginManager().registerEvents(actionBarListener, this);
        actionBarListener.start();

        getServer().getPluginManager().registerEvents(new EventListener(this), this);
        executor = new SpeedComExecuter(this);



    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        dataManager.end();
    }


    public ItemStack createSpeedJar() { // Method to create custom item
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("Speed Jar", NamedTextColor.AQUA));
        meta.lore(List.of(Component.text("Right click to get a speed point", NamedTextColor.GRAY)));
        meta.setCustomModelData(1);

        meta.getPersistentDataContainer().set(speedPointKey, PersistentDataType.BOOLEAN, true);

        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createStyleRerollJar() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("Style Reroll", NamedTextColor.AQUA));
        meta.lore(List.of(Component.text("Right click to randomly change your style", NamedTextColor.GRAY)));
        meta.setCustomModelData(2);

        meta.getPersistentDataContainer().set(styleRerollKey,PersistentDataType.BOOLEAN, true);

        item.setItemMeta(meta);
        return item;
    }

    public void sendMessage(CommandSender sender, String message) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<aqua>" + message));
    }

    public void sendMessage(Player sender , Messages messageType, @Nullable Player target) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<aqua>"+messagesManager.getMessage(messageType,sender,target)));
    }

    public void playSound(Player sender , Sounds messageType, float volume, float pitch) {

        sender.playSound(sender.getLocation(),soundsManager.getSound(messageType),volume,pitch);
    }
}
