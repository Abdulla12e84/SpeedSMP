package me.Ic0nic.speedSMP;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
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
    private String latestResourcePack, resourcePackLink;
    private boolean resourcePackMissing;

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
            if (isNewer(version, plugin.getPluginMeta().getVersion())) {
                latest = version;
                link = json.get("url").getAsString();
                notes = json.get("notes").getAsString();
                plugin.getLogger().info("New version " + latest + " is out: " + link);
                plugin.getLogger().info("Notes: " + notes);
            }

            if (json.has("resourcepack_version") && json.has("resourcepack_url")) {
                String packVersion = json.get("resourcepack_version").getAsString();
                if (!packVersion.isBlank()) {
                    checkResourcePack(packVersion, json.get("resourcepack_url").getAsString());
                }
            }

        } catch (Exception e) {
            plugin.getLogger().warning("Update check failed: " + e.getMessage());
        }
    }

    private void checkResourcePack(String latestPackVersion, String packUrl) {
        String serverPackUrl = Bukkit.getServer().getResourcePack();
        if (serverPackUrl == null || serverPackUrl.isBlank()) {
            resourcePackMissing = true;
            resourcePackLink = packUrl;
            plugin.getLogger().info("SpeedSMP resource pack is not installed: " + resourcePackLink);
            return;
        }

        try {
            HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
            HttpRequest request = HttpRequest.newBuilder(URI.create(serverPackUrl)).build();
            HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());

            boolean foundVersionFile = false;
            try (ZipInputStream zis = new ZipInputStream(response.body())) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    if (entry.getName().equals("speedsmp_pack_version.json") || entry.getName().equals("/speedsmp_pack_version.json")) {
                        foundVersionFile = true;
                        JsonObject packJson = JsonParser.parseReader(new InputStreamReader(zis, StandardCharsets.UTF_8)).getAsJsonObject();
                        String currentPackVersion = packJson.get("version").getAsString();
                        if (isNewer(latestPackVersion, currentPackVersion)) {
                            latestResourcePack = latestPackVersion;
                            resourcePackLink = packUrl;
                            plugin.getLogger().info("New resource pack version " + latestResourcePack + " is out: " + resourcePackLink);
                        }
                        break;
                    }
                }
            }
            if (!foundVersionFile) {
                resourcePackMissing = true;
                resourcePackLink = packUrl;
                plugin.getLogger().info("SpeedSMP resource pack is not installed: " + resourcePackLink);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Resource pack update check failed: " + e.getMessage());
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

    public void checkNow(CommandSender sender) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            latest = null;
            latestResourcePack = null;
            resourcePackMissing = false;
            fetch();
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (latest == null && latestResourcePack == null && !resourcePackMissing) {
                    plugin.executor.sendSuccessMessage(sender, "You are running the latest version of SpeedSMP and its resource pack!");
                    return;
                }
                sendUpdateMessages(sender);
            });
        });
    }

    private void sendUpdateMessages(CommandSender sender) {
        if (latest != null) {
            Component download = Component.text("[Download]", NamedTextColor.AQUA).decorate(TextDecoration.UNDERLINED);
            if (link.startsWith("https://") || link.startsWith("http://")) {
                download = download
                        .clickEvent(ClickEvent.openUrl(link))
                        .hoverEvent(HoverEvent.showText(Component.text(link, NamedTextColor.GRAY)));
            }
            plugin.executor.sendInfoMessage(sender, Component.text("Plugin Update: ", NamedTextColor.GRAY)
                    .append(Component.text("SpeedSMP " + latest, NamedTextColor.WHITE))
                    .append(Component.text(" — ", NamedTextColor.DARK_GRAY))
                    .append(download));
            if (notes != null && !notes.isBlank()) {
                plugin.executor.sendInfoMessage(sender, Component.text("Notes: ", NamedTextColor.GRAY)
                        .append(Component.text(notes, NamedTextColor.WHITE)));
            }
        }

        if (latestResourcePack != null || resourcePackMissing) {
            Component download = Component.text("[Download]", NamedTextColor.AQUA).decorate(TextDecoration.UNDERLINED);
            if (resourcePackLink.startsWith("https://") || resourcePackLink.startsWith("http://")) {
                download = download
                        .clickEvent(ClickEvent.openUrl(resourcePackLink))
                        .hoverEvent(HoverEvent.showText(Component.text(resourcePackLink, NamedTextColor.GRAY)));
            }
            Component status = resourcePackMissing
                    ? Component.text("Not installed", NamedTextColor.YELLOW)
                    : Component.text("v" + latestResourcePack + " available", NamedTextColor.WHITE);
            plugin.executor.sendInfoMessage(sender, Component.text("Resource Pack: ", NamedTextColor.GRAY)
                    .append(status)
                    .append(Component.text(" — ", NamedTextColor.DARK_GRAY))
                    .append(download));
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if ((latest == null && latestResourcePack == null && !resourcePackMissing) || !player.hasPermission("speedsmp.update")) return;

        // wait a bit so the message shows up after the join messages 
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            sendUpdateMessages(player);
        }, JOIN_MESSAGE_DELAY_TICKS);
    }
}
