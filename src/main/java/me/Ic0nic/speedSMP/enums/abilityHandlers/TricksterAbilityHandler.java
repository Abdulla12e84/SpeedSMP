package me.Ic0nic.speedSMP.enums.abilityHandlers;


import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.TricksterConfigData;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;


public class TricksterAbilityHandler extends AbstractAbilityHandler {

    public HashMap<Integer, PlayerAbilityState> hiddenArmorPAS = new HashMap<>();

    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        TricksterConfigData configData = (TricksterConfigData) Style.TRICKSTER.configData;

        Player entity = null;
        double closestAngle = 360;

        for (Entity current : playerAbilityState.player.getNearbyEntities(configData.getRange(), configData.getRange(), configData.getRange())) {
            if (!(current instanceof Player)) continue;
            Vector toTarget = current.getLocation().toVector().subtract(playerAbilityState.player.getLocation().toVector()).normalize();
            Vector lookDir = playerAbilityState.player.getLocation().getDirection();
            double angle = Math.toDegrees(Math.acos(toTarget.dot(lookDir)));
            if (angle < closestAngle) {
                closestAngle = angle;
                entity = (Player) current;
            }
        }

        if (entity == null) {
            playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.TRICKSTER_ULTIMATE_FAIL, null);
            return false;
        }


        PlayerInventory inv =  entity.getInventory();

        ArrayList<ItemStack> items = new ArrayList<>(9);
        for (int i = 0 ; i < 9 ; i++) items.add(inv.getItem(i));

        Collections.shuffle(items);


        for (int i = 0 ; i<  9; i++ ) inv.setItem(i, items.get(i));

        playerAbilityState.plugin.sendMessage(playerAbilityState.player, style.configData.getUltimateMessage(), entity);
        playerAbilityState.plugin.soundsManager.playSound(entity, Sounds.TRICKSTER_ULTIMATE);

        return true;
    }



    /**
     * refreshes armor
     *
     * @param playerAbilityState player's abilityState
     */
    public void onStyleEquip(PlayerAbilityState playerAbilityState) {
        playerAbilityState.plugin.packetManager.refreshArmor(playerAbilityState);
        hiddenArmorPAS.put(playerAbilityState.player.getEntityId(), playerAbilityState);
    }

    /**
     * refreshes armor
     * @param playerAbilityState player's abilityState
     */
    public void onStyleUnequip(PlayerAbilityState playerAbilityState) {
        playerAbilityState.plugin.packetManager.refreshArmor(playerAbilityState);
        hiddenArmorPAS.remove(playerAbilityState.player.getEntityId());
    }


    /**
     * produces the passive number that is displayed in actionbar
     * @param playerAbilityState
     * @return
     */
    @Override
    public String getPassiveDisplay(PlayerAbilityState playerAbilityState) {

        return Boolean.toString(!playerAbilityState.player.hasPotionEffect(PotionEffectType.INVISIBILITY));
    }
}
