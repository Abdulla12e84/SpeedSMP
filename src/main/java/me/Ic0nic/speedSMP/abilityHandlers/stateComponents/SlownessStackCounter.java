package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.records.slowStack;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.StormConfigData;


/**
 * tracks how many slow stacks have been inflicted on the player,
 * and who is the last player been inflicted with slowness by the player (if the player has STORM style)
 */
public class SlownessStackCounter {
    public static NamespacedKey slownessModifierKey;
    private final PlayerAbilityState playerAbilityState;

    public SlownessStackCounter(PlayerAbilityState playerAbilityState) {
        this.playerAbilityState = playerAbilityState;
    }


    private BukkitTask slownessEffect ;

    private Player lastSlowedPlayer;

    private slowStack slowedStack ;

    /**
     * gets the percentage the player slowed down and returns it (while checking if applied slowness hasn't expired)
     * @return The percentage the player slowed down
     */
    public double getAppliedSlowness() {
        if (slowedStack == null) return 0;
        if (slowedStack.timeDifference()> ((StormConfigData) Style.STORM.configData).getSlowDuration()) {
            slowedStack=null;
            return 0;
        }

        return -((StormConfigData) Style.STORM.configData).getSlowAmplifier() * slowedStack.slowLevel();
    }

    /**
     * increases the slow stack for the player
     */
    public void incrementSlowness() {
        if (slowedStack != null && slowedStack.timeDifference() <= ((StormConfigData) Style.STORM.configData).getSlowDuration())
            slowedStack = new slowStack(slowedStack.slowLevel()+1, Bukkit.getCurrentTick());
        else
            slowedStack = new slowStack(1, Bukkit.getCurrentTick());

        if (slownessEffect == null) {
            slownessEffect = new BukkitRunnable() {
                @Override
                public void run() {

                    if (slowedStack == null || slowedStack.slowLevel() == 0) {
                        this.cancel();
                        slowedStack = null;
                        return;
                    }
                    playerAbilityState.player.getWorld().spawnParticle(Particle.INFESTED, playerAbilityState.player.getLocation().add(0,1,0), slowedStack.slowLevel(), 0.5, 0.5, 0.5);
                }
            }.runTaskTimer(playerAbilityState.plugin, 0L, 3L);
        }

    }

    /**
     * gets the level (or stacks) of slowness applied to the player
     * @return level of slowness
     */
    public int getSlownessLevel() {
        if (slowedStack != null && slowedStack.timeDifference() <= 60)
            return slowedStack.slowLevel();
        return 0;
    }

    /**
     * @return the last enemy slowed by the player's slowness level
     */
    public int getLastSlowedPlayerEffect() {
        if (lastSlowedPlayer == null) return 0;
        int slownessLevel = playerAbilityState.plugin.abilityManager.getPlayerAbilityState(lastSlowedPlayer).slowStackCounter.getSlownessLevel();
        if (slownessLevel == 0) lastSlowedPlayer = null;
        return slownessLevel;
    }

    /**
     * updates the last slowed enemy by the player
     * @param player The enemy to be updated
     */
    public void updateLastSlowedPlayer(Player player) {
        this.lastSlowedPlayer = player;

    }




}
