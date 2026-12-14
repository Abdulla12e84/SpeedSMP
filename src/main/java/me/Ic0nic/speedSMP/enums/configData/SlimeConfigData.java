package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;

public class SlimeConfigData extends AbstractConfigData {

    public SlimeConfigData(int cooldown) {
        super(cooldown);
    }


    private double scaleBase= 0.111, sneakingSpeed= 0.1, bouncinessBase = 0.5, consumeSeconds = 3f, scaleIncrease = 0.15, reachPerSlimeball = 0.1, resistancePerSlimeball = 0.05;
    private int slimeballCount = 3, slimeballDuration = 600, slimeballLimit = 4, duration = 400;

    @Override
    public Sounds getUltimateSound() { return Sounds.SLIME_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.SLIME_ULTIMATE; }

    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config) {
        super.load(config);

        scaleBase = Math.clamp(config.getDouble("scale-base", scaleBase),0.001,1);
        sneakingSpeed = Math.clamp(config.getDouble("sneaking-speed", sneakingSpeed),0.1,1);
        bouncinessBase = Math.clamp(config.getDouble("bounciness-base", bouncinessBase),0,1);

        consumeSeconds = Math.clamp(config.getDouble("consume-seconds", consumeSeconds),0.1,5);
        slimeballCount = Math.clamp(config.getInt("slimeball-count", slimeballCount), 1,8);
        slimeballDuration = Math.clamp(config.getInt("slimeball-duration", slimeballDuration),200,1200);
        scaleIncrease = Math.clamp(config.getDouble("scale-increase", scaleIncrease),0.1,1);
        slimeballLimit = Math.clamp(config.getInt("slimeball-limit", slimeballLimit),1,10);
        duration = Math.clamp(config.getInt("duration", duration),100,1200);

        reachPerSlimeball = Math.clamp(config.getDouble("reach-per-slimeball", reachPerSlimeball), 0.01,0.5);
        resistancePerSlimeball = Math.clamp(config.getDouble("resistance-per-slimeball", reachPerSlimeball), 0.01, 0.1);





    }

    public double getBouncinessBase() {
        return bouncinessBase;
    }

    public double getScaleBase() {
        return scaleBase;
    }

    public double getSneakingSpeed() {
        return sneakingSpeed;
    }

    public double getConsumeSeconds() {
        return  consumeSeconds;
    }

    public int getSlimeballCount() {
        return slimeballCount;
    }

    public int getSlimeballDuration() {
        return slimeballDuration;
    }

    public double getScaleIncrease() {
        return scaleIncrease;
    }

    public double getSlimeballLimit() {
        return slimeballLimit;
    }

    public int getDuration() {
        return duration;
    }

    public double getReachPerSlimeball() { return reachPerSlimeball;}

    public double getResistancePerSlimeball() { return resistancePerSlimeball; }

    /**
     * determines if certain dependencies are met for a style to function properly such as depended plugins and correct versions
     * @return availability of the style
     */
    @Override
    protected boolean isAvailable(SpeedSMP plugin) {
        boolean avail = plugin.versionManager.is26_2();
        if (!avail) {
            plugin.getLogger().warning("Slime Style is unavailable because version is below 26.2");
        }
        return avail;
    }
}
