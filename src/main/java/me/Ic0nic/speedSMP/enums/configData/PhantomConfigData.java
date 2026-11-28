package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;


/**
 * Phantom Style's {@link AbstractConfigData}
 */
public class PhantomConfigData extends  AbstractConfigData {

    public PhantomConfigData(int cooldown) {
        super(cooldown);
    }

    @Override
    public Sounds getUltimateSound() { return Sounds.PHANTOM_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.PHANTOM_ULTIMATE; }

    private int duration = 200, glowDuration = 60, legacyGlowDuration = 200, pingInterval = 60, passiveDuration = 100, passiveHitsNeeded = 3;
    private double damageNerfDuringPhantom = 0.5;


    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config, SpeedSMP plugin) {
        super.load(config, plugin);


        duration = Math.clamp(config.getInt("duration", duration), 40, 400);
        glowDuration = Math.clamp(config.getInt("glow-duration", glowDuration), 12, 120);
        legacyGlowDuration = Math.clamp(config.getInt("legacy-glow-duration", legacyGlowDuration), 40,400);
        pingInterval = Math.clamp(config.getInt("ping-interval", pingInterval), 20, 100);
        passiveDuration = Math.clamp(config.getInt("passive-duration", passiveDuration), 20, 400);
        passiveHitsNeeded = Math.clamp(config.getInt("passive-hits-needed", passiveHitsNeeded), 2, 10);
        damageNerfDuringPhantom = Math.clamp(config.getDouble("damage-nerf-during-phantom", damageNerfDuringPhantom), 0.1, 0.9);    

    }

    public int getDuration() { return duration; }
    public int getGlowDuration() { return glowDuration; }
    public int getLegacyGlowDuration() { return legacyGlowDuration; }
    public int getPingInterval() { return pingInterval; }
    public int getPassiveDuration() { return passiveDuration; }
    public int getPassiveHitsNeeded() { return passiveHitsNeeded; }
    public double getDamageNerfDuringPhantom() { return damageNerfDuringPhantom; }

}
