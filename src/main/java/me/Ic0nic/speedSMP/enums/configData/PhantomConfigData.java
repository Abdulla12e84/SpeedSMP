package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;


/**
 * Phantom Style's {@link AbstractConfigData}
 */
public class PhantomConfigData extends  AbstractConfigData {

    public PhantomConfigData(int cooldown) {
        super(cooldown);
    }

    @Override
    public Sounds getUltimateSound() { return Sounds.PHANTOM_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.PHANTOM_ULTIMATE; }
}
