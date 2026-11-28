package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.SlimeConfigData;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;

import java.util.LinkedList;
import java.util.Queue;

public class SlimeSizeHandler {
    private final PlayerAbilityState playerAbilityState;
    private final NamespacedKey key;
    private final Queue<Integer> eatenSlimeballs = new LinkedList<>();

    public SlimeSizeHandler(PlayerAbilityState playerAbilityState) {
        this.playerAbilityState = playerAbilityState;
        key = new NamespacedKey(playerAbilityState.plugin, "slimesizehandler");

    }


    public void feed() {
        SlimeConfigData configData = (SlimeConfigData) Style.SLIME.configData;
        eatenSlimeballs.offer(Bukkit.getCurrentTick() + configData.getSlimeballDuration());
        refresh();

        Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, this::refresh, configData.getSlimeballDuration());

    }

    public void refresh() {
        SlimeConfigData configData = (SlimeConfigData) Style.SLIME.configData;
        while (!eatenSlimeballs.isEmpty() && Bukkit.getCurrentTick() >= eatenSlimeballs.peek()) {
            eatenSlimeballs.poll();
        }

        clean();


        AttributeInstance attribute = playerAbilityState.player.getAttribute(Attribute.SCALE);

        if (attribute != null) {
            attribute.addModifier(new AttributeModifier(key, configData.getScaleIncrease() * eatenSlimeballs.size(), AttributeModifier.Operation.ADD_NUMBER));
        }

        attribute  = playerAbilityState.player.getAttribute(Attribute.ENTITY_INTERACTION_RANGE);

        if (attribute != null) {
            attribute.addModifier(new AttributeModifier(key, getEatenSlimeballs() * configData.getReachPerSlimeball(), AttributeModifier.Operation.ADD_NUMBER));
        }


        attribute = playerAbilityState.player.getAttribute(Attribute.BLOCK_INTERACTION_RANGE);

        if (attribute != null) {
            attribute.addModifier(new AttributeModifier(key, getEatenSlimeballs() * configData.getReachPerSlimeball(), AttributeModifier.Operation.ADD_NUMBER));
        }

        if (playerAbilityState.plugin.versionManager.is26_2()) {
            attribute = playerAbilityState.player.getAttribute(Attribute.BOUNCINESS);
            if (attribute != null) {
                attribute.addModifier(new AttributeModifier(key, (1-configData.getBouncinessBase())/configData.getSlimeballLimit() * eatenSlimeballs.size(), AttributeModifier.Operation.ADD_NUMBER));
            }
        }

        playerAbilityState.plugin.actionBarListener.refreshActionBar(playerAbilityState);

    }

    public int explode() {
        int result = eatenSlimeballs.size();
        eatenSlimeballs.clear();
        refresh();
        return result;
    }


    public void clean() {
        AttributeInstance attribute = playerAbilityState.player.getAttribute(Attribute.SCALE);

        if (attribute != null) {
            attribute.removeModifier(key);
        }

        attribute  = playerAbilityState.player.getAttribute(Attribute.ENTITY_INTERACTION_RANGE);

        if (attribute != null) {
            attribute.removeModifier(key);
        }


        attribute = playerAbilityState.player.getAttribute(Attribute.BLOCK_INTERACTION_RANGE);

        if (attribute != null) {
            attribute.removeModifier(key);
        }

        if (playerAbilityState.plugin.versionManager.is26_2()) {
            attribute = playerAbilityState.player.getAttribute(Attribute.BOUNCINESS);
            if (attribute != null) {
                attribute.removeModifier(key);
            }
        }

    }

    public boolean canEatMore() {
        return  eatenSlimeballs.size() < ((SlimeConfigData) Style.SLIME.configData).getSlimeballLimit();
    }

    public int getEatenSlimeballs() {
        return eatenSlimeballs.size();
    }

}
