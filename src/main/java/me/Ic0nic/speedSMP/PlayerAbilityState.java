package me.Ic0nic.speedSMP;

import org.bukkit.Bukkit;
import org.bukkit.Particle;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicInteger;

public class PlayerAbilityState {
    private boolean autoDodgeActive ;
    private slowStack slowedStack ;
    private AtomicInteger lastSprinted ;
    private BukkitTask chargeTask ;
    private BukkitTask gracePeriodTask;
    private AtomicInteger ultimateCooldown ;
    private boolean doubleSpeed;
    private BukkitTask slownessEffect ;
    private final Player player;
    private final SpeedSMP plugin;
    private HitCount lastHit;
    private int lastChainedAttack = -1;
    private Player lastSlowedPlayer;

    public PlayerAbilityState(Player player, SpeedSMP plugin) {
        this.player = player;
        this.plugin = plugin;
        autoDodgeActive = false;
        doubleSpeed = false;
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
            if (lastHit == null) // if there are no records
                lastHit = new HitCount(0, -1);

            if (lastHit.timeDifference() >= 30) { // if last hit was too long ago
                //plugin.sendMessage(player, "Difference " + lastHit.timeDifference());
                lastHit = new HitCount(1, Bukkit.getCurrentTick());
            } else { // if a valid hit
                if (lastHit.hitNum() == 2) { // aka, about to be 3
                    addAutoDodge();
                    //plugin.sendMessage(player, "Difference " + lastHit.timeDifference());
                    lastHit =  null;
                    //plugin.sendMessage(attacker, "earned your autododge");

                } else {
                    //plugin.sendMessage(attacker, "your combo counter is " + (lastRecord.hitNum()+1));
                    //plugin.sendMessage(player, "Difference " + lastHit.timeDifference());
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
        // إذا كان مؤقت السماحية يعمل، نلغيه لأن اللاعب استأنف الجري
        if (gracePeriodTask != null) {
            gracePeriodTask.cancel();
            gracePeriodTask = null;
        }

        // إذا كان الشحن متوقفاً، نبدأه فوراً
        if (lastSprinted == null) {
            lastSprinted = new AtomicInteger(Bukkit.getCurrentTick());
        }

        if (chargeTask != null)
            chargeTask.cancel();
        chargeTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            // المهمة الدورية (اختياري)
        }, 0L, 20L);
    }

    public void sprintEnded() {
        // بدلاً من التصفير الفوري، نبدأ مؤقت السماحية لمدة ثانية (20 تيك)
        if (gracePeriodTask != null) gracePeriodTask.cancel();

        gracePeriodTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // بعد ثانية، نتأكد إذا كان اللاعب لا يزال لا يجري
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

        // إيقاف الـ Task الخاص بالشحن
        if (chargeTask != null) {
            chargeTask.cancel();
            chargeTask = null;
        }

        // إلغاء أي سماحية كانت تعمل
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

        rate *= 0.1 / (plugin.configManager.speedPerLevel() * plugin.dataManager.getPlayerSpeed(player));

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
        //plugin.getLogger().info("checking for ULTIMATE COOLDOWN ");
        if (ultimateCooldown == null) return false;
        //plugin.getLogger().info("the cooldown isn't null");
        //plugin.getLogger().info("the cooldown is "+(Bukkit.getCurrentTick() - ultimateCooldown.get()));
        return Bukkit.getCurrentTick()-ultimateCooldown.get() <= plugin.dataManager.getPlayerStyle(player).cooldown;
    }

    public boolean canChainAttack() {
        if (lastChainedAttack != ultimateCooldown.get()) return false;
        lastChainedAttack = -1;
        int ultimateCooldownWindow = getUltimateCooldown();
        return plugin.dataManager.getPlayerStyle(player) == Style.STORM && ultimateCooldownWindow <= 30 && ultimateCooldownWindow > 5;
    }
    public void setChainAttack(int tick) {
        lastChainedAttack = tick;
    }

    public int getUltimateCooldown() {
        if (ultimateCooldown == null) return 1201;
        //plugin.getLogger().info("getting ULTIMATE COOLDOWN ");
        //plugin.getLogger().info("the cooldown isn't null");
        //plugin.getLogger().info("the cooldown is "+(Bukkit.getCurrentTick() - ultimateCooldown.get()));
        return Bukkit.getCurrentTick()-ultimateCooldown.get();
    }

    public double getUltimateCooldownRemaining() {
        if (ultimateCooldown == null) return 0;
        return Math.floor((plugin.dataManager.getPlayerStyle(player).cooldown-(Bukkit.getCurrentTick()-ultimateCooldown.get()))/2.)/10;
    }

    public void addDoubleSpeed() {
        doubleSpeed = true;
        plugin.dataManager.updatePlayerSpeed(player);
        player.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, player.getLocation(), 0);
        BukkitTask startTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!doubleSpeed) return;
            for (double i = 0; i < Math.PI * 2; i += Math.PI / 4) {
                double x = Math.cos(i) * 0.5;
                double z = Math.sin(i) * 0.5;
                player.getWorld().spawnParticle(Particle.DUST, player.getLocation().add(x, 0.2, z), 1,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(255, 165, 0), 1.2f)); // برتقالي
            }
        }, 0L, 5L);

        // 2. انتهاء السرعة (بعد 300 تيك - 15 ثانية)
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            doubleSpeed = false;
            plugin.dataManager.updatePlayerSpeed(player);
            startTask.cancel(); // إيقاف دوامة السرعة

            for (int j = 0; j < 5; j++) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    player.getWorld().spawnParticle(Particle.DUST, player.getLocation().add(0, 1, 0), 40, 0.5, 0.5, 0.5, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(100, 149, 237), 1.5f)); // أزرق سماوي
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

record slowStack (int slowLevel, int timeApplied ) {

    public int timeDifference() {
        return Bukkit.getCurrentTick()-timeApplied;
    }
}



record HitCount (int hitNum, int hitTime ) {
    public int timeDifference() {
        return Bukkit.getCurrentTick()-hitTime;
    }
}