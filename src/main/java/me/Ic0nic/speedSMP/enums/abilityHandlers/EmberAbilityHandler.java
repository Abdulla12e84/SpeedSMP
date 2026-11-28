package me.Ic0nic.speedSMP.enums.abilityHandlers;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.EmberConfigData;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;


/**
 * Ember Style's {@link AbstractAbilityHandler}
 */
public class EmberAbilityHandler extends AbstractAbilityHandler {
    public static final NamespacedKey key = new NamespacedKey("speedsmp","ember");


    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        EmberConfigData configData = (EmberConfigData) Style.EMBER.configData;

        AttributeInstance speedAttr = playerAbilityState.player.getAttribute(Attribute.MOVEMENT_SPEED);

        if (speedAttr == null) return false;

        playerAbilityState.emberDataHandler.detonatedPlayer = playerAbilityState.player;

        speedAttr.addModifier(new AttributeModifier(key, configData.getSpeedBuff(), AttributeModifier.Operation.MULTIPLY_SCALAR_1));
        playerAbilityState.emberDataHandler.startAbility();
        Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {

            playerAbilityState.emberDataHandler.stopAbility(playerAbilityState.sprintTrackerHandler.getSprintBonusDamage());
            playerAbilityState.sprintTrackerHandler.resetSprint();
        }, configData.getDuration());

        playerAbilityState.player.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, playerAbilityState.player.getLocation(), 0);
         Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, thisTask -> {
            if (!playerAbilityState.emberDataHandler.isAbilityActive()) {
                thisTask.cancel();
                return;
            }
            for (double i = 0; i < Math.PI * 2; i += Math.PI / 4) {
                double x = Math.cos(i) * 0.5;
                double z = Math.sin(i) * 0.5;
                playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, playerAbilityState.player.getLocation().add(x, 0.2, z), 1,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(255, 165, 0), 1.2f));
            }

        }, 0L, 5L);

         /*playerAbilityState.emberDataHandler.endTask = Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {

            for (int j = 0; j < 5; j++) {
                Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {
                    playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, playerAbilityState.player.getLocation().add(0, 1, 0), 40, 0.5, 0.5, 0.5, 0,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(100, 149, 237), 1.5f));
                }, j * 2L);
            }
        }, 160L);*/



        return true;
    }

    public void detonate(PlayerAbilityState playerAbilityState, boolean isUser, double power) {
        EmberConfigData configData = (EmberConfigData) Style.EMBER.configData;
        float pwr = (float) Math.max(1, Math.pow(power, configData.getGrowthRate()));
        if (isUser) {

            playerAbilityState.player.getWorld().createExplosion(playerAbilityState.player, pwr, configData.getCauseFire(), false);
            return;
        }

        int[] timer = {configData.getDetonateDelay()};
        Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {
            playerAbilityState.player.getWorld().createExplosion(playerAbilityState.player.getLocation(), pwr, configData.getCauseFire(), false);
        }, timer[0]);
        Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, task -> {
            playerAbilityState.player.getWorld().spawnParticle(Particle.FLAME, playerAbilityState.player.getLocation().add(0,1,0),3,0.5,0.5, 0.5,0);
            timer[0] -= 2;
            if (timer[0] <= 0) {
                task.cancel();
            }
        },0L, 2L);

    }


    /**
     * resets an ember user sprint when being attacked
     * @param playerAbilityState The victim
     * @param event The damage event
     */
    @Override
    public void onAttacked(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        playerAbilityState.sprintTrackerHandler.resetSprint();
        playerAbilityState.plugin.actionBarListener.refreshActionBar(playerAbilityState);
    }

    /**
     * adds the sprint bonus damage and resets the sprint again
     *
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    @Override
    public void onAttemptsAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        /*if (!playerAbilityState.emberDataHandler.isAbilityActive()) {
            if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
            if (!(event.getEntity() instanceof Player victim)) return;
            playerAbilityState.emberDataHandler.detonatedPlayer = victim;
            playerAbilityState.emberDataHandler.stopAbility(playerAbilityState.sprintTrackerHandler.getSprintBonusDamage());
            playerAbilityState.sprintTrackerHandler.resetSprint();
            return;
        }*/
        if (playerAbilityState.emberDataHandler.isAbilityActive()) return;

        event.setDamage(event.getDamage() + playerAbilityState.sprintTrackerHandler.getSprintBonusDamage());

        playerAbilityState.sprintTrackerHandler.resetSprint();
    }

    /**
     * handles an attack when the ability is active
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    @Override
    public void onAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
        if (!playerAbilityState.emberDataHandler.isAbilityActive()) return;
        if (!(event.getEntity() instanceof Player victim)) return;
        playerAbilityState.emberDataHandler.detonatedPlayer = victim;
        playerAbilityState.emberDataHandler.stopAbility(playerAbilityState.sprintTrackerHandler.getSprintBonusDamage());
        playerAbilityState.sprintTrackerHandler.resetSprint();
        playerAbilityState.plugin.actionBarListener.refreshActionBar(playerAbilityState);
    }


    /**
     * produces the passive number that is displayed in actionbar
     * @param playerAbilityState
     * @return
     */
    @Override
    public String getPassiveDisplay(PlayerAbilityState playerAbilityState) {

        return String.valueOf((int) playerAbilityState.sprintTrackerHandler.getSprintBonusDamage());
    }
}
