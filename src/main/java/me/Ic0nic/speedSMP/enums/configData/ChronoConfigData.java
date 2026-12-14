package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;


/**
 * Chrono Style's {@link AbstractConfigData}
 */
public class ChronoConfigData extends AbstractConfigData {



    private int enderPearlNewCooldown=10, windChargeNewCooldown=5, duration = 220;
    private double attackSpeedBuff = 0.1, miningSpeedBuff = 0.2, range = 12, slowedTicks = 10;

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


        enderPearlNewCooldown   = Math.clamp(config.getInt("ender-pearl-new-cooldown", enderPearlNewCooldown),1,20);
        windChargeNewCooldown   = Math.clamp(config.getInt("wind-charge-new-cooldown", windChargeNewCooldown),1,10);
        attackSpeedBuff         = Math.clamp(config.getDouble("attack-speed-buff", attackSpeedBuff),0,1);
        miningSpeedBuff         = Math.clamp(config.getDouble("mining-speed-buff", miningSpeedBuff),0,1);

        duration                = Math.clamp(config.getInt("duration", duration), 40, 1200);
        range                   = Math.clamp(config.getDouble("range", range), 5, 25);
        slowedTicks             = Math.clamp(config.getDouble("slowed-ticks", slowedTicks), 1, 19);


    }


    public int getEnderPearlNewCooldown() {
        return enderPearlNewCooldown;
    }

    public int getWindChargeNewCooldown() {
        return windChargeNewCooldown;
    }

    public double getAttackSpeedBuff() {
        return attackSpeedBuff;
    }

    public double getMiningSpeedBuff() {
        return miningSpeedBuff;
    }

    public int getDuration() {return duration;}
    public double getRange() {return range;}
    public double getSlowedTicks() {return slowedTicks;}


    /**
     * determines if certain dependencies are met for a style to function properly such as depended plugins and correct versions
     * @return availability of the style
     */
    @Override
    protected boolean isAvailable(SpeedSMP plugin) {
        boolean avail = plugin.packetManager.isAvailable();
        if (!avail) {
            plugin.getLogger().warning("Chrono Style is unavailable because packetevents is missing");
        }
        return avail;
    }


}
