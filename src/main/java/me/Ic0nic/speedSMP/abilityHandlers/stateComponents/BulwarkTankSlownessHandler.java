package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;

import java.util.ArrayList;
import java.util.Comparator;

public class BulwarkTankSlownessHandler {

    public static NamespacedKey key = new NamespacedKey("speedsmp", "bulwark");

    private final PlayerAbilityState playerAbilityState;
    public BulwarkTankSlownessHandler(PlayerAbilityState playerAbilityState) {
        this.playerAbilityState = playerAbilityState;
    }

    private final ArrayList<SlownessEffect> list = new ArrayList<>();




    private record SlownessEffect(double slowness, int expiryTime) {}

    public void addSlowness(double slownessPercentage, int duration) {
        list.add(new SlownessEffect(slownessPercentage, Bukkit.getCurrentTick() + duration));
        refresh();

        Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, this::refresh, duration+1);
    }

    public void refresh() {
        AttributeInstance speedAttr = playerAbilityState.player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speedAttr == null) return;
        list.sort(Comparator.comparingDouble(SlownessEffect::slowness).reversed());

        speedAttr.removeModifier(key);

        while (!list.isEmpty() && list.getFirst().expiryTime < Bukkit.getCurrentTick()) {
            list.removeFirst();
        }

        SlownessEffect lastEffect = list.getFirst();
        if (!list.isEmpty()) {
            speedAttr.addModifier(new AttributeModifier(key, lastEffect.slowness, AttributeModifier.Operation.ADD_SCALAR));
        }
        playerAbilityState.plugin.actionBarListener.refreshActionBar(playerAbilityState);


    }

    public double getDuration() {
        if (list.isEmpty()) return 0;
        SlownessEffect lastEffect = list.getFirst();
        int longestTime = lastEffect.expiryTime;
        for (int i = 1 ; i < list.size(); i++) {
            lastEffect = list.get(i);
            if (lastEffect.expiryTime > longestTime) {
                longestTime = lastEffect.expiryTime;
            }
        }

        return (longestTime-Bukkit.getCurrentTick())/20d;
    }
}
