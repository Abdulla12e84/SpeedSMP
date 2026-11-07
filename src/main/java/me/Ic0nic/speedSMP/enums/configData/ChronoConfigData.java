package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;


/**
 * Chrono Style's {@link AbstractConfigData}
 */
public class ChronoConfigData extends AbstractConfigData {



    private int enderPearlNewCooldown=10, windChargeNewCooldown=5, timeUntillTeleportBack=60;
    private double attackSpeedBuff = 0.1, miningSpeedbuff = 0.2;

    public ChronoConfigData(int cooldown) {
        super(cooldown);
    }

    @Override
    public Sounds getUltimateSound() { return Sounds.CHRONO_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.CHRONO_ULTIMATE; }


    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config) {
        super.load(config);


        enderPearlNewCooldown = Math.clamp(config.getInt("ender-pearl-new-cooldown", enderPearlNewCooldown),1,20);
        windChargeNewCooldown = Math.clamp(config.getInt("wind-charge-new-cooldown", windChargeNewCooldown),1,10);
        timeUntillTeleportBack = Math.clamp(config.getInt("time-until-teleport-back", timeUntillTeleportBack),1,1200);
        attackSpeedBuff = Math.clamp(config.getDouble("attack-speed-buff", attackSpeedBuff),0,1);
        miningSpeedbuff = Math.clamp(config.getDouble("mining-speed-buff", miningSpeedbuff),0,1);
    }


    public int getEnderPearlNewCooldown() {
        return enderPearlNewCooldown;
    }

    public int getWindChargeNewCooldown() {
        return windChargeNewCooldown;
    }
    public int getTimeUntillTeleportBack() {
        return timeUntillTeleportBack;
    }

    public double getAttackSpeedBuff() {
        return attackSpeedBuff;
    }

    public double getMiningSpeedbuff() {
        return miningSpeedbuff;
    }


}
