package me.Ic0nic.speedSMP.enums.configData;


import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.ConfigurationSection;

/**
 * This class will have all configurable variables for style enums
 */
public abstract class AbstractConfigData {
    private int cooldown;
    private boolean enabled = true;
    private String name = "";
    private String uncoloredName = "";

    public AbstractConfigData(int cooldown) {
        this.cooldown = cooldown;
    }


    /**
     * This method is called when config.yml is loaded/reloaded, and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    public void load(ConfigurationSection config) {
        name = config.getString("name", name);
        uncoloredName = config.getString("uncolored_name", "");
        if (uncoloredName.isBlank()) {
            // fall back to the colored name with all MiniMessage tags removed
            uncoloredName = MiniMessage.miniMessage().stripTags(name);
        }

        cooldown = Math.clamp(config.getInt("cooldown", 1200), 100, 6000);

        String enable = config.getString("enabled", "true");

        switch(enable.trim().toLowerCase()) {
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

    /** Sets the names used when config.yml doesn't define them */
    public void setDefaultNames(String name, String uncoloredName) {
        this.name = name;
        this.uncoloredName = uncoloredName;
    }
    public String getName() {return name;}
    public String getUncoloredName() {return uncoloredName;}
    public boolean getEnabled() {return enabled;}

    /**
     * determines if certain dependencies are met for a style to function properly such as depended plugins and correct versions
     * @return availability of the style
     */
    protected boolean isAvailable(SpeedSMP plugin) {return true;}
}
