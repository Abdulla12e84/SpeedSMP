package me.Ic0nic.speedSMP;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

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
            entity.damage(entity.getHealth()*0.25,player);
            entity.setVelocity(player.getLocation().getDirection().multiply(player.getLocation().getDirection().multiply(0.25)));

            return true;
        }
    },
    PHANTOM(1200) {
        @Override
        public boolean ultimateAbility(Player player, SpeedSMP plugin) {
            player.setInvisible(true);
            Bukkit.getScheduler().runTaskLater(plugin , () -> {
                player.setInvisible(false);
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
