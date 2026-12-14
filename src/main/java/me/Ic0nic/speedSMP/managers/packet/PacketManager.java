package me.Ic0nic.speedSMP.managers.packet;


import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class PacketManager {

    private PacketHandler packetHandler;
    private final SpeedSMP plugin;

    public PacketManager(SpeedSMP speedSMP) {
        this.plugin = speedSMP;
        Plugin pe = speedSMP.getServer().getPluginManager().getPlugin("packetevents");
        if (pe == null || !pe.isEnabled()) {
            plugin.getLogger().warning("PacketEvents was not found");
            return;
        }




        try {
            packetHandler = new PacketHandler(plugin);

            plugin.getLogger().info(" Found PacketEvents and loaded its API");
        } catch (Exception e) {
            plugin.getLogger().warning("This plugin ran into a problem loading packetevents api");
        }


    }


    public void refreshArmor(PlayerAbilityState playerAbilityState) {
        if (packetHandler == null) return;
        packetHandler.refreshArmor(playerAbilityState);
    }


    /**
     * redirects method call to the packethandler (if packetevents exist)
     * @param player target
     * @param ticks new tick rate
     * @param frozen if tick rate is frozen or not
     */
    public void updateTicks(Player player, double ticks , boolean frozen) {
        if (packetHandler == null) return;
        packetHandler.updateTicks(player, ticks, frozen);

    }

    public boolean isAvailable() {
        return packetHandler != null;
    }

    public void shutdown() {
        if (packetHandler != null) {
            packetHandler.unregister();
        }
    }

    private final Component missingMessage = MiniMessage.miniMessage().deserialize("<gradient:#12D1E2:#268CE0>SpeedSMP</gradient> <#555555>≫</#555555> This plugin requires PacketEvents plugin for some features to work");
    public void sendPacketMessage(Player player) {
        if (isAvailable()) return;
        player.sendMessage(missingMessage);


    }
}
