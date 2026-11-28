package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.abilityHandlers.EmberAbilityHandler;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;


/**
 * handles the double speed used by Ember's Ultimate
 */
public class EmberDataHandler {
    public static NamespacedKey key = new NamespacedKey("speedsmp", "key");
    private final PlayerAbilityState playerAbilityState;

    public EmberDataHandler(PlayerAbilityState playerAbilityState) {
        this.playerAbilityState = playerAbilityState;
        speedBuff = false;
    }

    private boolean speedBuff;
    public BukkitTask endTask;
    public Player detonatedPlayer;
    /**
     * enables the player double speed for 15 seconds
     */
    public void addSpeedBuff() {
        speedBuff = true;
        playerAbilityState.updateSpeed();

        Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {
            speedBuff = false;
            playerAbilityState.updateSpeed();

        }, 300L);
    }

    /**
     * gets if the player has double speed active
     * @return speedBuff
     */
    public boolean hasSpeedBuffOn() {
        return speedBuff;
    }


    private boolean abilityActive = false;

    public void startAbility() {
        abilityActive = true;
    }

    public void stopAbility(double power) {
        if (!abilityActive) return;
        abilityActive = false;
        playerAbilityState.player.getAttribute(Attribute.MOVEMENT_SPEED).removeModifier(EmberAbilityHandler.key);
        if (endTask != null) {

            endTask.cancel();

            endTask = null;
        }

        for (int j = 0; j < 5; j++) {
            Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {
                playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, playerAbilityState.player.getLocation().add(0, 1, 0), 40, 0.5, 0.5, 0.5, 0,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(100, 149, 237), 1.5f));
            }, j * 2L);
        }
        PlayerAbilityState victimAbilityState = playerAbilityState.plugin.abilityManager.getPlayerAbilityState(detonatedPlayer);
        //playerAbilityState.player.sendMessage("planting " + victimAbilityState.player.getName() + " with " + power + " explosion");
        ((EmberAbilityHandler) Style.EMBER.abilityHandler).detonate(victimAbilityState, victimAbilityState == playerAbilityState, power);
    }

    public boolean isAbilityActive() {
        return abilityActive;
    }
}
