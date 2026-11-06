package me.Ic0nic.speedSMP.enums.configData;


import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;

/***
 * This class will have all configurable variables for style enums
 */
public abstract class AbstractConfigData {
    private int cooldown;

    public AbstractConfigData(int cooldown) {
        this.cooldown = cooldown;
    }


    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    public void load(ConfigurationSection config) {
        cooldown = config.getInt("cooldown", 1200);
    }

    public abstract Sounds getUltimateSound();
    public abstract Messages getUltimateMessage();
    public int getCooldown() {return cooldown;}
}
