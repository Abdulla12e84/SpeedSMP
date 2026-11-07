package me.Ic0nic.speedSMP.enums.abilityHandlers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;


/**
 * Phantom Style's {@link AbstractAbilityHandler}
 */
public class PhantomAbilityHandler extends AbstractAbilityHandler {
    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {

        Player player = playerAbilityState.player;
        SpeedSMP plugin = playerAbilityState.plugin;

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.hideEntity(plugin, player);
        }
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 200, 1, false, false));

        final double[] radius = {0.5};
        final int[] height = {0};
        BukkitTask effectTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            double y = player.getLocation().getY() + (height[0] * 0.2);
            for (double i = 0; i < Math.PI * 2; i += Math.PI / 8) {
                double x = Math.cos(i) * radius[0];
                double z = Math.sin(i) * radius[0];
                player.getWorld().spawnParticle(Particle.DUST, player.getLocation().getX() + x, y, player.getLocation().getZ() + z, 1,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(97, 110, 144), 1.0f));
                player.getWorld().spawnParticle(Particle.DUST, player.getLocation().getX() + x, y, player.getLocation().getZ() + z, 1,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(60, 69, 92), 1.0f));
            }
            radius[0] += 0.05;
            height[0]++;
        }, 0L, 2L);
        Bukkit.getScheduler().runTaskLater(plugin, effectTask::cancel, 20L);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.showPlayer(plugin, player);
            }
            plugin.playSound(player, Sounds.PHANTOM_ULTIMATE_END);
            plugin.sendMessage(player, Messages.PHANTOM_ULTIMATE_END, null);

            for (int j = 0; j < 3; j++) {
                final int wave = j;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    player.getWorld().spawnParticle(Particle.DUST, player.getLocation().add(0, 1, 0), 100, 0.5 + wave, 0.5 + wave, 0.5 + wave, 0,
                            new Particle.DustOptions(org.bukkit.Color.WHITE, 1.5f + wave));
                }, j * 2L);
            }

            player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 0));
        }, 200L);

        return true;
    }



    /**
     * applies the dodge if it's active
     * @param playerAbilityState The victim
     * @param event The damage event
     */
    @Override
    public void onAttemptsAttacked(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        if (playerAbilityState.autoDodgeHandler.hasAutoDodge()) { event.setCancelled(true); playerAbilityState.autoDodgeHandler.removeAutoDodge(); return; }
        playerAbilityState.sprintTrackerHandler.removeHitCount();
    }

    /**
     * halves the damage when the player is within ability duration
     *
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    @Override
    public void onAttemptsAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        if (playerAbilityState.cooldown.getUltimateCooldown() <= 200) event.setDamage(event.getDamage() * 0.5);
    }

    /**
     * increases the hit counter
     *
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    @Override
    public void onAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        playerAbilityState.autoDodgeHandler.incrementHitCount();
    }

}
