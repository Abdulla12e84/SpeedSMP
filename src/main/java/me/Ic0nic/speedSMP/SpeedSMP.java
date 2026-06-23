package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import javax.annotation.Nullable;
import java.util.List;


public final class SpeedSMP extends JavaPlugin {
    public DataManager dataManager = new DataManager(this);
    public ConfigManager configManager = new ConfigManager(this);
    public AbilityManager abilityManager = new AbilityManager(this);
    public MessagesManager messagesManager = new MessagesManager(this);

    public SpeedComExecuter executor;
    public final NamespacedKey speedPointKey = new NamespacedKey(this, "speedPoint");


    @Override
    public void onEnable() {
        // Plugin startup logic
        // This comment has been added
        configManager.start();
        dataManager.start();
        messagesManager.start();


        getServer().getPluginManager().registerEvents(new ActionBarListener(this), this);
        getServer().getPluginManager().registerEvents(new EventListener(this), this);
        executor = new SpeedComExecuter(this);


        ShapedRecipe recipe = new ShapedRecipe(speedPointKey, createSpeedJar());
        recipe.shape("BAB","ACA","BAB");
        recipe.setIngredient('A',Material.GOLD_BLOCK);
        recipe.setIngredient('B',Material.DIAMOND_BLOCK);
        recipe.setIngredient('C',Material.NETHERITE_INGOT);
        Bukkit.addRecipe(recipe);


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
        meta.lore(List.of(Component.text("Right click to get a speed point",NamedTextColor.GRAY)));
        meta.setCustomModelData(1);

        meta.getPersistentDataContainer().set(speedPointKey, PersistentDataType.BOOLEAN, true);


        item.setItemMeta(meta);
        return item;
    }

    public void sendMessage(CommandSender sender , String message) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<aqua>"+message));
    }

    public void sendMessage(Player sender , Messages messageType, @Nullable Player target) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<aqua>"+messagesManager.getMessage(messageType,sender,target)));
    }
}
