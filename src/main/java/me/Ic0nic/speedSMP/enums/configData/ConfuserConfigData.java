package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import org.bukkit.configuration.ConfigurationSection;
import org.checkerframework.checker.units.qual.Speed;


/**
 * Confuser Style's {@link AbstractConfigData}
 */
public class ConfuserConfigData extends AbstractConfigData {

    private boolean requiresSight = true;
    private double range, airDragReduction, verticalKnockbackBoost;

    public ConfuserConfigData(int cooldown) {
        super(cooldown);
    }


    /**
     * This method is called when config.yml is loaded/reloaded and it would load all values into this object
     * @param config The configuration section to be used for loading
     */
    @Override
    public void load(ConfigurationSection config) {
        super.load(config);

        // NOTE FORGOT TO APPLY CAPS
        requiresSight = config.getBoolean("requires-sight", requiresSight);
        range = Math.clamp(config.getDouble("range", range),1,100);
        airDragReduction = Math.clamp(config.getDouble("air-drag-reduction", airDragReduction),-1,0);
        verticalKnockbackBoost = Math.clamp(config.getDouble("vertical-knockback-boost", verticalKnockbackBoost),0,1);

    }

    @Override
    public Sounds getUltimateSound() { return Sounds.CONFUSER_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.CONFUSER_ULTIMATE; }


    public boolean requiresSight() { return requiresSight; }
    public double getRange() { return range; }
    public double getAirDragReduction() { return airDragReduction; }
    public double getVerticalKnockbackBoost() { return verticalKnockbackBoost; }


    /**
     * determines if certain dependencies are met for a style to function properly such as depended plugins and correct versions
     * @return availability of the style
     */
    @Override
    protected boolean isAvailable(SpeedSMP plugin) {
        boolean avail = plugin.versionManager.is26_2();
        if (!avail) {
            plugin.getLogger().warning("Confuser Style is unavailable because version is below 26.2");
        }
        return avail;
    }
}
