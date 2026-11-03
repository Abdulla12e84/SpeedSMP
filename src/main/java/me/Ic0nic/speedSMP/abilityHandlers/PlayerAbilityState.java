package me.Ic0nic.speedSMP.abilityHandlers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.records.HitCount;
import me.Ic0nic.speedSMP.records.slowStack;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A playerAbilityState is an object that holds all player related values and methods for a player
 *
 */
public class PlayerAbilityState {

    private final Player player;
    private final SpeedSMP plugin;

    private int speed;
    private Style style;


    private boolean autoDodgeActive ;
    private slowStack slowedStack ;
    private AtomicInteger lastSprinted ;
    private BukkitTask chargeTask ;
    private BukkitTask gracePeriodTask;
    private AtomicInteger ultimateCooldown ;
    private boolean doubleSpeed;
    private BukkitTask slownessEffect ;
    private HitCount lastHit;
    private int lastChainedAttack = -1;
    private Player lastSlowedPlayer;

    public PlayerAbilityState(Player player, SpeedSMP plugin) {
        this.player = player;
        this.plugin = plugin;
        autoDodgeActive = false;
        doubleSpeed = false;
        speed = 0;
        style = Style.EMBER;
    }


    /**
     * sets the speed level of player
     *
     * @param speed speed level to be set to
     * @return if the speed level has successfully been changed
     */
    public boolean setSpeed(int speed) {
        if (speed < plugin.configManager.minLevel() || speed > plugin.configManager.maxLevel()) return false;
        this.speed = speed;
        updateSpeed();
        return true;
    }

    /**
     * retrieves player's speed level
     *
     * @return speed level
     */
    public int getSpeed() {
        return speed;
    }

    /**
     * updates player's movement speed attribute according to the player `speed level` and `speedPerLevel`
     *
     */
    public void updateSpeed() {
        AttributeInstance speedAttr = player.getAttribute(Attribute.MOVEMENT_SPEED);

        speedAttr.setBaseValue(0.1* (1 + (plugin.configManager.speedPerLevel() * (speed * (hasDoubleSpeedOn()?2:1)))-getAppliedSlowness()));
    }


    /**
     * sets the style of player
     *
     * @param style style to be set to
     * @return if the style has successfully been changed
     */
    public boolean setStyle(Style style) {
        this.style = style;
        return true;
    }


    /**
     * retrieves player's style
     *
     * @return  player's style
     */
    public Style getStyle() {
        return style;
    }

    /**
     * Rerolls the player's style randomly
     */
    public void rerollStyle() {
        Style style = Style.values()[(new Random()).nextInt(Style.values().length)];
        setStyle(style);
    }

    public boolean hasAutoDodge() {
        return autoDodgeActive;
    }

    public void removeAutoDodge() {
        autoDodgeActive = false;
    }

    public void addAutoDodge() {
        AtomicInteger remaining = new AtomicInteger(100);
        autoDodgeActive = true;
        BossBar bar = Bukkit.createBossBar("Dodge Ready",  BarColor.PURPLE, BarStyle.SOLID);
        bar.addPlayer(player);
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            if (remaining.decrementAndGet() == 0 || !autoDodgeActive) {
                autoDodgeActive=false;
                bar.removePlayer(player);
                task.cancel();
            }
            bar.setProgress(remaining.get()/100.);
            player.getWorld().spawnParticle(Particle.ASH, player.getLocation().add(0,1,0), 10, 0.5, 0.5, 0.5);
        },0L, 1L);
    }

    public void incrementHitCount() {
        if (!hasAutoDodge() && getUltimateCooldown() > 200) {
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

    public double getAppliedSlowness() {
        if (slowedStack == null) return 0;
        if (slowedStack.timeDifference()> 60) {
            slowedStack=null;
            return 0;
        }

        return 0.05*slowedStack.slowLevel();
    }

    public void incrementSlowness() {
        if (slowedStack != null && slowedStack.timeDifference() <= 60)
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
                    player.getWorld().spawnParticle(Particle.INFESTED, player.getLocation().add(0,1,0), slowedStack.slowLevel(), 0.5, 0.5, 0.5);
                }
            }.runTaskTimer(plugin, 0L, 3L);
        }

    }

    public int getSlownessLevel() {
        if (slowedStack != null && slowedStack.timeDifference() <= 60)
            return slowedStack.slowLevel();
        return 0;
    }

    public void sprintStarted() {

        if (gracePeriodTask != null) {
            gracePeriodTask.cancel();
            gracePeriodTask = null;
        }

        if (lastSprinted == null) {
            lastSprinted = new AtomicInteger(Bukkit.getCurrentTick());
        }

        if (chargeTask != null)
            chargeTask.cancel();
        chargeTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {

        }, 0L, 20L);
    }

    public void sprintEnded() {

        if (gracePeriodTask != null) gracePeriodTask.cancel();

        gracePeriodTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {

            if (!player.isSprinting()) {
                lastSprinted = null;
                if (chargeTask != null) {
                    chargeTask.cancel();
                    chargeTask = null;
                }
            }
        }, 20L);
    }
    public void resetSprint() {
        lastSprinted = null;

        if (chargeTask != null) {
            chargeTask.cancel();
            chargeTask = null;
        }

        if (gracePeriodTask != null) {
            gracePeriodTask.cancel();
            gracePeriodTask = null;
        }
    }
    public double getSprintBonusDamage() {
        if (lastSprinted == null)
            return 0;
        double rate = 20;
        if (getUltimateCooldown() <= 300)
            rate = 17;



        rate *= 0.1 / (plugin.configManager.speedPerLevel() * getSpeed());

        double charge = (Bukkit.getCurrentTick() - lastSprinted.get()) / rate;
        return Math.min(charge, getUltimateCooldown() <= 300 ? 10 : 5);
    }

    public void setUltimateCooldown() {
        if (ultimateCooldown == null)
            ultimateCooldown = new AtomicInteger(Bukkit.getCurrentTick());
        else
            ultimateCooldown.set(Bukkit.getCurrentTick());
    }

    public boolean isUltimateCooldownActive() {

        if (ultimateCooldown == null) return false;

        return Bukkit.getCurrentTick()-ultimateCooldown.get() <= getStyle().configData.getCooldown();
    }

    public boolean canChainAttack() {
        if (lastChainedAttack != ultimateCooldown.get()) return false;
        lastChainedAttack = -1;
        int ultimateCooldownWindow = getUltimateCooldown();
        return getStyle() == Style.STORM && ultimateCooldownWindow <= 30 && ultimateCooldownWindow > 5;
    }
    public void setChainAttack(int tick) {
        lastChainedAttack = tick;
    }

    public int getUltimateCooldown() {
        if (ultimateCooldown == null) return 1201;

        return Bukkit.getCurrentTick()-ultimateCooldown.get();
    }

    public double getUltimateCooldownRemaining() {
        if (ultimateCooldown == null) return 0;
        return Math.floor((getStyle().configData.getCooldown()-(Bukkit.getCurrentTick()-ultimateCooldown.get()))/2.)/10;
    }

    public void addDoubleSpeed() {
        doubleSpeed = true;
        updateSpeed();
        player.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, player.getLocation(), 0);
        BukkitTask startTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!doubleSpeed) return;
            for (double i = 0; i < Math.PI * 2; i += Math.PI / 4) {
                double x = Math.cos(i) * 0.5;
                double z = Math.sin(i) * 0.5;
                player.getWorld().spawnParticle(Particle.DUST, player.getLocation().add(x, 0.2, z), 1,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(255, 165, 0), 1.2f));
            }
        }, 0L, 5L);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            doubleSpeed = false;
            updateSpeed();
            startTask.cancel();

            for (int j = 0; j < 5; j++) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    player.getWorld().spawnParticle(Particle.DUST, player.getLocation().add(0, 1, 0), 40, 0.5, 0.5, 0.5, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(100, 149, 237), 1.5f));
                }, j * 2L);
            }
        }, 300L);
    }

    public boolean hasDoubleSpeedOn() {
        return doubleSpeed;
    }

    public void removeHitCount() {
        lastSprinted=null;
    }

    public int getLastSlowedPlayerEffect() {
        if (lastSlowedPlayer == null) return 0;
        int slownessLevel =  plugin.abilityManager.getPlayerAbilityState(lastSlowedPlayer).getSlownessLevel();
        if (slownessLevel == 0) lastSlowedPlayer = null;
        return slownessLevel;
    }

    public void updateLastSlowedPlayer(Player player) {
        this.lastSlowedPlayer = player;

    }
}

