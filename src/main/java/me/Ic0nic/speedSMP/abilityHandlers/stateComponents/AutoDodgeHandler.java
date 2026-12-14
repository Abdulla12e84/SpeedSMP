package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.PhantomConfigData;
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
    private int autoDodgeEnd = -1;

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
        PhantomConfigData configData = (PhantomConfigData) Style.PHANTOM.configData;
        AtomicInteger remaining = new AtomicInteger(configData.getPassiveDuration());
        autoDodgeActive = true;
        autoDodgeEnd = Bukkit.getCurrentTick() + configData.getPassiveDuration();
        BossBar bar = Bukkit.createBossBar("Dodge Ready",  BarColor.PURPLE, BarStyle.SOLID);
        bar.addPlayer(playerAbilityState.player);

        playerAbilityState.plugin.actionBarListener.refreshActionBar(playerAbilityState);
        // update action bar alternating (every 2 ticks)
        boolean[] update = {true};


        Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, task -> {
            if (remaining.decrementAndGet() == 0 || !autoDodgeActive) {
                autoDodgeActive=false;
                bar.removePlayer(playerAbilityState.player);
                task.cancel();
            }
            bar.setProgress(remaining.get()/100.);
            playerAbilityState.player.getWorld().spawnParticle(Particle.ASH, playerAbilityState.player.getLocation().add(0,1,0), 10, 0.5, 0.5, 0.5);

            update[0] = !update[0];

            if (update[0]) {
                playerAbilityState.plugin.actionBarListener.refreshActionBar(playerAbilityState);
            }

        },0L, 1L);
    }


    /**
     *
     *
     */
    public void incrementHitCount() {
        PhantomConfigData configData = (PhantomConfigData) Style.PHANTOM.configData;
        if (!hasAutoDodge() && playerAbilityState.cooldown.getUltimateCooldown() > configData.getDuration()) {
            if (lastHit == null)
                lastHit = new HitCount(0, -1);

            if (lastHit.timeDifference() >= 30) {

                lastHit = new HitCount(1, Bukkit.getCurrentTick());
            } else {
                if (lastHit.hitNum() == configData.getPassiveHitsNeeded()-1) {
                    addAutoDodge();

                    lastHit =  null;

                } else {

                    lastHit = new HitCount(lastHit.hitNum() + 1, Bukkit.getCurrentTick());
                }

            }
        }
    }

    public double getRemainingTime() {
        if (!autoDodgeActive) return 0;
        if (Bukkit.getCurrentTick() > autoDodgeEnd) return 0;

        return (autoDodgeEnd - Bukkit.getCurrentTick()) /20d;
    }
}
