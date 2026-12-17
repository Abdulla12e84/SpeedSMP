package me.Ic0nic.speedSMP.listeners;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.managers.placeholder.PlaceholderUtil;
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

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class StyleCardListener implements Listener {
    private final SpeedSMP plugin;

    // last resort icons, for styles that are in neither cards_menu.items nor info_menu.items of the config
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
     * Initiates the class and registers the listener
     * @param plugin The main plugin instance
     */
    public StyleCardListener(SpeedSMP plugin) {
        this.plugin = plugin;

        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    /**
     * Opens the Pick a Card menu for a player, a random style is hidden behind each card.
     * The Style Reroll is only consumed once a card has been picked.
     *
     * @param player the player using the reroll
     * @param hand the hand holding the Style Reroll
     */
    public void open(Player player, EquipmentSlot hand) {
        int[] cardSlots = plugin.configManager.getCardsMenuSlots();

        StyleCardHolder holder = new StyleCardHolder(hand);
        Inventory inventory = Bukkit.createInventory(holder, plugin.configManager.getCardsMenuSize(), plugin.configManager.getCardsMenuTitle());
        holder.inventory = inventory;

        if (plugin.configManager.cardsMenuFillEmpty()) {
            ItemStack filler = PlaceholderUtil.apply(player, plugin.configManager.getCardsMenuFiller());
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                inventory.setItem(slot, filler);
            }
        }
        plugin.configManager.getCardsMenuDecorations().forEach((slot, decoration) -> inventory.setItem(slot, PlaceholderUtil.apply(player, decoration)));
        for (int slot : cardSlots) {
            inventory.setItem(slot, PlaceholderUtil.apply(player, plugin.configManager.getCardsMenuHiddenCard()));
        }

        player.openInventory(inventory);
        if (plugin.configManager.cardsMenuOpenSound()) plugin.playSound(player, Sounds.CARD_OPEN);
    }

    /**
     * Picks the styles hidden behind the cards, only from the enabled styles of the config
     *
     * @param count How many cards the menu has
     * @return One style per card
     */
    private Style[] pickStyles(int count, int chosenIndex, Style currentStyle) {
        ArrayList<Style> allStyles = new ArrayList<>(Arrays.asList(Style.values()));
        Style[] cards = new Style[count];

        ArrayList<Style> poolStyles = new ArrayList<>(Arrays.asList(Style.values()));
        poolStyles.removeIf(s -> !s.isEnabled());
        if (!plugin.configManager.cardsMenuAllowCurrentStyle() && currentStyle != null && poolStyles.size() > 1) {
            poolStyles.remove(currentStyle);
        }
        cards[chosenIndex] = poolStyles.get(ThreadLocalRandom.current().nextInt(poolStyles.size()));

        if (plugin.configManager.cardsMenuAllowDuplicates()) {
            for (int i = 0; i < count; i++) {
                if (i == chosenIndex) continue;
                cards[i] = allStyles.get(ThreadLocalRandom.current().nextInt(allStyles.size()));
            }
        } else {
            allStyles.remove(cards[chosenIndex]);
            Collections.shuffle(allStyles);
            for (int i = 0; i < count; i++) {
                if (i == chosenIndex) continue;
                cards[i] = allStyles.removeFirst();
            }
        }

        return cards;
    }

    /**
     * Makes the revealed card of a style, taken from cards_menu.items, then info_menu.items, then a built-in icon
     * @param player The player who picked a card, the PlaceholderAPI placeholders are parsed for them
     * @param style The style behind the card
     * @param chosen If this is the card the player picked
     * @return The revealed card
     */
    private ItemStack createRevealedCard(Player player, Style style, boolean chosen) {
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
        return PlaceholderUtil.apply(player, item);
    }

    private String formatName(Style style) {
        return style.name().charAt(0) + style.name().substring(1).toLowerCase();
    }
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
        if (cardIndex == -1 ) return;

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
        Style[] cards = pickStyles(cardSlots.length, cardIndex, playerAbilityState.getStyle());
        playerAbilityState.setStyle(cards[cardIndex]);

        for (int i = 0; i < cardSlots.length && i < cards.length; i++) {
            holder.inventory.setItem(cardSlots[i], createRevealedCard(player, cards[i], i == cardIndex));
        }

        if (plugin.configManager.cardsMenuPickSound()) plugin.playSound(player, Sounds.CARD_PICK);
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
    private static class StyleCardHolder implements InventoryHolder {
        private final EquipmentSlot hand;
        private Inventory inventory;
        private boolean picked = false;

        private StyleCardHolder(EquipmentSlot hand) {
            this.hand = hand;
        }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }
    }
}
