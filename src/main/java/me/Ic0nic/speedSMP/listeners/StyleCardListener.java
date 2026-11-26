package me.Ic0nic.speedSMP.listeners;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Handles the "pick a card" menu that opens when a player uses a Style Reroll.
 * The menu shows 9 face down cards, every card hides a random style and the player picks one of them.
 */
public class StyleCardListener implements Listener {
    private final SpeedSMP plugin;

    /** last resort icons, for styles that are in neither cards_menu.items nor info_menu.items of the config */
    private static final Map<Style, Material> STYLE_ICONS = new EnumMap<>(Style.class);

    static {
        STYLE_ICONS.put(Style.CHRONO, Material.CLOCK);
        STYLE_ICONS.put(Style.BULWARK, Material.SHIELD);
        STYLE_ICONS.put(Style.CONFUSER, Material.ENDER_EYE);
        STYLE_ICONS.put(Style.SLIME, Material.SLIME_BALL);
        STYLE_ICONS.put(Style.TRICKSTER, Material.ARROW);
        STYLE_ICONS.put(Style.LEAPER, Material.BREEZE_ROD);
    }

    /**
     * initiates the class and registers the listener
     * @param plugin
     */
    public StyleCardListener(SpeedSMP plugin) {
        this.plugin = plugin;

        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Opens the pick a card menu for a player, a random style is hidden behind each card.
     * The Style Reroll is only consumed once a card has been picked.
     *
     * @param player the player using the reroll
     * @param hand the hand holding the Style Reroll
     */
    public void open(Player player, EquipmentSlot hand) {
        int[] cardSlots = plugin.configManager.getCardsMenuSlots();
        Style[] cards = pickStyles(cardSlots.length);

        StyleCardHolder holder = new StyleCardHolder(hand, cards);
        Inventory inventory = Bukkit.createInventory(holder, plugin.configManager.getCardsMenuSize(), plugin.configManager.getCardsMenuTitle());
        holder.inventory = inventory;

        if (plugin.configManager.cardsMenuFillEmpty()) {
            ItemStack filler = plugin.configManager.getCardsMenuFiller();
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                inventory.setItem(slot, filler);
            }
        }
        plugin.configManager.getCardsMenuDecorations().forEach(inventory::setItem);
        for (int slot : cardSlots) {
            inventory.setItem(slot, plugin.configManager.getCardsMenuHiddenCard());
        }

        player.openInventory(inventory);
        if (plugin.configManager.cardsMenuOpenSound()) plugin.playSound(player, Sounds.OPEN);
    }

    /**
     * picks the styles hidden behind the cards, only from the enabled styles of the config
     */
    private Style[] pickStyles(int count) {
        List<Style> enabled = plugin.configManager.getCardsMenuStyles();
        Style[] cards = new Style[count];
        List<Style> pool = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (plugin.configManager.cardsMenuAllowDuplicates()) {
                cards[i] = enabled.get(ThreadLocalRandom.current().nextInt(enabled.size()));
            } else {
                if (pool.isEmpty()) {
                    pool.addAll(enabled);
                    java.util.Collections.shuffle(pool);
                }
                cards[i] = pool.removeFirst();
            }
        }
        return cards;
    }

    /**
     * makes the revealed card of a style, taken from cards_menu.items, then info_menu.items, then a built-in icon
     * @param style the style behind the card
     * @param chosen if this is the card the player picked
     * @return
     */
    private ItemStack createRevealedCard(Style style, boolean chosen) {
        ItemStack item = plugin.configManager.getCardsMenuItem(style.name());
        if (item == null) {
            item = plugin.configManager.getInfoMenuItem(style.name());
        }

        if (item == null) {
            item = new ItemStack(STYLE_ICONS.getOrDefault(style, Material.NETHER_STAR));
            ItemMeta meta = item.getItemMeta();
            meta.displayName(Component.text(formatName(style), NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
            item.setItemMeta(meta);
        }

        ItemMeta meta = item.getItemMeta();
        List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
        lore.add(chosen ? plugin.configManager.getCardsMenuChosenLore() : plugin.configManager.getCardsMenuNotPickedLore());
        meta.lore(lore);
        meta.setEnchantmentGlintOverride(chosen ? plugin.configManager.cardsMenuChosenGlowing() : plugin.configManager.cardsMenuNotPickedGlowing());
        item.setItemMeta(meta);
        return item;
    }

    private String formatName(Style style) {
        return style.name().charAt(0) + style.name().substring(1).toLowerCase();
    }

    /**
     * checks if an item is a Style Reroll
     */
    private boolean isStyleReroll(ItemStack item) {
        return item != null && item.hasItemMeta() && item.getItemMeta().getPersistentDataContainer().has(plugin.styleRerollKey);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof StyleCardHolder holder)) return;

        event.setCancelled(true);

        if (event.getClickedInventory() != event.getView().getTopInventory()) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (holder.picked) return;

        int cardIndex = -1;
        int[] cardSlots = plugin.configManager.getCardsMenuSlots();
        for (int i = 0; i < cardSlots.length; i++) {
            if (cardSlots[i] == event.getSlot()) {
                cardIndex = i;
                break;
            }
        }
        if (cardIndex == -1 || cardIndex >= holder.cards.length) return;

        ItemStack held = player.getInventory().getItem(holder.hand);
        if (!isStyleReroll(held)) {
            plugin.playSound(player, Sounds.ERROR);
            player.closeInventory();
            return;
        }

        holder.picked = true;

        if (held.getAmount() > 1) {
            held.setAmount(held.getAmount() - 1);
            player.getInventory().setItem(holder.hand, held);
        } else {
            player.getInventory().setItem(holder.hand, null);
        }

        PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);
        playerAbilityState.setStyle(holder.cards[cardIndex]);

        for (int i = 0; i < cardSlots.length && i < holder.cards.length; i++) {
            holder.inventory.setItem(cardSlots[i], createRevealedCard(holder.cards[i], i == cardIndex));
        }

        if (plugin.configManager.cardsMenuPickSound()) plugin.playSound(player, Sounds.JAR_USE);
        plugin.sendMessage(player, Messages.USE_STYLE_REROLL, null);

        if (!plugin.configManager.cardsMenuCloseAfterReveal()) return;

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline() && player.getOpenInventory().getTopInventory().getHolder() == holder) {
                player.closeInventory();
            }
        }, plugin.configManager.getCardsMenuRevealTicks());
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof StyleCardHolder) {
            event.setCancelled(true);
        }
    }

    /**
     * Holds the state of one open pick a card menu
     */
    private static class StyleCardHolder implements InventoryHolder {
        private final EquipmentSlot hand;
        private final Style[] cards;
        private Inventory inventory;
        private boolean picked = false;

        private StyleCardHolder(EquipmentSlot hand, Style[] cards) {
            this.hand = hand;
            this.cards = cards;
        }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }
    }
}
