package me.Ic0nic.speedSMP.enums.configData;

import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;


/**
 * Ember Style's {@link AbstractConfigData}
 */
public class EmberConfigData extends AbstractConfigData{

    public EmberConfigData(int cooldown) {
        super(cooldown);
    }

    @Override
    public Sounds getUltimateSound() { return Sounds.EMBER_ULTIMATE; }
    @Override
    public Messages getUltimateMessage() { return Messages.EMBER_ULTIMATE; }
}
