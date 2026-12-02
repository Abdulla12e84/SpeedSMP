package me.Ic0nic.speedSMP.enums.configData;


import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;

/**
 * This class will have all configurable variables for style enums
 */
public abstract class AbstractConfigData {
    private int cooldown;
    private boolean enabled = true;

    public AbstractConfigData(int cooldown) {
        this.cooldown = cooldown;
    }


    /**
     * This method is called when config.yml is loaded/reloaded, and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    public void load(ConfigurationSection config) {
        cooldown = Math.clamp(config.getInt("cooldown", 1200), 100, 6000);

        String enable = config.getString("enabled", "true");

        switch(enable.trim().toLowerCase()) {
            case "true":
                enabled = isAvailable(SpeedSMP.getInstance());


                break;
            case "false":
                enabled = false;
                break;
            case "force":
                enabled = true;
                break;
            default:
                enabled = isAvailable(SpeedSMP.getInstance());
                break;

        }

    }

    public abstract Sounds getUltimateSound();
    public abstract Messages getUltimateMessage();
    public int getCooldown() {return cooldown;}
    public boolean getEnabled() {return enabled;}

    /**
     * determines if certain dependencies are met for a style to function properly such as depended plugins and correct versions
     * @return availability of the style
     */
    protected boolean isAvailable(SpeedSMP plugin) {return true;}
}
