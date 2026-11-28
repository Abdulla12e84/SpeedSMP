package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.SpeedSMP;
import org.bukkit.configuration.ConfigurationSection;

import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;

/**
 * Storm Style's {@link AbstractConfigData}
 */
public class StormConfigData extends AbstractConfigData {

    public StormConfigData(int cooldown) {
        super(cooldown);
    }


    @Override
    public Sounds getUltimateSound() { return Sounds.STORM_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.STORM_ULTIMATE; }

    public int slowDuration = 60;
    public double range = 15 , damage = 0.25, chainedDamage = 0.15, slowAmplifier = -0.05;

    /**
     * This method is called when config.yml is loaded/reloaded, and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config, SpeedSMP plugin) {
        super.load(config, plugin);


        range = Math.clamp(config.getDouble("range", range), 5, 25);
        damage = Math.clamp(config.getDouble("damage", damage), 0.05, 0.5);
        chainedDamage = Math.clamp(config.getDouble("chained-damage", chainedDamage), 0.05, 0.5);
        slowDuration = Math.clamp(config.getInt("slow-duration", slowDuration), 20, 200);
        slowAmplifier = Math.clamp(config.getDouble("slow-amplifier", slowAmplifier), -0.1, -0.01);





    }


    public double getRange() { return range; }
    public double getDamage() { return damage; }
    public double getChainedDamage() { return chainedDamage; }
    public int getSlowDuration() { return slowDuration; }
    public double getSlowAmplifier() { return slowAmplifier; }
}
