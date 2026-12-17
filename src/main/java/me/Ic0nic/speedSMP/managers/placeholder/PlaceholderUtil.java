package me.Ic0nic.speedSMP.managers.placeholder;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class PlaceholderUtil {

    private static volatile boolean available = false;

    private PlaceholderUtil() {
    }

    static void setAvailable(boolean value) {
        available = value;
    }

    public static boolean isAvailable() {
        return available;
    }

    /**
     * Replaces the PlaceholderAPI placeholders of a text, legacy color codes (§) that a placeholder
     * returns are converted to MiniMessage tags so the text can still be parsed by MiniMessage
     *
     * @param player The player the placeholders are parsed for, can be null (server placeholders only)
     * @param text The text, can be null
     * @return The parsed text
     */
    public static String apply(@Nullable Player player, @Nullable String text) {
        if (text == null || !available || text.indexOf('%') == -1) return text;

        try {
            String parsed = Papi.parse(player, text);
            return parsed.indexOf('§') == -1 ? parsed : legacyToMiniMessage(parsed);
        } catch (Throwable t) {
            return text;
        }
    }


    public static Component apply(@Nullable Player player, @Nullable Component component) {
        if (component == null || !available) return component;

        MiniMessage mm = MiniMessage.miniMessage();
        String serialized = mm.serialize(component);
        if (serialized.indexOf('%') == -1) return component;

        String parsed = apply(player, serialized);
        return parsed.equals(serialized) ? component : mm.deserialize(parsed);
    }


    public static ItemStack apply(@Nullable Player player, @Nullable ItemStack item) {
        if (item == null || !available || !item.hasItemMeta()) return item;

        ItemStack copy = item.clone();
        ItemMeta meta = copy.getItemMeta();

        if (meta.hasDisplayName()) {
            meta.displayName(apply(player, meta.displayName()));
        }

        List<Component> lore = meta.lore();
        if (lore != null) {
            List<Component> parsedLore = new ArrayList<>(lore.size());
            for (Component line : lore) parsedLore.add(apply(player, line));
            meta.lore(parsedLore);
        }

        copy.setItemMeta(meta);
        return copy;
    }

    private static String legacyToMiniMessage(String text) {
        StringBuilder sb = new StringBuilder(text.length() + 16);

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != '§' || i + 1 >= text.length()) {
                sb.append(c);
                continue;
            }

            char code = Character.toLowerCase(text.charAt(i + 1));

            // hex colors : §x§r§r§g§g§b§b
            if (code == 'x' && i + 13 < text.length() && isHexSequence(text, i + 2)) {
                sb.append("<#");
                for (int k = 0; k < 6; k++) sb.append(text.charAt(i + 3 + k * 2));
                sb.append('>');
                i += 13;
                continue;
            }

            String tag = switch (code) {
                case '0' -> "<black>";
                case '1' -> "<dark_blue>";
                case '2' -> "<dark_green>";
                case '3' -> "<dark_aqua>";
                case '4' -> "<dark_red>";
                case '5' -> "<dark_purple>";
                case '6' -> "<gold>";
                case '7' -> "<gray>";
                case '8' -> "<dark_gray>";
                case '9' -> "<blue>";
                case 'a' -> "<green>";
                case 'b' -> "<aqua>";
                case 'c' -> "<red>";
                case 'd' -> "<light_purple>";
                case 'e' -> "<yellow>";
                case 'f' -> "<white>";
                case 'k' -> "<obfuscated>";
                case 'l' -> "<bold>";
                case 'm' -> "<strikethrough>";
                case 'n' -> "<underlined>";
                case 'o' -> "<italic>";
                case 'r' -> "<reset>";
                default -> null;
            };

            if (tag == null) {
                sb.append(c);
                continue;
            }
            sb.append(tag);
            i++;
        }

        return sb.toString();
    }

    private static boolean isHexSequence(String text, int start) {
        // start points right after "§x", expecting 6 times "§<hex digit>"
        if (start + 12 > text.length()) return false;
        for (int k = 0; k < 6; k++) {
            if (text.charAt(start + k * 2) != '§') return false;
            if (Character.digit(text.charAt(start + k * 2 + 1), 16) == -1) return false;
        }
        return true;
    }

    /**
     * Kept in its own class so PlaceholderAPI is only loaded when it is installed
     */
    private static final class Papi {
        static String parse(@Nullable Player player, String text) {
            return me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, text);
        }
    }
}
