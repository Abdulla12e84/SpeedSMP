package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;

/**
 * Bulwark style's {@link AbstractConfigData}
 */
public class BulwarkConfigData extends AbstractConfigData {

    public BulwarkConfigData(int cooldown) {
        super(cooldown);
    }

    @Override
    public Sounds getUltimateSound() { return Sounds.BULWARK_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.BULWARK_ULTIMATE; }

    private double sneakingResistance = 0.2,  sneakingSlownessPercentage = 0.2 ,sneakingSlownessIncrementPercentage = 0.2, knockbackResistance = 1, downforce = -2;
    private int sneakingSlownessBaseTime = 10, sneakingSlownessIncrementTime = 5, duration = 200, absorption = 5;



    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config, SpeedSMP plugin) {
        super.load(config, plugin);


        sneakingResistance = Math.clamp(config.getDouble("sneaking-resistance", sneakingResistance),0.05,0.4);
        sneakingSlownessBaseTime = Math.clamp(config.getInt("sneaking-slowness-base-time", sneakingSlownessBaseTime),1,40);
        sneakingSlownessIncrementTime = Math.clamp(config.getInt("sneaking-slowness-increment-time", sneakingSlownessIncrementTime),1,40);
        sneakingSlownessPercentage = Math.clamp(config.getDouble("sneaking-slowness-percentage", sneakingSlownessPercentage),0,0.49);
        sneakingSlownessIncrementPercentage = Math.clamp(config.getDouble("sneaking-slowness-increment-percentage", sneakingSlownessIncrementPercentage),0,0.49);
        duration = Math.clamp(config.getInt("duration", duration), 20, 600 );
        absorption = Math.clamp(config.getInt("absorption", absorption), 1, 10);
        knockbackResistance = Math.clamp(config.getDouble("knockback-resistance", knockbackResistance), 0, 1);
        downforce = Math.clamp(config.getDouble("downforce", downforce), -3, -0.1);



    }

    public double getSneakingResistance() {
        return sneakingResistance;
    }

    public double getSneakingSlownessPercentage() {
        return sneakingSlownessPercentage;
    }

    public int getSneakingSlownessBaseTime() {
        return sneakingSlownessBaseTime;
    }

    public int getSneakingSlownessIncrementTime() {
        return sneakingSlownessIncrementTime;
    }

    public double getSneakingSlownessIncrementPercentage() {
        return sneakingSlownessIncrementPercentage;
    }

    public int getDuration() {
        return duration;
    }

    public int getAbsorption() {
        return absorption;
    }

    public double getKnockbackResistance() {
        return knockbackResistance;
    }
    public double getDownforce() {
        return downforce;
    }



}
