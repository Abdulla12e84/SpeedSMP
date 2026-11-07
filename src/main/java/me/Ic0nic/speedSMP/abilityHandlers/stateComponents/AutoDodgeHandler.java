package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.records.HitCount;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * A state component that would handle the ability of auto dodge
 *
 * it enables auto dodge for 5 second for the next hit, after hitting 3 consecutive hits
 */
public class AutoDodgeHandler {

    private final PlayerAbilityState playerAbilityState;

    public AutoDodgeHandler(PlayerAbilityState playerAbilityState) {
        this.playerAbilityState = playerAbilityState;
        autoDodgeActive = false;
    }


    private boolean autoDodgeActive ;

    private HitCount lastHit;

    /**
     * returns if auto dodge ability is active
     * @return autoDodgeActive
     */
    public boolean hasAutoDodge() {
        return autoDodgeActive;
    }

    /**
     * cancels auto dodge ability (if active)
      */
    public void removeAutoDodge() {
        autoDodgeActive = false;
    }

    /**
     * start auto dodge ability for 5 secs (100 ticks)
     */
    public void addAutoDodge() {
        AtomicInteger remaining = new AtomicInteger(100);
        autoDodgeActive = true;
        BossBar bar = Bukkit.createBossBar("Dodge Ready",  BarColor.PURPLE, BarStyle.SOLID);
        bar.addPlayer(playerAbilityState.player);
        Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, task -> {
            if (remaining.decrementAndGet() == 0 || !autoDodgeActive) {
                autoDodgeActive=false;
                bar.removePlayer(playerAbilityState.player);
                task.cancel();
            }
            bar.setProgress(remaining.get()/100.);
            playerAbilityState.player.getWorld().spawnParticle(Particle.ASH, playerAbilityState.player.getLocation().add(0,1,0), 10, 0.5, 0.5, 0.5);
        },0L, 1L);
    }


    /**
     *
     *
     */
    public void incrementHitCount() {
        if (!hasAutoDodge() && playerAbilityState.cooldown.getUltimateCooldown() > 200) {
            if (lastHit == null)
                lastHit = new HitCount(0, -1);

            if (lastHit.timeDifference() >= 30) {

                lastHit = new HitCount(1, Bukkit.getCurrentTick());
            } else {
                if (lastHit.hitNum() == 2) {
                    addAutoDodge();

                    lastHit =  null;

                } else {

                    lastHit = new HitCount(lastHit.hitNum() + 1, Bukkit.getCurrentTick());
                }

            }
        }
    }
}
