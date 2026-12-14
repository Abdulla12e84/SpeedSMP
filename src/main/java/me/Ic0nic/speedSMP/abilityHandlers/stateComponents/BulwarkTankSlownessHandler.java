package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Comparator;

public class BulwarkTankSlownessHandler {

    public static NamespacedKey key = new NamespacedKey("speedsmp", "bulwark");

    private final PlayerAbilityState playerAbilityState;
    public BulwarkTankSlownessHandler(PlayerAbilityState playerAbilityState) {
        this.playerAbilityState = playerAbilityState;
    }

    private final ArrayList<SlownessEffect> list = new ArrayList<>();
    public BukkitTask actionBarRefresher;




    private record SlownessEffect(double slowness, int expiryTime) {}

    public void addSlowness(double slownessPercentage, int duration) {
        list.add(new SlownessEffect(slownessPercentage, Bukkit.getCurrentTick() + duration));
        refresh();

        Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, this::refresh, duration+1);
    }

    public void refresh() {
        AttributeInstance speedAttr = playerAbilityState.player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speedAttr == null) return;
        speedAttr.removeModifier(key);
        list.sort(Comparator.comparingDouble(SlownessEffect::slowness).reversed());

        while (!list.isEmpty() && list.getFirst().expiryTime < Bukkit.getCurrentTick()) {
            list.removeFirst();
        }

        if (!list.isEmpty()) {
            SlownessEffect lastEffect = list.getFirst();
            speedAttr.addModifier(new AttributeModifier(key, lastEffect.slowness, AttributeModifier.Operation.ADD_SCALAR));

            if (actionBarRefresher == null) {
                actionBarRefresher = Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, () -> {
                    playerAbilityState.plugin.actionBarListener.refreshActionBar(playerAbilityState);
                }, 0L, 1L);
            }

        } else {
            if (actionBarRefresher != null) {
                actionBarRefresher.cancel();
                actionBarRefresher= null;
            }
        }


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
