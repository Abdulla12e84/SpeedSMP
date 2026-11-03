package me.Ic0nic.speedSMP.enums.configData;


import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;

/***
 * This class will have all configurable variables for style enums
 */
public abstract class AbstractConfigData {
    private int cooldown;

    public AbstractConfigData(int cooldown) {
        this.cooldown = cooldown;
    }


    public abstract Sounds getUltimateSound();
    public abstract Messages getUltimateMessage();
    public int getCooldown() {return cooldown;}
}
