package me.Ic0nic.speedSMP;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public enum Style {
    // cooldown is in ticks, 60 secs is 1200 ticks
    STORM(1200) {
        @Override
        public boolean ultimateAbility(Player player, SpeedSMP plugin)  {

            LivingEntity entity =  null;
            boolean isChained = plugin.abilityManager.getPlayerAbilityState(player).getUltimateCooldown() <= 30;
            double closestAngle = plugin.configManager.stormUltimateAngleTolerance(); // degrees
            if (isChained)
                closestAngle = plugin.configManager.stormUltimateChainedAngleTolerance();

            for (Entity current: player.getNearbyEntities(15, 15, 15)) {
                if (!(current instanceof LivingEntity)) continue;

                Vector toTarget = current.getLocation().toVector()
                        .subtract(player.getLocation().toVector()).normalize();
                Vector lookDir = player.getLocation().getDirection();

                double angle = Math.toDegrees(Math.acos(toTarget.dot(lookDir)));
                if (angle < closestAngle && player.hasLineOfSight(current)) {
                    closestAngle = angle;
                    entity = (LivingEntity)current;
                }
            } player.getTargetEntity(10);


            if (entity == null) {
                plugin.sendMessage(player, " missed hahaha");
                return true;}

            plugin.sendMessage(player, "The Difference in angle is " + closestAngle);
            Location loc = player.getLocation();
            loc.set(entity.getLocation().x(), entity.getLocation().y(), entity.getLocation().z());
            player.teleport(loc);
            player.getWorld().strikeLightningEffect(entity.getLocation());
            if (isChained)
                entity.setHealth(Math.max(0,entity.getHealth() - (entity.getAttribute(Attribute.MAX_HEALTH).getValue()*0.15)));
            else
                entity.setHealth(Math.max(0,entity.getHealth() - (entity.getAttribute(Attribute.MAX_HEALTH).getValue()*0.25)));

            plugin.getLogger().info("Ultimate Damage" +Math.max(0,entity.getAttribute(Attribute.MAX_HEALTH).getValue()*0.25));
            entity.damage(0.1, player);

            float yaw = (float)Math.toRadians(loc.getYaw() + (Math.random()*180-90)); // 0 for now, but originally 45


            entity.setVelocity(entity.getVelocity().add(new Vector(-Math.sin(yaw),1,Math.cos(yaw))));
            plugin.abilityManager.getPlayerAbilityState(player).setChainAttack(Bukkit.getCurrentTick());

            return true;
        }

        @Override
        public void applyPassive(Player player,EntityDamageByEntityEvent event, SpeedSMP plugin) {


            if (event.getDamager() == player) {
                if (event.getEntity() instanceof Player victim) {
                    plugin.abilityManager.applySlowness(victim);
                    plugin.abilityManager.getPlayerAbilityState(player).updateLastSlowedPlayer(victim);
                    plugin.sendMessage(player, "Slowness applied");
                }

            }
        }
    },
    PHANTOM(1200) {
        @Override
        public boolean ultimateAbility(Player player, SpeedSMP plugin) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.hideEntity(plugin, player);
            }

            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 200, 1));
            player.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER,player.getLocation(),10,0.5,0.5,0.5);
            Bukkit.getScheduler().runTaskLater(plugin , () -> {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.showPlayer(plugin, player);
                }
                player.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER,player.getLocation(),10,0.5,0.5,0.5);
                player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING,200,0));
            },200L);
            return true;
        }

        @Override
        public void applyPassive(Player player,EntityDamageByEntityEvent event, SpeedSMP plugin) {
            PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);
            if (event.getEntity() == player) {
                // If phantom is one being hit

                // Autododge (if possible)

                if (playerAbilityState.hasAutoDodge()) {
                    event.setCancelled(true);
                    playerAbilityState.removeAutoDodge();
                    return;
                }
                // Reset Hit Counter
                playerAbilityState.removeHitCount();


            } else if (event.getDamager() == player) {
                // if phantom is the attacker
                playerAbilityState.incrementHitCount();
                if (playerAbilityState.getUltimateCooldown() <= 200) {
                    event.setDamage(event.getDamage() * 0.5);
                }
            }
        }
    },
    EMBER(1200) {
        @Override
        public boolean ultimateAbility(Player player, SpeedSMP plugin) {
            plugin.abilityManager.getPlayerAbilityState(player).addDoubleSpeed();
            return true;
        }

        @Override
        public void applyPassive(Player player,EntityDamageByEntityEvent event, SpeedSMP plugin) {
            PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);
            if (event.getEntity() == player) {
                // If ember is one being hit

                if (player.isSprinting())
                    playerAbilityState.sprintStarted();

            } else if (event.getDamager() == player) {
                // if ember is the attacker
                event.setDamage(event.getDamage() + playerAbilityState.getSprintBonusDamage());
                playerAbilityState.sprintEnded();
                //plugin.sendMessage(attacker,"applied damage");

            }
        }
    };



    Style(int cooldown) {
        this.cooldown = cooldown;
    }

    public final int cooldown;

    public abstract boolean ultimateAbility(Player player, SpeedSMP plugin);

    public abstract void applyPassive(Player player, EntityDamageByEntityEvent event, SpeedSMP plugin); // When a player hit happens
}



