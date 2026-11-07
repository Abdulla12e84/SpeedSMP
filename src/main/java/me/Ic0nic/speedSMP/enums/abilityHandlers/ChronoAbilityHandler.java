package me.Ic0nic.speedSMP.enums.abilityHandlers;


import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.ChronoConfigData;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.WindCharge;
import org.bukkit.event.entity.ProjectileLaunchEvent;

public class ChronoAbilityHandler extends AbstractAbilityHandler {

    private final NamespacedKey key = new NamespacedKey("speedsmp", "chrono");
    private final Particle.DustOptions dustOptions1 = new Particle.DustOptions(Color.fromRGB(39, 130, 88), 1.0f),dustOptions2 = new Particle.DustOptions(Color.fromRGB(77, 176, 131), 1.0f);

    /**
     * It saves the player location and teleports him to it 3 seconds later
     * @param playerAbilityState The playerAbilityState that activates the
     * @return If ability has been triggered successfully
     *
     * Notes : missing effects
     */
    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        ChronoConfigData configData = (ChronoConfigData) Style.CHRONO.configData;
        Location savedLocation = playerAbilityState.player.getLocation();
        Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin,() -> {
            if (savedLocation.getWorld() != playerAbilityState.player.getLocation().getWorld()) {
                playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.CHRONO_ULTIMATE_FAIL, null);
                return;
            }

            int[] particles = {20};
            Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, task -> {

                playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, playerAbilityState.player.getLocation().add(0,1,0), particles[0],0.5,0.5,0.5,dustOptions1) ;
                playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, playerAbilityState.player.getLocation().add(0,1,0), particles[0],0.5,0.5,0.5,dustOptions2) ;

                if (--particles[0] == 0) {
                    task.cancel();
                }
            }, 0L, 1L);


            playerAbilityState.plugin.soundsManager.playSound(playerAbilityState.player, Sounds.CHRONO_ULTIMATE_SUCCESS);




            playerAbilityState.player.teleport(savedLocation);

            playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.CHRONO_ULTIMATE_SUCCESS, null);
        }, configData.getTimeUntillTeleportBack());

        return true;
    }


    /**
     * Halves the cooldown of ender pearls and wind charges
     * @param playerAbilityState The thrower
     * @param event The Projectile event
     */
    @Override
    public void onAttemptsProjectileLaunch(PlayerAbilityState playerAbilityState, ProjectileLaunchEvent event) {
        ChronoConfigData configData = (ChronoConfigData) Style.CHRONO.configData;
        Material projectileMaterial;
        int ticks;

        if (event.getEntity() instanceof EnderPearl) {
            projectileMaterial = Material.ENDER_PEARL;
            ticks = configData.getEnderPearlNewCooldown();
        } else if (event.getEntity() instanceof WindCharge) {
            projectileMaterial = Material.WIND_CHARGE;
            ticks = configData.getWindChargeNewCooldown();
        } else return;


        Bukkit.getScheduler().runTask(playerAbilityState.plugin, () -> {
            playerAbilityState.player.setCooldown(projectileMaterial, ticks);
        });

    }


    /**
     * Increases attack speed by 10% and mining speed by 20%
     * @param playerAbilityState player's abilityState
     */
    @Override
    public void onStyleEquip(PlayerAbilityState playerAbilityState) {
        onStyleUnequip(playerAbilityState);
        ChronoConfigData configData = (ChronoConfigData) Style.CHRONO.configData;

        AttributeInstance attackSpeedAttr = playerAbilityState.player.getAttribute(Attribute.ATTACK_SPEED), miningSpeedAttr = playerAbilityState.player.getAttribute(Attribute.BLOCK_BREAK_SPEED);

        if (attackSpeedAttr == null || miningSpeedAttr == null) return;

        attackSpeedAttr.addModifier(new AttributeModifier(key, configData.getAttackSpeedBuff(), AttributeModifier.Operation.ADD_SCALAR));
        miningSpeedAttr.addModifier(new AttributeModifier(key, configData.getMiningSpeedbuff(), AttributeModifier.Operation.ADD_SCALAR));
    }

    /**
     * Removes all modifiers
     * @param playerAbilityState player's abilityState
     */
    public void onStyleUnequip(PlayerAbilityState playerAbilityState) {
        AttributeInstance attackSpeedAttr = playerAbilityState.player.getAttribute(Attribute.ATTACK_SPEED), miningSpeedAttr = playerAbilityState.player.getAttribute(Attribute.BLOCK_BREAK_SPEED);

        if (attackSpeedAttr == null || miningSpeedAttr == null) return;


        attackSpeedAttr.removeModifier(key);
        miningSpeedAttr.removeModifier(key);

    }

}
