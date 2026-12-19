package me.Ic0nic.speedSMP.enums.configData;

import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SlimeConfigData extends AbstractConfigData {

    public SlimeConfigData(int cooldown) {
        super(cooldown);
    }

    private double scaleBase = 0.111, sneakingSpeed = 0.1, bouncinessBase = 0.5;
    private int duration = 400;

    // item
    private Material material = Material.SLIME_BALL;
    private Component displayName = Component.text("Digestible Slimeball").decoration(TextDecoration.ITALIC, false);
    private List<Component> lore = new ArrayList<>();
    private int customModelData = 1;
    private boolean glint = false;
    // food
    private int nutrition = 3;
    private double saturation = 5;
    private boolean canAlwaysEat = true;
    private double consumeSeconds = 1;
    private ItemUseAnimation animation = ItemUseAnimation.EAT;
    private boolean consumeParticles = true;
    private net.kyori.adventure.key.Key consumeSound = net.kyori.adventure.key.Key.key("entity.slime.squish");
    // recipe
    private int slimeballCount = 3, resultAmount = 1;
    private boolean onlySlimeCanCraft = true;
    // slime user effects
    private int slimeballDuration = 900, slimeballLimit = 4;
    private double scaleIncrease = 0.15, reachPerSlimeball = 0.1, resistancePerSlimeball = 0.05;
    private List<PotionEffect> eatEffects = new ArrayList<>();
    // non slime user effects
    private List<PotionEffect> nonSlimeEffects = new ArrayList<>();

    @Override
    public Sounds getUltimateSound() { return Sounds.SLIME_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.SLIME_ULTIMATE; }

    private void applyDefaultEffects() {
        eatEffects = new ArrayList<>(List.of(new PotionEffect(PotionEffectType.REGENERATION, 40, 0, false)));
        nonSlimeEffects = new ArrayList<>(List.of(
                new PotionEffect(PotionEffectType.POISON, 1200, 1, false),
                new PotionEffect(PotionEffectType.HUNGER, 300, 2, false),
                new PotionEffect(PotionEffectType.NAUSEA, 300, 1, false)));
    }

    private static Object raw(ConfigurationSection root, ConfigurationSection d, String key, String legacyKey) {
        if (d != null && d.contains(key)) return d.get(key);
        if (legacyKey != null && root.contains(legacyKey)) return root.get(legacyKey);
        return null;
    }

    private static double num(ConfigurationSection root, ConfigurationSection d, String key, String legacy, double def) {
        Object o = raw(root, d, key, legacy);
        return o instanceof Number n ? n.doubleValue() : def;
    }

    private static int integer(ConfigurationSection root, ConfigurationSection d, String key, String legacy, int def) {
        Object o = raw(root, d, key, legacy);
        return o instanceof Number n ? n.intValue() : def;
    }

    private static boolean bool(ConfigurationSection d, String key, boolean def) {
        return d != null && d.contains(key) ? d.getBoolean(key, def) : def;
    }

    private static Component parse(String text) {
        return Component.empty().decoration(TextDecoration.ITALIC, false)
                .append(MiniMessage.miniMessage().deserialize(text));
    }

    private List<PotionEffect> loadEffects(ConfigurationSection d, String key, List<PotionEffect> def) {
        if (d == null || !d.contains(key)) return def;
        List<PotionEffect> result = new ArrayList<>();
        for (Map<?, ?> map : d.getMapList(key)) {
            Object t = map.get("type");
            if (t == null) continue;
            PotionEffectType type = PotionEffectType.getByKey(NamespacedKey.minecraft(t.toString().trim().toLowerCase()));
            if (type == null) {
                SpeedSMP.getInstance().getLogger().warning("digestible_slime." + key + ": unknown effect type '" + t + "'");
                continue;
            }
            int dur = map.get("duration") instanceof Number n ? Math.clamp(n.intValue(), 1, 72000) : 200;
            int amp = map.get("amplifier") instanceof Number n ? Math.clamp(n.intValue(), 0, 10) : 0;
            boolean particles = !(map.get("particles") instanceof Boolean b) || b;
            result.add(new PotionEffect(type, dur, amp, false, particles));
        }
        return result; // an empty list means "no effects"
    }

    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config) {
        super.load(config);
        applyDefaultEffects();

        scaleBase = Math.clamp(config.getDouble("scale-base", scaleBase), 0.001, 1);
        sneakingSpeed = Math.clamp(config.getDouble("sneaking-speed", sneakingSpeed), 0.1, 1);
        bouncinessBase = Math.clamp(config.getDouble("bounciness-base", bouncinessBase), 0, 1);
        duration = Math.clamp(config.getInt("duration", duration), 100, 1200);

        ConfigurationSection d = config.getConfigurationSection("digestible_slime");

        // item
        Material m = d == null ? null : Material.matchMaterial(d.getString("material", "SLIME_BALL"));
        material = (m != null && m.isItem()) ? m : Material.SLIME_BALL;
        displayName = parse(d == null ? "Digestible Slimeball" : d.getString("display-name", "Digestible Slimeball"));
        lore = new ArrayList<>();
        if (d != null) for (String line : d.getStringList("lore")) lore.add(parse(line));
        customModelData = d == null ? 1 : d.getInt("custom-model-data", 1);
        glint = bool(d, "glint", false);

        // food
        nutrition = Math.clamp(integer(config, d, "nutrition", null, 3), 0, 20);
        saturation = Math.clamp(num(config, d, "saturation", null, 5), 0, 20);
        canAlwaysEat = bool(d, "can-always-eat", true);
        consumeSeconds = Math.clamp(num(config, d, "consume-seconds", "consume-seconds", 1), 0.1, 5);
        try {
            animation = ItemUseAnimation.valueOf((d == null ? "EAT" : d.getString("animation", "EAT")).trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            animation = ItemUseAnimation.EAT;
        }
        consumeParticles = bool(d, "consume-particles", true);
        String soundKey = d == null ? "entity.slime.squish" : d.getString("consume-sound", "entity.slime.squish");
        try {
            consumeSound = net.kyori.adventure.key.Key.key(soundKey.trim().toLowerCase());
        } catch (IllegalArgumentException e) {
            consumeSound = net.kyori.adventure.key.Key.key("entity.slime.squish");
        }

        // recipe
        slimeballCount = Math.clamp(integer(config, d, "slimeball-count", "slimeball-count", 3), 1, 8);
        resultAmount = Math.clamp(integer(config, d, "result-amount", null, 1), 1, 64);
        onlySlimeCanCraft = bool(d, "only-slime-can-craft", true);

        // slime user effects
        slimeballDuration = Math.clamp(integer(config, d, "slimeball-duration", "slimeball-duration", 900), 20, 72000);
        scaleIncrease = Math.clamp(num(config, d, "scale-increase", "scale-increase", 0.15), 0.01, 1);
        slimeballLimit = Math.clamp(integer(config, d, "slimeball-limit", "slimeball-limit", 4), 1, 20);
        reachPerSlimeball = Math.clamp(num(config, d, "reach-per-slimeball", "reach-per-slimeball", 0.1), 0, 0.5);
        resistancePerSlimeball = Math.clamp(num(config, d, "resistance-per-slimeball", "resistance-per-slimeball", 0.05), 0, 0.1);
        eatEffects = loadEffects(d, "eat-effects", eatEffects);

        // non slime user effects
        nonSlimeEffects = bool(d, "non-slime-penalty", true) ? loadEffects(d, "non-slime-effects", nonSlimeEffects) : new ArrayList<>();
    }

    public double getBouncinessBase() { return bouncinessBase; }
    public double getScaleBase() { return scaleBase; }
    public double getSneakingSpeed() { return sneakingSpeed; }
    public int getDuration() { return duration; }

    public Material getMaterial() { return material; }
    public Component getDisplayName() { return displayName; }
    public List<Component> getLore() { return lore; }
    public int getCustomModelData() { return customModelData; }
    public boolean hasGlint() { return glint; }

    public int getNutrition() { return nutrition; }
    public double getSaturation() { return saturation; }
    public boolean canAlwaysEat() { return canAlwaysEat; }
    public double getConsumeSeconds() { return consumeSeconds; }
    public ItemUseAnimation getAnimation() { return animation; }
    public boolean hasConsumeParticles() { return consumeParticles; }
    public net.kyori.adventure.key.Key getConsumeSound() { return consumeSound; }

    public int getSlimeballCount() { return slimeballCount; }
    public int getResultAmount() { return resultAmount; }
    public boolean isOnlySlimeCanCraft() { return onlySlimeCanCraft; }

    public int getSlimeballDuration() { return slimeballDuration; }
    public double getScaleIncrease() { return scaleIncrease; }
    public double getSlimeballLimit() { return slimeballLimit; }
    public double getReachPerSlimeball() { return reachPerSlimeball; }
    public double getResistancePerSlimeball() { return resistancePerSlimeball; }
    public List<PotionEffect> getEatEffects() { return eatEffects; }
    public List<PotionEffect> getNonSlimeEffects() { return nonSlimeEffects; }

    /**
     * determines if certain dependencies are met for a style to function properly such as depended plugins and correct versions
     * @return availability of the style
     */
    @Override
    protected boolean isAvailable(SpeedSMP plugin) {
        boolean avail = plugin.versionManager.is26_2();
        if (!avail) {
            plugin.getLogger().warning("Slime Style is unavailable because version is below 26.2");
        }
        return avail;
    }
}
