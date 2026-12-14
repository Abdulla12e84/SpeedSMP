package me.Ic0nic.speedSMP.enums.abilityHandlers;

import com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.BulwarkConfigData;
import org.bukkit.Bukkit;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;


public class BulwarkAbilityHandler extends AbstractAbilityHandler {

    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        BulwarkConfigData configData = (BulwarkConfigData) Style.BULWARK.configData;

        playerAbilityState.player.setVelocity(playerAbilityState.player.getVelocity().setY(configData.getDownforce()));
        playerAbilityState.player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION,  configData.getDuration(), configData.getAbsorption() - 1 ,false, false));


        return true;
    }


    /**
     * applies resistance and slowness if the player is sneaking
     * @param playerAbilityState The victim
     * @param event The damage event
     */
    @Override
    public void onAttemptsAttacked(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        if (!playerAbilityState.player.isSneaking()) return;
        BulwarkConfigData configData = (BulwarkConfigData) Style.BULWARK.configData;

        double finalDamage = event.getFinalDamage();

        event.setDamage(event.getDamage() * (1-configData.getSneakingResistance()));

        int duration = configData.getSneakingSlownessBaseTime();
        double slownessPercentage = configData.getSneakingSlownessPercentage();
        duration += configData.getSneakingSlownessIncrementTime() * ((int)Math.round(finalDamage));
        slownessPercentage += configData.getSneakingSlownessIncrementPercentage() * (finalDamage/20);

        //playerAbilityState.player.sendMessage("slowing you by " + slownessPercentage + " for " + duration);
        playerAbilityState.bulwarkTankSlownessHandler.addSlowness(-slownessPercentage, duration);


    }


    /**
     * Cancels knockback if player is within ability duration
     * @param playerAbilityState Victim
     * @param event knockback event
     */
    public void onAttemptsKnockbacked(PlayerAbilityState playerAbilityState, EntityKnockbackByEntityEvent event) {
        BulwarkConfigData configData = (BulwarkConfigData) Style.BULWARK.configData;
        if (playerAbilityState.cooldown.getUltimateCooldownStart() + configData.getDuration() < Bukkit.getCurrentTick()) return;

        event.setKnockback(event.getKnockback().multiply(1-configData.getKnockbackResistance()));


    }


    /**
     * produces the passive number that is displayed in actionbar
     * @param playerAbilityState
     * @return
     */
    @Override
    public String getPassiveDisplay(PlayerAbilityState playerAbilityState) {

        return String.format("%.1f", Math.max(playerAbilityState.bulwarkTankSlownessHandler.getDuration(),0));
    }

}
