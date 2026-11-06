package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.scheduler.BukkitTask;


/**
 * handles the double speed used by Ember's Ultimate
 */
public class DoubleSpeedHandler {
    public static NamespacedKey doubleSpeedKey;
    private final PlayerAbilityState playerAbilityState;

    public DoubleSpeedHandler(PlayerAbilityState playerAbilityState) {
        this.playerAbilityState = playerAbilityState;
        doubleSpeed = false;
    }

    private boolean doubleSpeed;

    /**
     * enables the player double speed for 15 seconds
     */
    public void addDoubleSpeed() {
        doubleSpeed = true;
        playerAbilityState.updateSpeed();
        playerAbilityState.player.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, playerAbilityState.player.getLocation(), 0);
        BukkitTask startTask = Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, () -> {
            if (!doubleSpeed) return;
            for (double i = 0; i < Math.PI * 2; i += Math.PI / 4) {
                double x = Math.cos(i) * 0.5;
                double z = Math.sin(i) * 0.5;
                playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, playerAbilityState.player.getLocation().add(x, 0.2, z), 1,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(255, 165, 0), 1.2f));
            }
        }, 0L, 5L);

        Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {
            doubleSpeed = false;
            playerAbilityState.updateSpeed();
            startTask.cancel();

            for (int j = 0; j < 5; j++) {
                Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {
                    playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, playerAbilityState.player.getLocation().add(0, 1, 0), 40, 0.5, 0.5, 0.5, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(100, 149, 237), 1.5f));
                }, j * 2L);
            }
        }, 300L);
    }

    /**
     * gets if the player has double speed active
     * @return doubleSpeed
     */
    public boolean hasDoubleSpeedOn() {
        return doubleSpeed;
    }
}
