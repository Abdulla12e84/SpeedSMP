package me.Ic0nic.speedSMP.enums.configData;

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


    private int range = 15;

    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config) {
        super.load(config);


        range = Math.clamp(config.getInt("range", range), 5, 30);

    }

    public int getRange() { return range; }
}
