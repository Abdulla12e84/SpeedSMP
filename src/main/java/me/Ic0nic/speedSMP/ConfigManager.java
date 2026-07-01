package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;

import java.util.List;

public class ConfigManager {
    private final SpeedSMP plugin;
    private FileConfiguration config;

    private int MAX_LEVEL=5, MIN_LEVEL=1, DEFAULT_LEVEL=1, PASSIVE_LEVEL_REQUIREMENT=3,ULTIMATE_LEVEL_REQUIREMENT=5;
    private int STORM_ULTIMATE_ANGLE_TOLERANCE=30, STORM_ULTIMATE_CHAINED_ANGLE_TOLERANCE = 15;
    private double SPEED_PER_LEVEL=0.1;
    private boolean COUNT_ENTITIES_HIT=true;
    private Inventory recipeSpeedJarInv, recipeStyleRerollInv;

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
                    recipe.setIngredient(current,Material.getMaterial(materials.get(j)));
                    recipeSpeedJarInv.setItem(2+j+(i*9),new ItemStack(Material.getMaterial(materials.get(j))));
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
                    recipe.setIngredient(current,Material.getMaterial(materials.get(j)));
                    recipeStyleRerollInv.setItem(2+j+(i*9),new ItemStack(Material.getMaterial(materials.get(j))));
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

    public void end() {

    }
    public void reload() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        loadConfig();
    }

    private void setUpDefaultInventories() {
        recipeSpeedJarInv.setItem(2,new ItemStack(Material.GOLD_BLOCK));
        recipeSpeedJarInv.setItem(3,new ItemStack(Material.DIAMOND_BLOCK));
        recipeSpeedJarInv.setItem(4,new ItemStack(Material.GOLD_BLOCK));
        recipeSpeedJarInv.setItem(11,new ItemStack(Material.DIAMOND_BLOCK));
        recipeSpeedJarInv.setItem(12,new ItemStack(Material.NETHERITE_INGOT));
        recipeSpeedJarInv.setItem(13,new ItemStack(Material.DIAMOND_BLOCK));
        recipeSpeedJarInv.setItem(20,new ItemStack(Material.GOLD_BLOCK));
        recipeSpeedJarInv.setItem(21,new ItemStack(Material.DIAMOND_BLOCK));
        recipeSpeedJarInv.setItem(22,new ItemStack(Material.GOLD_BLOCK));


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
