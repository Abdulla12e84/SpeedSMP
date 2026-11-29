package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;


/**
 * Ember Style's {@link AbstractConfigData}
 */
public class EmberConfigData extends AbstractConfigData{

    public EmberConfigData(int cooldown) {
        super(cooldown);
    }

    @Override
    public Sounds getUltimateSound() { return Sounds.EMBER_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.EMBER_ULTIMATE; }

    public double speedBuff = 0.1, growthRate = 0.8;
    public int duration = 160, chargeLimit = 5, abilityChargeLimit = 10, passiveRate = 20, abilityPassiveRate = 17, detonateDelay = 60;
    public boolean causeFire = true;

    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config, SpeedSMP plugin) {
        super.load(config, plugin);

        speedBuff = Math.clamp(config.getDouble("speed-buff", speedBuff), 0, 0.5);
        growthRate = Math.clamp(config.getDouble("growth-rate", growthRate), 0.3, 1);
        duration = Math.clamp(config.getInt("duration", duration), 20, 600);
        chargeLimit = Math.clamp(config.getInt("charge-limit", chargeLimit), 2, 30);
        abilityChargeLimit = Math.clamp(config.getInt("ability-charge-limit", abilityChargeLimit), 5, 60);
        passiveRate = Math.clamp(config.getInt("passive-rate", passiveRate), 1, 50);
        abilityPassiveRate = Math.clamp(config.getInt("ability-passive-rate", abilityPassiveRate), 1, 50);
        detonateDelay = Math.clamp(config.getInt("detonate-delay", detonateDelay), 1, 200);
        causeFire = config.getBoolean("cause-fire", causeFire);


    }

    public double getSpeedBuff() { return speedBuff; }
    public double getGrowthRate() { return growthRate; }
    public int getDuration() { return duration; }
    public int getChargeLimit() { return chargeLimit; }
    public int getAbilityChargeLimit() { return abilityChargeLimit; }
    public int getPassiveRate() { return passiveRate; }
    public int getAbilityPassiveRate() { return abilityPassiveRate; }
    public int getDetonateDelay() { return detonateDelay; }
    public boolean getCauseFire() { return causeFire; }
    
}
