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
    public AbilityManager abilityManager = new AbilityManager(this);
    public MessagesManager messagesManager = new MessagesManager(this);

    public SpeedComExecuter executor;
    public final NamespacedKey speedPointKey = new NamespacedKey(this, "speedPoint");
    public final NamespacedKey styleRerollKey = new NamespacedKey(this, "styleReroll");

    // تعريف ملف الأكشن بار الجديد ومتغيراته
    private File actionBarFile;
    private FileConfiguration actionBarConfig;

    @Override
    public void onEnable() {
        // Plugin startup logic
        configManager.start();
        dataManager.start();
        messagesManager.start();


        // إنشاء وحفظ ملف actionbar.yml الجديد تلقائياً
        createActionBarConfig();

        getServer().getPluginManager().registerEvents(new ActionBarListener(this), this);
        getServer().getPluginManager().registerEvents(new EventListener(this), this);
        executor = new SpeedComExecuter(this);

        ShapedRecipe recipe = new ShapedRecipe(speedPointKey, createSpeedJar());
        recipe.shape("BAB","ACA","BAB");
        recipe.setIngredient('A', Material.GOLD_BLOCK);
        recipe.setIngredient('B', Material.DIAMOND_BLOCK);
        recipe.setIngredient('C', Material.NETHERITE_INGOT);
        Bukkit.addRecipe(recipe);

        ShapedRecipe styleRerollRecipe = new ShapedRecipe(styleRerollKey, createStyleRerollJar());
        styleRerollRecipe.shape("AAA","ABA","CCC");
        styleRerollRecipe.setIngredient('A', Material.TINTED_GLASS);
        styleRerollRecipe.setIngredient('B', Material.BEACON);
        styleRerollRecipe.setIngredient('C', Material.DIAMOND_BLOCK);
        Bukkit.addRecipe(styleRerollRecipe);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        dataManager.end();
    }

    // ====================================================================
    // 🛠️ نظام إدارة ملف actionbar.yml المخصص
    // ====================================================================

    // دالة لإنشاء ملف الأكشن بار بنسخه من الـ resources إذا لم يكن موجوداً
    private void createActionBarConfig() {
        actionBarFile = new File(getDataFolder(), "actionbar.yml");

        if (!actionBarFile.exists()) {
            actionBarFile.getParentFile().mkdirs();
            // سيقوم بنسخ الملف المجهز مسبقاً داخل مجلد resources في مشروعك
            saveResource("actionbar.yml", false);
        }

        actionBarConfig = YamlConfiguration.loadConfiguration(actionBarFile);
    }

    // دالة جلب بيانات ملف الـ actionbar.yml للاستخدام في الأكشن بار أو الكوماندات
    public FileConfiguration getActionBarConfig() {
        return this.actionBarConfig;
    }

    // دالة لحفظ الملف في حال عدلت على إعداداته من داخل اللعبة
    public void saveActionBarConfig() {
        try {
            getActionBarConfig().save(actionBarFile);
        } catch (IOException e) {
            getLogger().severe("Could not save actionbar.yml!");
        }
    }

    // دالة لعمل ريلود للملف عند كتابة أمر الـ reload
    public void reloadActionBarConfig() {
        if (actionBarFile == null) {
            actionBarFile = new File(getDataFolder(), "actionbar.yml");
        }
        actionBarConfig = YamlConfiguration.loadConfiguration(actionBarFile);
    }

    // ====================================================================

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
}
