package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;


/**
 * Confuser Style's {@link AbstractConfigData}
 */
public class ConfuserConfigData extends AbstractConfigData {

    public ConfuserConfigData(int cooldown) {
        super(cooldown);
    }

    @Override
    public Sounds getUltimateSound() { return Sounds.CHRONO_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.CHRONO_ULTIMATE; }
}
