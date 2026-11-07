package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;

/**
 * Bulwark style's {@link AbstractConfigData}
 */
public class BulwarkConfigData extends AbstractConfigData {

    public BulwarkConfigData(int cooldown) {
        super(cooldown);
    }

    @Override
    public Sounds getUltimateSound() { return Sounds.CHRONO_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.CHRONO_ULTIMATE; }
}
