package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    private final SpeedSMP plugin;
    private FileConfiguration config;

    private int MAX_LEVEL=5, MIN_LEVEL=1, DEFAULT_LEVEL=1, PASSIVE_LEVEL_REQUIREMENT=3,ULTIMATE_LEVEL_REQUIREMENT=5;
    private int STORM_ULTIMATE_ANGLE_TOLERANCE=30, STORM_ULTIMATE_CHAINED_ANGLE_TOLERANCE = 15, ACTION_BAR_UPDATE=2;
    private double SPEED_PER_LEVEL=0.1;
    private boolean COUNT_ENTITIES_HIT=true;
    private Inventory recipeSpeedJarInv, recipeStyleRerollInv;
    private Inventory infoMenuInv;

    public ConfigManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    private final String[] rowNames = {"first-row","second-row","third-row"};

    public void start() {

        plugin.saveDefaultConfig();


        recipeSpeedJarInv = Bukkit.createInventory(null,27, Component.text("Recipe Speed Jar"));
        recipeSpeedJarInv.setItem(15,plugin.createSpeedJar());

        recipeStyleRerollInv = Bukkit.createInventory(null,27, Component.text("Recipe Style Reroll"));
        recipeStyleRerollInv.setItem(15,plugin.createStyleRerollJar());

        ShapedRecipe recipe = new ShapedRecipe(plugin.speedPointKey, plugin.createSpeedJar());
        recipe.shape("BAB","ACA","BAB");
        recipe.setIngredient('A', Material.GOLD_BLOCK);
        recipe.setIngredient('B', Material.DIAMOND_BLOCK);
        recipe.setIngredient('C', Material.NETHERITE_INGOT);
        Bukkit.addRecipe(recipe);

        ShapedRecipe styleRerollRecipe = new ShapedRecipe(plugin.styleRerollKey, plugin.createStyleRerollJar());
        styleRerollRecipe.shape("AAA","ABA","CCC");
        styleRerollRecipe.setIngredient('A', Material.TINTED_GLASS);
        styleRerollRecipe.setIngredient('B', Material.BEACON);
        styleRerollRecipe.setIngredient('C', Material.DIAMOND_BLOCK);
        Bukkit.addRecipe(styleRerollRecipe);


        config = plugin.getConfig();
        loadConfig();
        loadInfoMenu();

    }

    private void loadConfig() {
        MAX_LEVEL = config.getInt("max-level",5);
        MIN_LEVEL = config.getInt("min-level",0);
        DEFAULT_LEVEL = config.getInt("default-level",1);
        SPEED_PER_LEVEL = config.getDouble("speed-per-level",0.1);
        PASSIVE_LEVEL_REQUIREMENT = config.getInt("passive-level-requirement",3);
        COUNT_ENTITIES_HIT = config.getBoolean("count-entities-hit",true);
        ULTIMATE_LEVEL_REQUIREMENT = config.getInt("ultimate-level-requirement",5);
        STORM_ULTIMATE_ANGLE_TOLERANCE = config.getInt("storm-ultimate-angle-tolerance",30);
        STORM_ULTIMATE_CHAINED_ANGLE_TOLERANCE = config.getInt("storm-ultimate-chained-angle-tolerance",15);
        ACTION_BAR_UPDATE = Math.clamp(config.getInt("action-bar-update",2),1,20);

        Bukkit.removeRecipe(plugin.speedPointKey);
        Bukkit.removeRecipe(plugin.styleRerollKey);

        ShapedRecipe recipe;
        try {

            List<String> materials;

            //speed-jar
            recipe = new ShapedRecipe(plugin.speedPointKey, plugin.createSpeedJar());
            recipe.shape("ABC", "DEF", "GHI");
            char current = 'A';
            for (int i = 0; i < 3; i++) {
                materials = config.getStringList("recipes.speed-jar."+rowNames[i]);
                for (int j = 0; j < 3; j++) {
                    recipe.setIngredient(current,Material.matchMaterial(materials.get(j)));
                    recipeSpeedJarInv.setItem(2+j+(i*9),new ItemStack(Material.matchMaterial(materials.get(j))));
                    current++;
                }
            }

            Bukkit.addRecipe(recipe);

            // style-reroll
            recipe = new ShapedRecipe(plugin.styleRerollKey, plugin.createStyleRerollJar());
            recipe.shape("ABC", "DEF", "GHI");

            current = 'A';
            for (int i = 0; i < 3; i++) {
                materials = config.getStringList("recipes.style-reroll."+rowNames[i]);
                for (int j = 0; j < 3; j++) {
                    recipe.setIngredient(current,Material.matchMaterial(materials.get(j)));
                    recipeStyleRerollInv.setItem(2+j+(i*9),new ItemStack(Material.matchMaterial(materials.get(j))));
                    current++;
                }
            }


            Bukkit.addRecipe(recipe);
        } catch (Exception e) {
            recipe = new ShapedRecipe(plugin.speedPointKey, plugin.createSpeedJar());
            recipe.shape("BAB","ACA","BAB");
            recipe.setIngredient('A', Material.GOLD_BLOCK);
            recipe.setIngredient('B', Material.DIAMOND_BLOCK);
            recipe.setIngredient('C', Material.NETHERITE_INGOT);
            Bukkit.addRecipe(recipe);

            recipe = new ShapedRecipe(plugin.styleRerollKey, plugin.createStyleRerollJar());
            recipe.shape("AAA","ABA","CCC");
            recipe.setIngredient('A', Material.TINTED_GLASS);
            recipe.setIngredient('B', Material.BEACON);
            recipe.setIngredient('C', Material.DIAMOND_BLOCK);
            Bukkit.addRecipe(recipe);

            setUpDefaultInventories();
        }


    }

    public int maxLevel() {
        return MAX_LEVEL;
    }

    public int minLevel() {
        return MIN_LEVEL;
    }

    public int defaultLevel() {
        return DEFAULT_LEVEL;
    }
    public int passiveLevelRequirement() {return PASSIVE_LEVEL_REQUIREMENT;}
    public boolean countEntitiesHit() {return COUNT_ENTITIES_HIT;}

    public double speedPerLevel() {
        return SPEED_PER_LEVEL;
    }
    public int ultimateLevelRequirement() {return ULTIMATE_LEVEL_REQUIREMENT;}

    public Inventory getRecipeSpeedJarInv() {return  recipeSpeedJarInv;}
    public Inventory getRecipeStyleRerollInv() {return recipeStyleRerollInv;}

    public int stormUltimateAngleTolerance() {return  STORM_ULTIMATE_ANGLE_TOLERANCE;}
    public int stormUltimateChainedAngleTolerance() {return STORM_ULTIMATE_CHAINED_ANGLE_TOLERANCE;}
    public int actionBarUpdate() {return ACTION_BAR_UPDATE;}

    public Inventory getInfoMenuInv() { return infoMenuInv; }

    public void end() {

    }
    public void reload() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        loadConfig();
        loadInfoMenu();
    }

    private Component parseColoredText(String text) {
        if (text == null || text.isEmpty()) return Component.empty();
        // First translate legacy &-codes to section symbols
        String legacyConverted = org.bukkit.ChatColor.translateAlternateColorCodes('&', text);
        // If it contains section symbols, parse as legacy first then return
        if (legacyConverted.contains("§")) {
            // Check if it also has MiniMessage tags
            if (legacyConverted.contains("<") && legacyConverted.contains(">")) {
                // Strip legacy codes and parse as MiniMessage
                String stripped = legacyConverted.replaceAll("§[0-9a-fk-or]", "");
                return MiniMessage.miniMessage().deserialize(stripped);
            }
            return LegacyComponentSerializer.legacySection().deserialize(legacyConverted);
        }
        // Try MiniMessage
        if (text.contains("<") && text.contains(">")) {
            return MiniMessage.miniMessage().deserialize(text);
        }
        return Component.text(text);
    }

    private void loadInfoMenu() {
        // Create the inventory with the same custom title
        infoMenuInv = Bukkit.createInventory(null, 54,
                Component.text("\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE000")
                        .color(NamedTextColor.WHITE));

        ConfigurationSection itemsSection = config.getConfigurationSection("info_menu.items");
        if (itemsSection == null) return;

        for (String key : itemsSection.getKeys(false)) {
            ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);
            if (itemSection == null) continue;

            try {
                // Material
                String materialName = itemSection.getString("material", "STONE");
                Material material = Material.matchMaterial(materialName.toUpperCase());
                if (material == null) {
                    plugin.getLogger().warning("[info_menu] Invalid material '" + materialName + "' for item '" + key + "', skipping.");
                    continue;
                }

                // Slot
                int slot = itemSection.getInt("slot", 0);
                if (slot < 0 || slot > 53) {
                    plugin.getLogger().warning("[info_menu] Invalid slot " + slot + " for item '" + key + "', skipping.");
                    continue;
                }

                // Amount
                int amount = itemSection.getInt("amount", 1);
                if (amount < 1) amount = 1;
                if (amount > 64) amount = 64;

                // Create the ItemStack
                ItemStack itemStack = new ItemStack(material, amount);
                ItemMeta meta = itemStack.getItemMeta();
                if (meta == null) continue;

                // Display name
                String name = itemSection.getString("name");
                if (name != null && !name.isEmpty()) {
                    meta.displayName(parseColoredText(name));
                }

                // Lore
                List<String> loreLines = itemSection.getStringList("lore");
                if (!loreLines.isEmpty()) {
                    List<Component> loreComponents = new ArrayList<>();
                    for (String line : loreLines) {
                        loreComponents.add(parseColoredText(line));
                    }
                    meta.lore(loreComponents);
                }

                // Custom model data
                int customModelData = itemSection.getInt("custom-model-data", 0);
                if (customModelData != 0) {
                    org.bukkit.inventory.meta.components.CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
                    cmd.setFloats(List.of((float) customModelData));
                    meta.setCustomModelDataComponent(cmd);
                }

                // Glowing effect - uses enchantment glint override (Paper 1.20.5+)
                // When false, explicitly disables glint even on items with natural glow (e.g. NETHER_STAR)
                boolean glowing = itemSection.getBoolean("glowing", false);
                meta.setEnchantmentGlintOverride(glowing);

                itemStack.setItemMeta(meta);
                infoMenuInv.setItem(slot, itemStack);

            } catch (Exception e) {
                plugin.getLogger().warning("[info_menu] Error loading item '" + key + "': " + e.getMessage());
            }
        }
    }

    private void setUpDefaultInventories() {
        recipeSpeedJarInv.setItem(2,new ItemStack(Material.DIAMOND_BLOCK));
        recipeSpeedJarInv.setItem(3,new ItemStack(Material.GOLD_BLOCK));
        recipeSpeedJarInv.setItem(4,new ItemStack(Material.DIAMOND_BLOCK));
        recipeSpeedJarInv.setItem(11,new ItemStack(Material.GOLD_BLOCK));
        recipeSpeedJarInv.setItem(12,new ItemStack(Material.NETHERITE_INGOT));
        recipeSpeedJarInv.setItem(13,new ItemStack(Material.GOLD_BLOCK));
        recipeSpeedJarInv.setItem(20,new ItemStack(Material.DIAMOND_BLOCK));
        recipeSpeedJarInv.setItem(21,new ItemStack(Material.GOLD_BLOCK));
        recipeSpeedJarInv.setItem(22,new ItemStack(Material.DIAMOND_BLOCK));


        recipeStyleRerollInv.setItem(2,new ItemStack(Material.TINTED_GLASS));
        recipeStyleRerollInv.setItem(3,new ItemStack(Material.TINTED_GLASS));
        recipeStyleRerollInv.setItem(4,new ItemStack(Material.TINTED_GLASS));
        recipeStyleRerollInv.setItem(11,new ItemStack(Material.TINTED_GLASS));
        recipeStyleRerollInv.setItem(12,new ItemStack(Material.BEACON));
        recipeStyleRerollInv.setItem(13,new ItemStack(Material.TINTED_GLASS));
        recipeStyleRerollInv.setItem(20,new ItemStack(Material.DIAMOND_BLOCK));
        recipeStyleRerollInv.setItem(21,new ItemStack(Material.DIAMOND_BLOCK));
        recipeStyleRerollInv.setItem(22,new ItemStack(Material.DIAMOND_BLOCK));
    }
}
