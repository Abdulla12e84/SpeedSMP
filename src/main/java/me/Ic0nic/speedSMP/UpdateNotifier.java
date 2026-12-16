package me.Ic0nic.speedSMP;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

public class UpdateNotifier implements Listener {
    private static final String URL = "https://raw.githubusercontent.com/Abdulla12e84/SpeedSMP/refs/heads/master/update.json";

    // 20 ticks = 1 second
    private static final long JOIN_MESSAGE_DELAY_TICKS = 40L;

    private final SpeedSMP plugin;
    private String latest, link, notes;

    public UpdateNotifier(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    public void start() {
        Bukkit.getPluginManager().registerEvents(this, plugin);
        Bukkit.getScheduler().runTaskAsynchronously(plugin, this::fetch);
    }

    private void fetch() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(URL)).build();
            String body = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()).body();
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            String version = json.get("version").getAsString();
            if (!isNewer(version, plugin.getPluginMeta().getVersion())) return;
            latest = version;
            link = json.get("url").getAsString();
            notes = json.get("notes").getAsString();
            plugin.getLogger().info("New version " + latest + " is out: " + link);
            plugin.getLogger().info("Notes: " + notes);


        } catch (Exception e) {
            plugin.getLogger().warning("Update check failed: " + e.getMessage());
        }
    }

    private boolean isNewer(String a, String b) {
        String[] x = a.split("\\.");
        String[] y = b.split("-")[0].split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? Integer.parseInt(x[i].trim()) : 0;
            int q = i < y.length ? Integer.parseInt(y[i].trim()) : 0;
            if (p != q) return p > q;
        }
        return false;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (latest == null || !player.hasPermission("speedsmp.update")) return;

        // wait a bit so the message shows up after the join messages 
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;

            Component linkComponent = Component.text(link, NamedTextColor.AQUA).decorate(TextDecoration.UNDERLINED);
            if (link.startsWith("https://") || link.startsWith("http://")) {
                linkComponent = linkComponent
                        .clickEvent(ClickEvent.openUrl(link))
                        .hoverEvent(HoverEvent.showText(Component.text("Click to open the download page", NamedTextColor.GRAY)));
            }
            plugin.executor.sendInfoMessage(player, Component.text("SpeedSMP " + latest + " is available: ").append(linkComponent));
            plugin.executor.sendInfoMessage(player, notes);
        }, JOIN_MESSAGE_DELAY_TICKS);
    }
}
