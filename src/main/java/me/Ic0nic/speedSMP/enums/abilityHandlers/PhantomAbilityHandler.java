package me.Ic0nic.speedSMP.enums.abilityHandlers;

import io.papermc.paper.datacomponent.item.ResolvableProfile;
import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.PhantomConfigData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;


/**
 * Phantom Style's {@link AbstractAbilityHandler}
 */
public class PhantomAbilityHandler extends AbstractAbilityHandler {
    private final static NamespacedKey key = new NamespacedKey("speedsmp","phantom");
    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        PhantomConfigData configData = (PhantomConfigData) Style.PHANTOM.configData;

        Player player = playerAbilityState.player;
        SpeedSMP plugin = playerAbilityState.plugin;

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.hideEntity(plugin, player);
        }
        boolean hadInvis = player.hasPotionEffect(PotionEffectType.INVISIBILITY);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, configData.getDuration(), 1, false, false));

        final double[] radius = {0.5};
        final int[] height = {0};
        Location effectLoc = player.getLocation();
        BukkitTask effectTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            double y = effectLoc.getY() + (height[0] * 0.2);
            for (double i = 0; i < Math.PI * 2; i += Math.PI / 8) {
                double x = Math.cos(i) * radius[0];
                double z = Math.sin(i) * radius[0];
                effectLoc.getWorld().spawnParticle(Particle.DUST, effectLoc.getX() + x, y, effectLoc.getZ() + z, 1,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(97, 110, 144), 1.0f));
                effectLoc.getWorld().spawnParticle(Particle.DUST, effectLoc .getX() + x, y, effectLoc.getZ() + z, 1,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(60, 69, 92), 1.0f));
            }
            radius[0] += 0.05;
            height[0]++;

        }, 0L, 2L);
        Bukkit.getScheduler().runTaskLater(plugin, effectTask::cancel, 20L);

        if (playerAbilityState.plugin.versionManager.is21_9()) {
            int[] timer = {configData.getDuration()};
            Mannequin[] mannequin = new Mannequin[1];
            ResolvableProfile profile = ResolvableProfile.resolvableProfile().addProperties(player.getPlayerProfile().getProperties()).build();

            Bukkit.getScheduler().runTaskTimer(plugin, task -> {
                timer[0] -= configData.getPingInterval();
                if (timer[0] <= 0) {
                    task.cancel();

                    if (mannequin[0] != null) {
                        mannequin[0].remove();
                    }

                    return;
                }
                if (mannequin[0] != null) {
                    mannequin[0].getWorld().spawnParticle(Particle.POOF,  mannequin[0].getLocation().add(0,1,0), 15, 0.3, 0.5, 0.3, 0.05);
                    mannequin[0].getWorld().spawnParticle(Particle.END_ROD,  mannequin[0].getLocation().add(0,1,0), 10, 0.25, 0.5, 0.25, 0.04);
                    mannequin[0].remove();


                }
                Location loc = player.getLocation();
                mannequin[0] = player.getWorld().spawn(loc, Mannequin.class, manne -> {
                    manne.setPersistent(false);
                    manne.getPersistentDataContainer().set(key, PersistentDataType.BOOLEAN, true);
                    manne.setCustomNameVisible(false);
                    manne.setRotation(loc.getYaw(), loc.getPitch());
                    manne.setImmovable(true);
                    manne.setCollidable(false);
                    manne.setInvulnerable(true);
                    manne.setAI(false);
                    manne.setGravity(false);
                    manne.setSilent(true);
                    manne.setInvisible(hadInvis);

                    EntityEquipment equip = manne.getEquipment(), playerEquip = player.getEquipment();
                    equip.setHelmet(playerEquip.getHelmet());
                    equip.setChestplate(playerEquip.getChestplate());
                    equip.setLeggings(playerEquip.getLeggings());
                    equip.setBoots(playerEquip.getBoots());
                    equip.setItemInMainHand(playerEquip.getItemInMainHand());
                    equip.setItemInOffHand(playerEquip.getItemInOffHand());
                    manne.setProfile(profile);

                });


            }, 19L, configData.getPingInterval());
        }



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
            int duration = configData.getLegacyGlowDuration();
            if (playerAbilityState.plugin.versionManager.is21_9())
                duration = configData.getGlowDuration();
            player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, duration, 0));
        }, configData.getDuration());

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
        PhantomConfigData configData = (PhantomConfigData) Style.PHANTOM.configData;
        if (playerAbilityState.cooldown.getUltimateCooldown() <= configData.getDuration()) event.setDamage(event.getDamage() * (1-configData.getDamageNerfDuringPhantom()));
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


    /**
     * produces the passive number that is displayed in actionbar
     * @param playerAbilityState
     * @return
     */
    @Override
    public String getPassiveDisplay(PlayerAbilityState playerAbilityState) {

        return String.format("%.1f", playerAbilityState.autoDodgeHandler.getRemainingTime());
    }
}
