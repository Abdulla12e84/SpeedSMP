package me.Ic0nic.speedSMP.enums.abilityHandlers;


import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.LeaperConfigData;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;

public class LeaperAbilityHandler extends AbstractAbilityHandler {

    private final NamespacedKey key = new NamespacedKey("speedsmp", "leaper");
    private final Particle.DustOptions dustOptions1 = new Particle.DustOptions(Color.fromRGB(255, 243, 176), 1.0f),dustOptions2 = new Particle.DustOptions(Color.fromRGB(173, 162, 109), 1.0f);


    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        LeaperConfigData configData = (LeaperConfigData) Style.LEAPER.configData;
        playerAbilityState.player.setVelocity(playerAbilityState.player.getEyeLocation().getDirection().multiply(configData.getLaunchPower()));
        int[] timer = {40};
        Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, task -> {
            if (timer[0]-- == 0) task.cancel();
            Location effectsLoc = playerAbilityState.player.getLocation();

            playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, effectsLoc, 5,0.2,0.2,0.2,dustOptions1) ;
            playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, effectsLoc, 5,0.2,0.2,0.2,dustOptions2) ;
        }, 0L, 1L);

        return true;
    }


    /**
     * Adds modifiers for step height and safe fall
     *
     * @param playerAbilityState player's abilityState
     */
    public void onStyleEquip(PlayerAbilityState playerAbilityState) {
        onStyleUnequip(playerAbilityState);
        LeaperConfigData configData = (LeaperConfigData) Style.LEAPER.configData;
        AttributeInstance attribute = playerAbilityState.player.getAttribute(Attribute.STEP_HEIGHT);

        if (attribute != null) {
            attribute.addModifier(new AttributeModifier(key, configData.getStepHeightIncrease(), AttributeModifier.Operation.ADD_NUMBER));
        }

        attribute = playerAbilityState.player.getAttribute(Attribute.SAFE_FALL_DISTANCE);

        if (attribute != null) {
            attribute.addModifier(new AttributeModifier(key, configData.getSafeFallIncrease(), AttributeModifier.Operation.ADD_NUMBER));
        }

    }

    /**
     * removes modifiers for step height and safe fall
     * @param playerAbilityState player's abilityState
     */
    public void onStyleUnequip(PlayerAbilityState playerAbilityState) {
        AttributeInstance attribute = playerAbilityState.player.getAttribute(Attribute.STEP_HEIGHT);

        if (attribute != null) {
            attribute.removeModifier(key);
        }

        attribute = playerAbilityState.player.getAttribute(Attribute.SAFE_FALL_DISTANCE);

        if (attribute != null) {
            attribute.removeModifier(key);
        }

    }

}
