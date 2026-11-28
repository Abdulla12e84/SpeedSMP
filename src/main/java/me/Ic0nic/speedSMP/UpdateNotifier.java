package me.Ic0nic.speedSMP;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class UpdateNotifier implements Listener {
    private static final String URL = "https://raw.githubusercontent.com/MC7DZ/ZeroLauncher-Updates/refs/heads/main/update.json";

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
        if (latest == null || !event.getPlayer().hasPermission("speedsmp.update")) return;
        plugin.executor.sendInfoMessage(event.getPlayer(), "SpeedSMP " + latest + " is available: " + link);
        plugin.executor.sendInfoMessage(event.getPlayer(), notes);
    }
}
