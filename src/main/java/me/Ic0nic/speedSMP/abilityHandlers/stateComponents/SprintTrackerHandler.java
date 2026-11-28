package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.EmberConfigData;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.atomic.AtomicInteger;


/**
 * sprint tracker used for Ember's bonus damage passive
 */
public class SprintTrackerHandler {
    private final PlayerAbilityState playerAbilityState;

    public  SprintTrackerHandler(PlayerAbilityState playerAbilityState) {
        this.playerAbilityState = playerAbilityState;
    }

    private AtomicInteger lastSprinted ;
    private BukkitTask chargeTask ;
    private BukkitTask gracePeriodTask;

    int lastDetectedCharge = 0;



    /**
     * starts tracking when the player starts sprinting
     */
    public void sprintStarted() {

        if (playerAbilityState.getStyle() != Style.EMBER) return;

        if (gracePeriodTask != null) {
            gracePeriodTask.cancel();
            gracePeriodTask = null;
        }

        if (lastSprinted == null) {
            lastSprinted = new AtomicInteger(Bukkit.getCurrentTick());
        }

        if (chargeTask != null)
            chargeTask.cancel();
        chargeTask = Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, () -> {
            int currentDetectedCharge = (int) this.getSprintBonusDamage();
            if (currentDetectedCharge != lastDetectedCharge) {
                playerAbilityState.plugin.actionBarListener.refreshActionBar(playerAbilityState);
            }
            lastDetectedCharge = currentDetectedCharge;

        }, 0L, 1L);
    }

    /**
     * stops the counter for when the player stops sprinting
     */
    public void sprintEnded() {

        if (playerAbilityState.getStyle() != Style.EMBER) return;

        if (gracePeriodTask != null) gracePeriodTask.cancel();

        gracePeriodTask = Bukkit.getScheduler().runTaskLater(playerAbilityState.plugin, () -> {

            if (!playerAbilityState.player.isSprinting()) {
                lastSprinted = null;
                if (chargeTask != null) {
                    chargeTask.cancel();
                    chargeTask = null;
                }
            }
        }, 20L);
    }

    /**
     * resets counter for player sprinting
     */
    public void resetSprint() {
        lastSprinted = null;

        if (chargeTask != null) {
            chargeTask.cancel();
            chargeTask = null;
        }

        if (gracePeriodTask != null) {
            gracePeriodTask.cancel();
            gracePeriodTask = null;
        }
    }

    /**
     * calculates the damage bonus from sprinting and retrieves it
     * @return Damage bonus from ember's passive ability
     */
    public double getSprintBonusDamage() {
        if (lastSprinted == null)
            return 0;
        EmberConfigData configData = (EmberConfigData) Style.EMBER.configData;
        double rate = configData.getPassiveRate();
        if (playerAbilityState.emberDataHandler.isAbilityActive())
            rate = configData.getAbilityPassiveRate();



        rate *= 0.1 / (playerAbilityState.plugin.configManager.speedPerLevel() * playerAbilityState.getSpeed());

        double charge = (Bukkit.getCurrentTick() - lastSprinted.get()) / rate;
        return Math.min(charge, playerAbilityState.emberDataHandler.isAbilityActive() ? configData.getAbilityChargeLimit() : configData.getChargeLimit());
    }

    /**
     * cancels player sprint
     */
    public void removeHitCount() {
        lastSprinted=null;
    }


}
