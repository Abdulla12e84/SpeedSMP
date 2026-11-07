package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;

/**
 * Storm Style's {@link AbstractConfigData}
 */
public class StormConfigData extends AbstractConfigData {

    public StormConfigData(int cooldown) {
        super(cooldown);
    }

    @Override
    public Sounds getUltimateSound() { return Sounds.STORM_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.STORM_ULTIMATE; }
}
