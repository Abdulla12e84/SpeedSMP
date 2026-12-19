package me.Ic0nic.speedSMP.managers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.managers.placeholder.PlaceholderUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public class ConfigManager {
    private final SpeedSMP plugin;
    private FileConfiguration config;

    private int MAX_LEVEL=5, MIN_LEVEL=1, DEFAULT_LEVEL=1, PASSIVE_LEVEL_REQUIREMENT=3,ULTIMATE_LEVEL_REQUIREMENT=5;
    private int STORM_ULTIMATE_ANGLE_TOLERANCE=30, STORM_ULTIMATE_CHAINED_ANGLE_TOLERANCE = 15, ACTION_BAR_UPDATE=2;
    private double SPEED_PER_LEVEL=0.1;
    private boolean COUNT_ENTITIES_HIT=true;
    private Inventory recipeSpeedJarInv, recipeStyleRerollInv;
    private Inventory infoMenuInv;
    private Component infoMenuTitle;
    private final Map<String, ItemStack> infoMenuItems = new HashMap<>();

    private static final int[] DEFAULT_CARD_SLOTS = {11, 13, 15, 20, 22, 24, 29, 31, 33};
    private Component cardsMenuTitle = Component.text("Pick a Card", NamedTextColor.AQUA);
    private int[] cardsMenuSlots = DEFAULT_CARD_SLOTS;
    private int cardsMenuRevealTicks = 40;
    private ItemStack cardsMenuFiller, cardsMenuHiddenCard;
    private Component cardsMenuChosenLore, cardsMenuNotPickedLore;
    private final Map<String, ItemStack> cardsMenuItems = new HashMap<>();
    private final Map<Integer, ItemStack> cardsMenuDecorations = new HashMap<>();
    private int cardsMenuSize = 54;
    private boolean cardsMenuFillEmpty = true, cardsMenuAllowDuplicates = true, cardsMenuAllowCurrentStyle = true, cardsMenuCloseAfterReveal = true;
    private boolean cardsMenuChosenGlowing = true, cardsMenuNotPickedGlowing = false;
    private boolean cardsMenuOpenSound = true, cardsMenuPickSound = true;

    private Material speedJarMaterial = Material.NETHER_STAR;
    private Component speedJarName = Component.text("Speed Jar", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false);
    private List<Component> speedJarLore = List.of(Component.text("Right click to get a speed point", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
    private float speedJarCustomModelData = 1.0f;
    private boolean speedJarGlowing = false;
    private boolean speedJarConsumable = true;
    private float speedJarConsumeSeconds = 1.6f;
    private io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation speedJarConsumeAnimation = io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation.DRINK;
    private boolean speedJarConsumeParticles = false;
    private net.kyori.adventure.key.Key speedJarConsumeSound = net.kyori.adventure.key.Key.key("entity.generic.drink");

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
        config.options().copyDefaults(true);
        plugin.saveConfig();
        loadConfig();
        loadInfoMenu();
        loadCardsMenu();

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
        loadSpeedJarConfig();

        Bukkit.removeRecipe(plugin.speedPointKey);
        Bukkit.removeRecipe(plugin.styleRerollKey);

        ShapedRecipe recipe;
        try {

            List<String> materials;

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
        }
        catch (Exception e) {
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


        for (Style style : Style.values()) {
            style.configData.load(config.getConfigurationSection("abilities." + style.name().toLowerCase()));
        }

        boolean atleast_one_style_enabled = false;
        for (Style style : Style.values()) {
            if (style.isEnabled()) {
                atleast_one_style_enabled = true;
                break;
            }
        }

        if (!atleast_one_style_enabled) {
            plugin.getLogger().severe("force enabling phantom because no other styles are allowed");
            ConfigurationSection phantomSection = config.getConfigurationSection("abilities.phantom");
            phantomSection.set("enabled", true);
            Style.PHANTOM.configData.load(phantomSection);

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

    public Inventory createInfoMenu(Player player) {
        if (infoMenuInv == null) return null;

        Inventory inventory = Bukkit.createInventory(null, infoMenuInv.getSize(), infoMenuTitle);
        for (int slot = 0; slot < infoMenuInv.getSize(); slot++) {
            ItemStack item = infoMenuInv.getItem(slot);
            if (item == null) continue;
            inventory.setItem(slot, PlaceholderUtil.apply(player, item));
        }
        return inventory;
    }

    /**
     * Retrieves a copy of an item of the info menu
     *
     * @param key The item key in config.yml under info_menu.items (e.g. "storm")
     * @return A copy of the item, or null if the info menu has no such item
     */
    public ItemStack getInfoMenuItem(String key) {
        ItemStack item = infoMenuItems.get(key.toLowerCase());
        return item == null ? null : item.clone();
    }

    public int getCardsMenuSize() { return cardsMenuSize; }
    public boolean cardsMenuFillEmpty() { return cardsMenuFillEmpty; }
    public boolean cardsMenuAllowDuplicates() { return cardsMenuAllowDuplicates; }
    public boolean cardsMenuAllowCurrentStyle() { return cardsMenuAllowCurrentStyle; }
    public boolean cardsMenuCloseAfterReveal() { return cardsMenuCloseAfterReveal; }
    public boolean cardsMenuChosenGlowing() { return cardsMenuChosenGlowing; }
    public boolean cardsMenuNotPickedGlowing() { return cardsMenuNotPickedGlowing; }
    public boolean cardsMenuOpenSound() { return cardsMenuOpenSound; }
    public boolean cardsMenuPickSound() { return cardsMenuPickSound; }
    public Map<Integer, ItemStack> getCardsMenuDecorations() {
        Map<Integer, ItemStack> copy = new HashMap<>();
        cardsMenuDecorations.forEach((slot, item) -> copy.put(slot, item.clone()));
        return copy;
    }
    public Component getCardsMenuTitle() { return cardsMenuTitle; }
    public int[] getCardsMenuSlots() { return cardsMenuSlots.clone(); }
    public int getCardsMenuRevealTicks() { return cardsMenuRevealTicks; }
    public ItemStack getCardsMenuFiller() { return cardsMenuFiller.clone(); }
    public ItemStack getCardsMenuHiddenCard() { return cardsMenuHiddenCard.clone(); }
    public Component getCardsMenuChosenLore() { return cardsMenuChosenLore; }
    public Component getCardsMenuNotPickedLore() { return cardsMenuNotPickedLore; }

    /**
     * Retrieves a copy of the revealed card of a style
     *
     * @param key The style name (e.g. "storm"), the key under cards_menu.items in config.yml
     * @return A copy of the item, or null if the cards menu has no item for that style
     */
    public ItemStack getCardsMenuItem(String key) {
        ItemStack item = cardsMenuItems.get(key.toLowerCase());
        return item == null ? null : item.clone();
    }

    public void end() {

    }
    public void reload() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        loadConfig();
        loadInfoMenu();
        loadCardsMenu();
        if (plugin.digestibleSlimeListener != null) plugin.digestibleSlimeListener.registerRecipe();
    }

    private Component parseColoredText(String text) {
        if (text == null || text.isEmpty()) return Component.empty();

        String legacyConverted = org.bukkit.ChatColor.translateAlternateColorCodes('&', text);

        if (legacyConverted.contains("§")) {

            if (legacyConverted.contains("<") && legacyConverted.contains(">")) {

                String stripped = legacyConverted.replaceAll("§[0-9a-fk-or]", "");
                return MiniMessage.miniMessage().deserialize(stripped);
            }
            return LegacyComponentSerializer.legacySection().deserialize(legacyConverted);
        }

        if (text.contains("<") && text.contains(">")) {
            return MiniMessage.miniMessage().deserialize(text);
        }
        return Component.text(text);
    }

    private void loadInfoMenu() {

        infoMenuItems.clear();

        infoMenuTitle = Component.text("\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE000")
                        .color(NamedTextColor.WHITE);
        infoMenuInv = Bukkit.createInventory(null, 54, infoMenuTitle);

        ConfigurationSection itemsSection = config.getConfigurationSection("info_menu.items");
        if (itemsSection == null) return;

        for (String key : itemsSection.getKeys(false)) {
            ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);
            if (itemSection == null) continue;

            try {

                String materialName = itemSection.getString("material", "STONE");
                Material material = Material.matchMaterial(materialName.toUpperCase());
                if (material == null) {
                    plugin.getLogger().warning("[info_menu] Invalid material '" + materialName + "' for item '" + key + "', skipping.");
                    continue;
                }

                int slot = itemSection.getInt("slot", 0);
                if (slot < 0 || slot > 53) {
                    plugin.getLogger().warning("[info_menu] Invalid slot " + slot + " for item '" + key + "', skipping.");
                    continue;
                }

                int amount = itemSection.getInt("amount", 1);
                if (amount < 1) amount = 1;
                if (amount > 64) amount = 64;

                ItemStack itemStack = new ItemStack(material, amount);
                ItemMeta meta = itemStack.getItemMeta();
                if (meta == null) continue;

                String name = itemSection.getString("name");
                if (name != null && !name.isEmpty()) {
                    meta.displayName(parseColoredText(name));
                }

                List<String> loreLines = itemSection.getStringList("lore");
                if (!loreLines.isEmpty()) {
                    List<Component> loreComponents = new ArrayList<>();
                    for (String line : loreLines) {
                        loreComponents.add(parseColoredText(line));
                    }
                    meta.lore(loreComponents);
                }

                int customModelData = itemSection.getInt("custom-model-data", 0);
                if (customModelData != 0) {
                    CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
                    cmd.setFloats(List.of((float) customModelData));
                    meta.setCustomModelDataComponent(cmd);
                }

                boolean glowing = itemSection.getBoolean("glowing", false);
                meta.setEnchantmentGlintOverride(glowing);

                itemStack.setItemMeta(meta);
                infoMenuInv.setItem(slot, itemStack);
                infoMenuItems.put(key.toLowerCase(), itemStack.clone());

            } catch (Exception e) {
                plugin.getLogger().warning("[info_menu] Error loading item '" + key + "': " + e.getMessage());
            }
        }
    }

    /**
     * Builds an item from a config section (material, amount, name, lore, custom-model-data and glowing)
     *
     * @param section The item's configuration section
     * @param menu The menu name, used in warnings
     * @param key The item key, used in warnings
     * @param defaultMaterial The material to use when the section has none
     * @return The item, or null if it is invalid
     */
    private ItemStack buildItem(ConfigurationSection section, String menu, String key, String defaultMaterial) {
        String materialName = section.getString("material", defaultMaterial);
        Material material = Material.matchMaterial(materialName.toUpperCase());
        if (material == null) {
            plugin.getLogger().warning("[" + menu + "] Invalid material '" + materialName + "' for item '" + key + "', skipping.");
            return null;
        }

        int amount = Math.clamp(section.getInt("amount", 1), 1, 64);

        ItemStack itemStack = new ItemStack(material, amount);
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return null;

        String name = section.getString("name");
        if (name != null && !name.isEmpty()) {
            meta.displayName(parseColoredText(name));
        }

        List<String> loreLines = section.getStringList("lore");
        if (!loreLines.isEmpty()) {
            List<Component> loreComponents = new ArrayList<>();
            for (String line : loreLines) {
                loreComponents.add(parseColoredText(line));
            }
            meta.lore(loreComponents);
        }

        int customModelData = section.getInt("custom-model-data", 0);
        if (customModelData != 0) {
            CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
            cmd.setFloats(List.of((float) customModelData));
            meta.setCustomModelDataComponent(cmd);
        }

        meta.setEnchantmentGlintOverride(section.getBoolean("glowing", false));

        itemStack.setItemMeta(meta);
        return itemStack;
    }

    /**
     * Loads the cards_menu section of config.yml (the "Pick a Card" menu of the Style Reroll),
     * invalid values are skipped with a warning and replaced by the defaults
     */
    private void loadCardsMenu() {

        cardsMenuItems.clear();
        cardsMenuDecorations.clear();

        ConfigurationSection menu = config.getConfigurationSection("cards_menu");
        if (menu == null) menu = config.createSection("cards_menu");
        String title = menu.getString("title", "\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE001\uE002");
        cardsMenuTitle = parseColoredText(title).decoration(TextDecoration.ITALIC, false);

        cardsMenuRevealTicks = Math.clamp(menu.getInt("reveal-ticks", 40), 1, 600);

        int size = menu.getInt("size", 54);
        if (size < 9 || size > 54 || size % 9 != 0) {
            plugin.getLogger().warning("[cards_menu] Invalid size " + size + " (must be 9, 18, 27, 36, 45 or 54), using 54.");
            size = 54;
        }
        cardsMenuSize = size;

        cardsMenuFillEmpty = menu.getBoolean("fill-empty-slots", true);
        cardsMenuAllowDuplicates = menu.getBoolean("allow-duplicate-styles", true);
        cardsMenuAllowCurrentStyle = menu.getBoolean("allow-current-style", true);
        cardsMenuCloseAfterReveal = menu.getBoolean("close-after-reveal", true);
        cardsMenuChosenGlowing = menu.getBoolean("chosen-glowing", true);
        cardsMenuNotPickedGlowing = menu.getBoolean("not-picked-glowing", false);
        cardsMenuOpenSound = menu.getBoolean("open-sound", true);
        cardsMenuPickSound = menu.getBoolean("pick-sound", true);


        int[] slots = DEFAULT_CARD_SLOTS;
        List<Integer> slotList = menu.getIntegerList("card-slots");
        if (!slotList.isEmpty()) {
            LinkedHashSet<Integer> valid = new LinkedHashSet<>();
            for (int slot : slotList) {
                if (slot < 0 || slot >= cardsMenuSize) {
                    plugin.getLogger().warning("[cards_menu] Invalid card slot " + slot + " for a menu of size " + cardsMenuSize + ", skipping.");
                    continue;
                }
                valid.add(slot);
            }
            if (valid.isEmpty()) {
                plugin.getLogger().warning("[cards_menu] No valid card-slots, using the defaults.");
            } else {
                slots = valid.stream().mapToInt(Integer::intValue).toArray();
            }
        }
        if (slots == DEFAULT_CARD_SLOTS && cardsMenuSize < 54) {
            slots = Arrays.stream(DEFAULT_CARD_SLOTS).filter(slot -> slot < cardsMenuSize).toArray();
        }
        cardsMenuSlots = slots;

        cardsMenuFiller = loadMenuItem(menu, "filler", "cards_menu", "GRAY_STAINED_GLASS_PANE", " ", null);
        cardsMenuHiddenCard = loadMenuItem(menu, "hidden-card", "cards_menu", "PAPER", "<aqua><i:false>Mystery Card",
                List.of("<gray><i:false>Click to reveal your new style"));

        cardsMenuChosenLore = parseColoredText(menu.getString("chosen-lore", "<aqua>◆ Your new style"))
                .decoration(TextDecoration.ITALIC, false);
        cardsMenuNotPickedLore = parseColoredText(menu.getString("not-picked-lore", "<gray>◆ Not picked"))
                .decoration(TextDecoration.ITALIC, false);

        ConfigurationSection decorations = menu.getConfigurationSection("decorations");
        if (decorations != null) {
            for (String key : decorations.getKeys(false)) {
                ConfigurationSection decoSection = decorations.getConfigurationSection(key);
                if (decoSection == null) continue;
                try {
                    int slot = decoSection.getInt("slot", 0);
                    if (slot < 0 || slot >= cardsMenuSize) {
                        plugin.getLogger().warning("[cards_menu] Invalid slot " + slot + " for decoration '" + key + "', skipping.");
                        continue;
                    }
                    ItemStack item = buildItem(decoSection, "cards_menu", key, "STONE");
                    if (item != null) cardsMenuDecorations.put(slot, item);
                } catch (Exception e) {
                    plugin.getLogger().warning("[cards_menu] Error loading decoration '" + key + "': " + e.getMessage());
                }
            }
        }

        ConfigurationSection itemsSection = config.getConfigurationSection("info_menu.items");
        if (itemsSection == null) return;

        for (String key : itemsSection.getKeys(false)) {
            ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);
            if (itemSection == null) continue;

            try {
                ItemStack item = buildItem(itemSection, "cards_menu", key, "NETHER_STAR");
                if (item != null) cardsMenuItems.put(key.toLowerCase(), item);
            } catch (Exception e) {
                plugin.getLogger().warning("[cards_menu] Error loading item '" + key + "': " + e.getMessage());
            }
        }
    }

    /**
     * Loads a single item of a menu (filler, hidden card), it falls back to the defaults when it is missing or invalid
     *
     * @param menu The menu's configuration section
     * @param key The item key inside the menu
     * @param menuName The menu name, used in warnings
     * @param defaultMaterial The material used for the default item
     * @param defaultName The name used for the default item
     * @param defaultLore The lore used for the default item, can be null
     * @return The item, never null
     */
    private ItemStack loadMenuItem(ConfigurationSection menu, String key, String menuName, String defaultMaterial, String defaultName, List<String> defaultLore) {
        ConfigurationSection section = menu.getConfigurationSection(key);
        ItemStack item = null;
        if (section != null) {
            try {
                item = buildItem(section, menuName, key, defaultMaterial);
            } catch (Exception e) {
                plugin.getLogger().warning("[" + menuName + "] Error loading item '" + key + "': " + e.getMessage());
            }
        }
        if (item == null) {
            item = new ItemStack(Material.matchMaterial(defaultMaterial));
            ItemMeta meta = item.getItemMeta();
            meta.displayName(parseColoredText(defaultName));
            if (defaultLore != null) {
                List<Component> lore = new ArrayList<>();
                for (String line : defaultLore) lore.add(parseColoredText(line));
                meta.lore(lore);
            }
            item.setItemMeta(meta);
        }
        return item;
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

    private void loadSpeedJarConfig() {
        String materialName = config.getString("speed-jar.material", "NETHER_STAR");
        Material matched = materialName != null ? Material.matchMaterial(materialName.toUpperCase()) : null;
        if (matched == null) {
            plugin.getLogger().warning("Invalid speed-jar.material '" + materialName + "', defaulting to NETHER_STAR.");
            matched = Material.NETHER_STAR;
        }
        speedJarMaterial = matched;

        String rawName = config.getString("speed-jar.name", "<aqua>Speed Jar");
        speedJarName = parseColoredText(rawName).decorationIfAbsent(net.kyori.adventure.text.format.TextDecoration.ITALIC, net.kyori.adventure.text.format.TextDecoration.State.FALSE);

        List<String> rawLore = config.getStringList("speed-jar.lore");
        if (rawLore.isEmpty() && !config.contains("speed-jar.lore")) {
            speedJarLore = List.of(Component.text("Right click to get a speed point", NamedTextColor.GRAY)
                    .decoration(net.kyori.adventure.text.format.TextDecoration.ITALIC, false));
        } else {
            speedJarLore = rawLore.stream()
                    .map(line -> parseColoredText(line).decorationIfAbsent(net.kyori.adventure.text.format.TextDecoration.ITALIC, net.kyori.adventure.text.format.TextDecoration.State.FALSE))
                    .toList();
        }

        speedJarCustomModelData = (float) config.getDouble("speed-jar.custom-model-data", 1.0);
        speedJarGlowing = config.getBoolean("speed-jar.glowing", false);
        speedJarConsumable = config.contains("speed-jar.consumable")
                ? config.getBoolean("speed-jar.consumable", true)
                : config.getBoolean("speed-jar-consumable", true);
        speedJarConsumeSeconds = (float) Math.max(0.05, config.getDouble("speed-jar.consume-seconds", 1.6));
        speedJarConsumeParticles = config.getBoolean("speed-jar.consume-particles", false);

        String animName = config.getString("speed-jar.consume-animation", "DRINK");
        try {
            speedJarConsumeAnimation = io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation.valueOf(animName.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid speed-jar.consume-animation '" + animName + "', defaulting to DRINK.");
            speedJarConsumeAnimation = io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation.DRINK;
        }

        String soundKey = config.getString("speed-jar.consume-sound", "entity.generic.drink");
        try {
            speedJarConsumeSound = net.kyori.adventure.key.Key.key(soundKey.trim().toLowerCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid speed-jar.consume-sound '" + soundKey + "', defaulting to entity.generic.drink.");
            speedJarConsumeSound = net.kyori.adventure.key.Key.key("entity.generic.drink");
        }

        if (recipeSpeedJarInv != null) {
            recipeSpeedJarInv.setItem(15, plugin.createSpeedJar());
        }
    }

    public Material getSpeedJarMaterial() {
        return speedJarMaterial;
    }

    public Component getSpeedJarName() {
        return speedJarName;
    }

    public List<Component> getSpeedJarLore() {
        return speedJarLore;
    }

    public float getSpeedJarCustomModelData() {
        return speedJarCustomModelData;
    }

    public boolean getSpeedJarGlowing() {
        return speedJarGlowing;
    }

    public boolean getSpeedJarConsumable() {
        return speedJarConsumable;
    }

    public float getSpeedJarConsumeSeconds() {
        return speedJarConsumeSeconds;
    }

    public io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation getSpeedJarConsumeAnimation() {
        return speedJarConsumeAnimation;
    }

    public boolean getSpeedJarConsumeParticles() {
        return speedJarConsumeParticles;
    }

    public net.kyori.adventure.key.Key getSpeedJarConsumeSound() {
        return speedJarConsumeSound;
    }
}
