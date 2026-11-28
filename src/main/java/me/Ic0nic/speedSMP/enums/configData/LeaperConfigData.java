package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;

public class LeaperConfigData extends AbstractConfigData {

    public LeaperConfigData(int cooldown) {
        super(cooldown);
    }

    private double stepHeightIncrease = 0.5, safeFallIncrease = 3, launchPower = 2;

    @Override
    public Sounds getUltimateSound() { return Sounds.LEAPER_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.LEAPER_ULTIMATE; }


    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config, SpeedSMP plugin) {
        super.load(config, plugin);

        stepHeightIncrease = Math.clamp(config.getDouble("step-height-increase", stepHeightIncrease), 0.5, 1.5);
        safeFallIncrease = Math.clamp(config.getDouble("safe-fall-increase",safeFallIncrease), 1, 100);
        launchPower =  Math.clamp(config.getDouble("launch-power", launchPower), 0.2, 20);
    }

    public double getStepHeightIncrease() { return stepHeightIncrease; }
    public double getSafeFallIncrease() { return safeFallIncrease; }
    public double getLaunchPower() { return launchPower; }
}
