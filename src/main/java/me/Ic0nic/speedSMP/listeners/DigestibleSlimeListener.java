package me.Ic0nic.speedSMP.listeners;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.FoodProperties;
import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.abilityHandlers.SlimeAbilityHandler;
import me.Ic0nic.speedSMP.enums.configData.SlimeConfigData;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.CrafterCraftEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;

public class DigestibleSlimeListener implements Listener {
    private final SpeedSMP plugin;

    /**
     * initiates the class and adds the digestible slime recipe
     * @param plugin
     */
    public DigestibleSlimeListener(SpeedSMP plugin) {
        this.plugin = plugin;

        plugin.getServer().getPluginManager().registerEvents(this, plugin);

        registerRecipe();
    }

    /**
     * (re)registers the digestible slime recipe from config, called on startup and on config reload
     */

    public void registerRecipe() {
        SlimeConfigData configData = (SlimeConfigData) Style.SLIME.configData;
        NamespacedKey key = ((SlimeAbilityHandler)Style.SLIME.abilityHandler).key;

        Bukkit.removeRecipe(key);

        ShapelessRecipe recipe = new ShapelessRecipe(key, getDigestableSlimeball());
        RecipeChoice choice;
        if (plugin.versionManager.is26_2()) {
            choice = RecipeChoice.exactChoice(new ItemStack(Material.SLIME_BALL));
        } else {
            choice = new RecipeChoice.ExactChoice(new ItemStack(Material.SLIME_BALL));
        }
        for (int i = 0 ; i < configData.getSlimeballCount(); i++) {
            recipe.addIngredient(choice);
        }

        Bukkit.addRecipe(recipe);
    }

    /**
     * makes the custom item
     * @return
     */
    public ItemStack getDigestableSlimeball() {
        SlimeConfigData configData = (SlimeConfigData) Style.SLIME.configData;

        ItemStack itemStack = new ItemStack(configData.getMaterial(), configData.getResultAmount());
        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.displayName(configData.getDisplayName());
        if (!configData.getLore().isEmpty()) itemMeta.lore(configData.getLore());
        if (configData.getCustomModelData() >= 0) itemMeta.setCustomModelData(configData.getCustomModelData());
        if (configData.hasGlint()) itemMeta.setEnchantmentGlintOverride(true);
        itemMeta.getPersistentDataContainer().set(((SlimeAbilityHandler)Style.SLIME.abilityHandler).key, PersistentDataType.BOOLEAN, true);
        itemStack.setItemMeta(itemMeta);

        itemStack.setData(DataComponentTypes.FOOD, FoodProperties.food()
                .nutrition(configData.getNutrition())
                .saturation((float) configData.getSaturation())
                .canAlwaysEat(configData.canAlwaysEat())
                .build());

        Consumable.Builder consumableBuilder = Consumable.consumable()
                .consumeSeconds((float) configData.getConsumeSeconds())
                .animation(configData.getAnimation())
                .hasConsumeParticles(configData.hasConsumeParticles());
        me.Ic0nic.speedSMP.SpeedSMP.getConsumeSoundAdapter().applySound(consumableBuilder, configData.getConsumeSound());
        itemStack.setData(DataComponentTypes.CONSUMABLE, consumableBuilder.build());

        return itemStack;
    }


    /**
     * stop non slime users from crafting digestible slimeballs
     * @param event
     */
    @EventHandler
    public void onCraftCustomSlimeball(CraftItemEvent event) {
        if (!event.getRecipe().getResult().getItemMeta().getPersistentDataContainer().has(((SlimeAbilityHandler)Style.SLIME.abilityHandler).key)) return;
        PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState((Player) event.getWhoClicked());
        if (!((SlimeConfigData) Style.SLIME.configData).isOnlySlimeCanCraft()) return;
        if (playerAbilityState.getStyle() == Style.SLIME && playerAbilityState.isPassiveUnlocked()) return;

        event.setCancelled(true);
    }

    /**
     * stop crafters from crafting digestible slimeballs
     * @param event
     */
    @EventHandler
    public void onCrafterCustomSlimeball(CrafterCraftEvent event) {
        if (!event.getResult().getItemMeta().getPersistentDataContainer().has(((SlimeAbilityHandler)Style.SLIME.abilityHandler).key)) return;
        event.setCancelled(true);


    }

    /**
     * handle digestible slimes when eaten
     * @param event
     */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onSlimeballEaten(PlayerItemConsumeEvent event) {
        if (!event.getItem().getItemMeta().getPersistentDataContainer().has(((SlimeAbilityHandler)Style.SLIME.abilityHandler).key)) return;
        PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(event.getPlayer());

        if (playerAbilityState.getStyle() != Style.SLIME) {
            for (PotionEffect effect : ((SlimeConfigData) Style.SLIME.configData).getNonSlimeEffects()) {
                playerAbilityState.player.addPotionEffect(effect);
            }

            return;
        }

        if (!playerAbilityState.isPassiveUnlocked()) return;

        playerAbilityState.slimeSizeHandler.feed();
        for (PotionEffect effect : ((SlimeConfigData) Style.SLIME.configData).getEatEffects()) {
            playerAbilityState.player.addPotionEffect(effect);
        }
    }


    /**
     * cancels if slime users have already hit the limit
     * @param event
     */
    @EventHandler
    public void onSlimeballAttemptsEaten(PlayerItemConsumeEvent event) {
        if (!event.getItem().getItemMeta().getPersistentDataContainer().has(((SlimeAbilityHandler)Style.SLIME.abilityHandler).key)) return;
        PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(event.getPlayer());

        if (playerAbilityState.getStyle() != Style.SLIME) return;
        if (playerAbilityState.slimeSizeHandler.canEatMore()) return;
        event.setCancelled(true);
    }
}









