package me.Ic0nic.speedSMP.managers.placeholder;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SpeedSMPExpansion extends PlaceholderExpansion {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character('§')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private final SpeedSMP plugin;

    public SpeedSMPExpansion(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "speedsmp";
    }

    @Override
    public @NotNull String getAuthor() {
        return String.join(", ", plugin.getPluginMeta().getAuthors());
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer offlinePlayer, @NotNull String params) {
        if (!(offlinePlayer instanceof Player player) || !player.isOnline()) return "";

        PlayerAbilityState state = plugin.abilityManager.getPlayerAbilityState(player);

        return switch (params.toLowerCase()) {
            case "level" -> Integer.toString(state.getSpeed());
            case "style" -> LEGACY.serialize(MiniMessage.miniMessage().deserialize(state.getStyle().getColoredName()));
            case "style_minimessage" -> state.getStyle().getColoredName();
            case "uncolored_style" -> state.getStyle().getUncoloredName();
            case "ultimate_cooldown" -> String.valueOf(state.cooldown.getUltimateCooldownRemaining());
            default -> null;
        };
    }
}
