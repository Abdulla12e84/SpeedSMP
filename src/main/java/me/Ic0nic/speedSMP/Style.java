package me.Ic0nic.speedSMP;

import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public enum Style {
    // cooldown is in ticks, 60 secs is 1200 ticks
    STORM(1200) {
        @Override
        public boolean ultimateAbility(Player player, SpeedSMP plugin) {
            Entity entityAimed = player.getTargetEntity(10);
            if (entityAimed == null) return false;
            if (!(entityAimed instanceof LivingEntity)) return false;
            LivingEntity entity =  (LivingEntity) entityAimed;
            player.teleport(entity.getLocation());
            entity.setHealth(Math.max(0,entity.getAttribute(Attribute.MAX_HEALTH).getValue()*0.25));
            entity.damage(0.1, player);
            entity.setVelocity(entity.getVelocity().add(new Vector(0,3,0)));

            return true;
        }
    },
    PHANTOM(1200) {
        @Override
        public boolean ultimateAbility(Player player, SpeedSMP plugin) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.hideEntity(plugin, player);
            }
            Bukkit.getScheduler().runTaskLater(plugin , () -> {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.showPlayer(plugin, player);
                }
            },300L);
            return true;
        }
    },
    EMBER(1200) {
        @Override
        public boolean ultimateAbility(Player player, SpeedSMP plugin) {
            plugin.abilityManager.addDoubleSpeed(player);
            return true;
        }

    };



    Style(int cooldown) {
        this.cooldown = cooldown;
    }

    public final int cooldown;

    public abstract boolean ultimateAbility(Player player, SpeedSMP plugin);
}
