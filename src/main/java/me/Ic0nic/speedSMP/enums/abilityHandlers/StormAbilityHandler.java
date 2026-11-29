package me.Ic0nic.speedSMP.enums.abilityHandlers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.configData.StormConfigData;
import me.Ic0nic.speedSMP.enums.Style;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;


/**
 * Storm Style's {@link AbstractAbilityHandler}
 */
public class StormAbilityHandler extends AbstractAbilityHandler {
    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        StormConfigData configData = (StormConfigData) Style.STORM.configData;

        Player player = playerAbilityState.player;
        SpeedSMP plugin = playerAbilityState.plugin;

        LivingEntity entity = null;
        boolean isChained = plugin.abilityManager.getPlayerAbilityState(player).cooldown.getUltimateCooldown() <= 30;
        double closestAngle = plugin.configManager.stormUltimateAngleTolerance();
        if (isChained) closestAngle = plugin.configManager.stormUltimateChainedAngleTolerance();

        for (Entity current : player.getNearbyEntities(configData.getRange(), configData.getRange(), configData.getRange())) {
            if (!(current instanceof LivingEntity)) continue;
            Vector toTarget = current.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
            Vector lookDir = player.getLocation().getDirection();
            double angle = Math.toDegrees(Math.acos(toTarget.dot(lookDir)));
            if (angle < closestAngle && player.hasLineOfSight(current)) {
                closestAngle = angle;
                entity = (LivingEntity) current;
            }
        }

        if (entity == null) {
            plugin.sendMessage(player, Messages.MISSED_STORM_ULTIMATE, null);
            return false;
        }

        Location loc = player.getLocation();

        loc.set(entity.getLocation().x(), entity.getLocation().y(), entity.getLocation().z());
        loc.subtract(entity.getLocation().toVector().subtract(player.getLocation().toVector()).normalize());
        player.teleport(loc);
        player.getWorld().strikeLightningEffect(entity.getLocation());
        Vector knockbackVec = null;
        playKnockbackPathEffect(entity, knockbackVec, plugin);


        playerAbilityState.stormDamageBypass =true;
        if (isChained) {
            entity.damage(entity.getAttribute(Attribute.MAX_HEALTH).getValue() * configData.getChainedDamage(), player);
        } else {
            entity.damage(entity.getAttribute(Attribute.MAX_HEALTH).getValue() * configData.getDamage(), player);
        }


        float yaw = (float) Math.toRadians(loc.getYaw() + (Math.random() * 180 - 90));
        knockbackVec = new Vector(-Math.sin(yaw), 1, Math.cos(yaw));
        entity.setVelocity(entity.getVelocity().add(knockbackVec));

        playKnockbackPathEffect(entity, knockbackVec, plugin);

        plugin.abilityManager.getPlayerAbilityState(player).setChainAttack(Bukkit.getCurrentTick());
        return true;
    }

    private void playKnockbackPathEffect(LivingEntity entity, Vector velocity, SpeedSMP plugin) {
        new BukkitRunnable() {
            int ticks = 0;
            boolean hasLanded = false;
            Location lastLoc = entity.getLocation().clone();

            @Override
            public void run() {

                if (!hasLanded && ticks < 40) {

                    entity.getWorld().spawnParticle(
                            Particle.DUST,
                            entity.getLocation().add(0, 0.5, 0),
                            8, 0.25, 0.25, 0.25, 0.05,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(0x25, 0xA0, 0xB1), 1.2f)
                    );

                    lastLoc = entity.getLocation().clone();

                    if (entity.isOnGround() && ticks > 5) {
                        hasLanded = true;
                    }
                    ticks++;
                }

                else {

                    for (int i = 0; i < 32; i++) {
                        double angle = i * Math.PI / 16;
                        double x = Math.cos(angle) * 1.0;
                        double z = Math.sin(angle) * 1.0;

                        entity.getWorld().spawnParticle(
                                Particle.DUST,
                                lastLoc.clone().add(0, 0.1, 0).add(x, 0, z),
                                2, 0.05, 0.05, 0.05, 0,
                                new Particle.DustOptions(org.bukkit.Color.WHITE, 1.2f)
                        );
                    }
                    this.cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }



    /**
     * applies slowness to the victim and updates lastSlowedPlayer to the victim
     *
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    @Override
    public void onAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        playerAbilityState.plugin.abilityManager.applySlowness(victim);
        playerAbilityState.slowStackCounter.updateLastSlowedPlayer(victim);
        playerAbilityState.plugin.actionBarListener.refreshActionBar(playerAbilityState);


    }


    /**
     * changes damage to true damage when attacked by a storm ability
     *
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    @Override
    public void onAttemptsAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        if (!playerAbilityState.stormDamageBypass) return;

        event.setDamage(EntityDamageEvent.DamageModifier.ARMOR, 0);
        event.setDamage(EntityDamageEvent.DamageModifier.MAGIC, 0);



        playerAbilityState.stormDamageBypass = false;
    }

    /**
     * produces the passive number that is displayed in actionbar
     * @param playerAbilityState
     * @return
     */
    @Override
    public String getPassiveDisplay(PlayerAbilityState playerAbilityState) {
        int slownessLevel = playerAbilityState.slowStackCounter.getLastSlowedPlayerEffect();
        return slownessLevel >0 ? slownessLevel+"" : playerAbilityState.plugin.actionBarListener.falseSlownessIcon;
    }
}
