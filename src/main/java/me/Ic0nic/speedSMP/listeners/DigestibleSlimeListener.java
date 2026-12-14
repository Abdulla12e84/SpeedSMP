package me.Ic0nic.speedSMP.listeners;

import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.FoodProperties;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.abilityHandlers.SlimeAbilityHandler;
import me.Ic0nic.speedSMP.enums.configData.SlimeConfigData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.CrafterCraftEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class DigestibleSlimeListener implements Listener {
    private final SpeedSMP plugin;

    /**
     * initiates the class and adds the digestible slime recipe
     * @param plugin
     */
    public DigestibleSlimeListener(SpeedSMP plugin) {
        this.plugin = plugin;

        plugin.getServer().getPluginManager().registerEvents(this, plugin);

        SlimeConfigData configData = (SlimeConfigData) Style.SLIME.configData;

        ShapelessRecipe recipe = new ShapelessRecipe(((SlimeAbilityHandler)Style.SLIME.abilityHandler).key, getDigestableSlimeball());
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

        ItemStack itemStack = new ItemStack(Material.SLIME_BALL);
        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.displayName(Component.text("Digestible Slimeball").decoration(TextDecoration.ITALIC, false));
        itemMeta.setCustomModelData(1);
        itemMeta.getPersistentDataContainer().set(((SlimeAbilityHandler)Style.SLIME.abilityHandler).key, PersistentDataType.BOOLEAN, true);
        itemStack.setItemMeta(itemMeta);

        itemStack.setData(DataComponentTypes.FOOD, FoodProperties.food().nutrition(3).saturation(5).canAlwaysEat(true).build());

        itemStack.setData(DataComponentTypes.CONSUMABLE, Consumable.consumable().consumeSeconds((float)configData.getConsumeSeconds()).animation(ItemUseAnimation.EAT).hasConsumeParticles(true).build());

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
            playerAbilityState.player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 1200, 1,false));
            playerAbilityState.player.addPotionEffect(new PotionEffect(PotionEffectType.HUNGER, 300, 2,false));
            playerAbilityState.player.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 300, 1,false));

            return;
        }

        if (!playerAbilityState.isPassiveUnlocked()) return;

        playerAbilityState.slimeSizeHandler.feed();
        playerAbilityState.player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 40, 0, false));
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









