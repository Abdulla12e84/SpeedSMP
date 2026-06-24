package me.Ic0nic.speedSMP;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class AbilityManager {
    public SpeedSMP plugin;
    public AbilityManager(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    private HashSet<Player> autoDodgeActive = new HashSet<>();
    private HashMap<Player, slowStack> slowedStacks = new HashMap<>();
    private HashMap<Player, Integer> lastSprinted = new HashMap<>();
    private HashMap<Player, BukkitTask> tasks = new HashMap<>();
    private HashMap<Player, AtomicInteger> ultimateCooldowns = new HashMap<>();
    private HashSet<Player> doubleSpeed = new HashSet<>();



    public boolean hasAutoDodge(Player player) {
        return autoDodgeActive.contains(player);
    }
    public void removeAutoDodge(Player player) {
        autoDodgeActive.remove(player);
    }

    public void addAutoDodge(Player player) {
        AtomicInteger remaining = new AtomicInteger(100);
        autoDodgeActive.add(player);
        BossBar bar = Bukkit.createBossBar("Dodge Ready", BarColor.YELLOW, BarStyle.SOLID);
        bar.addPlayer(player);
        Bukkit.getScheduler().runTaskTimer(plugin, task -> {
            if (remaining.decrementAndGet() == 0 || !autoDodgeActive.contains(player)) {
                autoDodgeActive.remove(player);
                bar.removePlayer(player);
                task.cancel();
            }
            bar.setProgress(remaining.get()/100.);
            player.getWorld().spawnParticle(Particle.ASH, player.getLocation().add(0,1,0), 10, 0.5, 0.5, 0.5);
        },0L, 1L);
    }

    public void applySlowness(Player player) {
        slowStack current =  slowedStacks.get(player);
        if (current != null && Bukkit.getCurrentTick()- current.timeApplied() <= 60)
            slowedStacks.put(player, new slowStack(current.slowLevel()+1, Bukkit.getCurrentTick()));
        else
            slowedStacks.put(player, new slowStack(1, Bukkit.getCurrentTick()));


        plugin.dataManager.updatePlayerSpeed(player);

        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.dataManager.updatePlayerSpeed(player), 61L);


    }


    public double getAppliedSlowness(Player player) {
        slowStack current =  slowedStacks.get(player);
        if (current == null) return 0;
        if (Bukkit.getCurrentTick() -current.timeApplied()> 60) {
            slowedStacks.remove(player);
            return 0;
        }

        return 0.05*current.slowLevel();
    }

    public int getSlownessLevel(Player player) {
        slowStack current =  slowedStacks.get(player);
        if (current != null && Bukkit.getCurrentTick()- current.timeApplied() <= 60)
            return current.slowLevel();
        return 0;
    }

    public void sprintStarted(Player player) {
        //plugin.sendMessage(player, "Sprinting started");
        lastSprinted.put(player, Bukkit.getCurrentTick());
        BukkitTask task =  tasks.get(player);
        if (task!=null)
            task.cancel();
        task= Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            // خليناها تعليق هنا بناءً على طلبك لمنع ظهور الجملة النصية وتداخلها
            // player.sendActionBar(MiniMessage.miniMessage().deserialize("<aqua>+" + ((int)getSprintBonusDamage(player))+" charge"));
        },0L,20L);
        tasks.put(player,task);
    }


    public double getSprintBonusDamage(Player player) {
        if (!lastSprinted.containsKey(player))
            return 0;

        return Math.min((Bukkit.getCurrentTick() - lastSprinted.get(player))/20.,5);
    }


    public void sprintEnded(Player player) {
        lastSprinted.remove(player);
        BukkitTask task =  tasks.remove(player);
        if (task != null) task.cancel();

    }


    public void activateUltimate(Player player) {
        if (plugin.dataManager.getPlayerSpeed(player) < plugin.configManager.ultimateLevelRequirement()) return;
        if (isUltimateCooldownActive(player)) return;

        if (!plugin.dataManager.getPlayerStyle(player).ultimateAbility(player, plugin)) return;
        plugin.sendMessage(player,"ULTIMATE ACTIVATED!");
        ultimateCooldowns.put(player,new AtomicInteger(Bukkit.getCurrentTick()));
    }

    public boolean isUltimateCooldownActive(Player player) {
        AtomicInteger cooldown = ultimateCooldowns.get(player);
        plugin.getLogger().info("checking for ULTIMATE COOLDOWN ");
        if (cooldown == null) return false;
        plugin.getLogger().info("the cooldown isn't null");
        plugin.getLogger().info("the cooldown is "+(Bukkit.getCurrentTick() - cooldown.get()));
        return Bukkit.getCurrentTick()-cooldown.get() <= plugin.dataManager.getPlayerStyle(player).cooldown;
    }

    public void addDoubleSpeed(Player player) {
        doubleSpeed.add(player);
        plugin.dataManager.updatePlayerSpeed(player);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            doubleSpeed.remove(player);
            plugin.dataManager.updatePlayerSpeed(player);
        },300L);
    }

    public boolean hasDoubleSpeedOn(Player player) {
        return doubleSpeed.contains(player);
    }

}

record slowStack (int slowLevel, int timeApplied ) {}