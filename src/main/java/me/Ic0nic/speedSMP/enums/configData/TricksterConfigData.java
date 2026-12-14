package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;

public class TricksterConfigData extends AbstractConfigData {

    public TricksterConfigData(int cooldown) {
        super(cooldown);
    }

    @Override
    public Sounds getUltimateSound() { return Sounds.TRICKSTER_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.TRICKSTER_ULTIMATE; }


    private int range = 15, duration = 200, fullShuffleDurationRequired = 80;
    private double fullShuffleRadius = 3;

    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config) {
        super.load(config);


        range = Math.clamp(config.getInt("range", range), 5, 30);
        duration = Math.clamp(config.getInt("duration", duration), 20, 600);
        fullShuffleDurationRequired = Math.clamp(config.getInt("full-shuffle-duration-required", fullShuffleDurationRequired), 20, 300);
        fullShuffleRadius = Math.clamp(config.getDouble("full-shuffle-radius", fullShuffleRadius),1, 7);

    }

    public int getRange() { return range; }

    public int getDuration() { return duration; }
    public double getFullShuffleRadius() { return fullShuffleRadius; }
    public int getFullShuffleDurationRequired() { return fullShuffleDurationRequired; }

    /**
     * determines if certain dependencies are met for a style to function properly such as depended plugins and correct versions
     * @return availability of the style
     */
    @Override
    protected boolean isAvailable(SpeedSMP plugin) {
        boolean avail = plugin.packetManager.isAvailable();
        if (!avail) {
            plugin.getLogger().warning("Trickster Style is unavailable because packetevents is missing");
        }
        return avail;
    }
}
