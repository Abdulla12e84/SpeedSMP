package me.Ic0nic.speedSMP.enums.abilityHandlers;


import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.SlimeConfigData;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;

public class SlimeAbilityHandler extends AbstractAbilityHandler {

    public final NamespacedKey key = new NamespacedKey("speedsmp","slime");

    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        SlimeConfigData configData = (SlimeConfigData) Style.SLIME.configData;
        PlayerInventory playerInventory = playerAbilityState.player.getInventory();

        for (Zombie zombie : playerAbilityState.summonedZombies) {
            zombie.remove();
        }
        playerAbilityState.summonedZombies.clear();

        Location loc = playerAbilityState.player.getLocation();

        int numberOfZombies = 1 + playerAbilityState.slimeSizeHandler.explode();
        for (int i = 0 ; i < numberOfZombies; i++) {

            playerAbilityState.summonedZombies.add(loc.getWorld().spawn(loc, Zombie.class, zombie -> {
                zombie.setCustomNameVisible(true);
                zombie.setBaby();
                zombie.customName(Component.text(playerAbilityState.player.getName()));
                zombie.setCanPickupItems(false);
                zombie.setCanBreakDoors(true);
                zombie.setShouldBurnInDay(false);
                zombie.getPersistentDataContainer().set(key, PersistentDataType.STRING, playerAbilityState.player.getUniqueId().toString());
                zombie.setRemoveWhenFarAway(false);
                zombie.stopDrowning();
                zombie.setTarget(playerAbilityState.lastAttackedPlayer);

                EntityEquipment equipment = zombie.getEquipment();
                equipment.setHelmet(playerInventory.getHelmet(), true);
                equipment.setChestplate(playerInventory.getChestplate(), true);
                equipment.setLeggings(playerInventory.getLeggings(), true);
                equipment.setBoots(playerInventory.getBoots(), true);
                equipment.setItemInMainHand(playerInventory.getItemInMainHand(), true);

                equipment.setHelmetDropChance(0);
                equipment.setChestplateDropChance(0);
                equipment.setLeggingsDropChance(0);
                equipment.setBootsDropChance(0);


            }));

        }

        Bukkit.getScheduler().runTask(playerAbilityState.plugin, () -> {
            for (Zombie zombie : playerAbilityState.summonedZombies) {
                zombie.setTarget(playerAbilityState.lastAttackedPlayer);
                zombie.setShouldBurnInDay(false);
            }
        });

        Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {
            for (Zombie zombie : playerAbilityState.summonedZombies) {
                zombie.remove();
            }

        }, configData.getDuration());

        return true;
    }

    /**
     * Adds modifiers for scale, sneak speed and bounciness
     *
     * @param playerAbilityState player's abilityState
     */
    public void onStyleEquip(PlayerAbilityState playerAbilityState) {
        onStyleUnequip(playerAbilityState);
        SlimeConfigData configData = (SlimeConfigData) Style.SLIME.configData;
        AttributeInstance attribute = playerAbilityState.player.getAttribute(Attribute.SCALE);

        if (attribute != null) {
            attribute.addModifier(new AttributeModifier(key, configData.getScaleBase(), AttributeModifier.Operation.ADD_NUMBER));
        }

        attribute = playerAbilityState.player.getAttribute(Attribute.SNEAKING_SPEED);

        if (attribute != null) {
            attribute.addModifier(new AttributeModifier(key, configData.getSneakingSpeed(), AttributeModifier.Operation.ADD_NUMBER));
        }

        if (playerAbilityState.plugin.versionManager.is26_2()) {
            attribute = playerAbilityState.player.getAttribute(Attribute.BOUNCINESS);

            if (attribute != null) {
                attribute.addModifier(new AttributeModifier(key, configData.getBouncinessBase(), AttributeModifier.Operation.ADD_NUMBER));
            }

        }
    }

    /**
     * removes modifiers for scale, sneak speed and bounciness
     * @param playerAbilityState player's abilityState
     */
    public void onStyleUnequip(PlayerAbilityState playerAbilityState) {
        AttributeInstance attribute = playerAbilityState.player.getAttribute(Attribute.SCALE);

        if (attribute != null) {
            attribute.removeModifier(key);
        }

        attribute = playerAbilityState.player.getAttribute(Attribute.SNEAKING_SPEED);

        if (attribute != null) {
            attribute.removeModifier(key);
        }

        if (playerAbilityState.plugin.versionManager.is26_2()) {
            attribute = playerAbilityState.player.getAttribute(Attribute.BOUNCINESS);

            if (attribute != null) {
                attribute.removeModifier(key);
            }

        }

        playerAbilityState.slimeSizeHandler.clean();
    }


    /**
     * refocuses summoned zombies to last attacked player
     *
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    @Override
    public void onAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        if (playerAbilityState.summonedZombies.isEmpty()) return;
        if (!(event.getEntity() instanceof LivingEntity)) return;

        for (Zombie zombie : playerAbilityState.summonedZombies) {
            if (event.getEntity().getEntityId() == zombie.getEntityId())
                return;
        }

        for (Zombie zombie : playerAbilityState.summonedZombies) {
            zombie.setTarget((LivingEntity) event.getEntity());
            zombie.setShouldBurnInDay(false);
        }

    }

    /**
     * reduces damage based on eaten slimeballs
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    public void onAttemptsAttacked(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        SlimeConfigData configData = (SlimeConfigData) Style.SLIME.configData;

        event.setDamage(event.getDamage() * (1 - configData.getResistancePerSlimeball() * playerAbilityState.slimeSizeHandler.getEatenSlimeballs()));
    }

    /**
     * produces the passive number that is displayed in actionbar
     * @param playerAbilityState
     * @return
     */
    @Override
    public String getPassiveDisplay(PlayerAbilityState playerAbilityState) {

        return Integer.toString(playerAbilityState.slimeSizeHandler.getEatenSlimeballs());
    }
}
