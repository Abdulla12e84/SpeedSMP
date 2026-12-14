package me.Ic0nic.speedSMP.managers.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.PacketEventsAPI;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTickingState;
import io.github.retrooper.packetevents.util.SpigotConversionUtil;
import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.abilityHandlers.TricksterAbilityHandler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.potion.PotionEffectType;

import java.util.List;


public class PacketHandler extends PacketListenerAbstract {

    private final PacketEventsAPI api;
    private final SpeedSMP plugin;

    public PacketHandler(SpeedSMP plugin) {
        this.plugin = plugin;
        api = PacketEvents.getAPI();


        api.getEventManager().registerListener(this);


    }

    public void unregister() {
        api.getEventManager().unregisterListener(this);
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (!plugin.isEnabled()) return;
        if (event.getPacketType() != PacketType.Play.Server.ENTITY_EQUIPMENT) return;
        WrapperPlayServerEntityEquipment wrapper = new WrapperPlayServerEntityEquipment(event);
        PlayerAbilityState playerAbilityState = ((TricksterAbilityHandler)Style.TRICKSTER.abilityHandler).hiddenArmorPAS.get(wrapper.getEntityId());
        if (playerAbilityState == null) return;
        if (playerAbilityState.player.hasPotionEffect(PotionEffectType.INVISIBILITY)) return;

        boolean changed = false;
        for (Equipment equipment : wrapper.getEquipment()) {
            EquipmentSlot slot = equipment.getSlot();
            if (slot != EquipmentSlot.HELMET && slot != EquipmentSlot.CHEST_PLATE && slot != EquipmentSlot.LEGGINGS && slot != EquipmentSlot.BOOTS) continue;
            equipment.setItem(ItemStack.EMPTY);
            changed = true;

        }

        if (changed) event.markForReEncode(true);


    }


    public void refreshArmor(PlayerAbilityState playerAbilityState) {
        EntityEquipment equipment = playerAbilityState.player.getEquipment();

        WrapperPlayServerEntityEquipment wrapper = new WrapperPlayServerEntityEquipment(playerAbilityState.player.getEntityId(),
                List.of(
                        new Equipment(EquipmentSlot.HELMET, convertItemStack(equipment.getHelmet())),
                        new Equipment(EquipmentSlot.CHEST_PLATE, convertItemStack(equipment.getChestplate())),
                        new Equipment(EquipmentSlot.LEGGINGS, convertItemStack(equipment.getLeggings())),
                        new Equipment(EquipmentSlot.BOOTS, convertItemStack(equipment.getBoots()))
                ));

        for (Player player : playerAbilityState.player.getTrackedBy())
            api.getPlayerManager().sendPacket(player, wrapper);
    }

    private ItemStack convertItemStack(org.bukkit.inventory.ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir()) return ItemStack.EMPTY;
        return SpigotConversionUtil.fromBukkitItemStack(itemStack);
    }

    /**
     * sends a tick rate change to the player
     * @param player target
     * @param ticks new tick rate
     * @param frozen if tick rate is frozen or not
     */
    public void updateTicks(Player player, double ticks , boolean frozen) {
        api.getPlayerManager().sendPacketSilently(player, new WrapperPlayServerTickingState((float)ticks, frozen));

    }

}
