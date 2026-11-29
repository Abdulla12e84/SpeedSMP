package me.Ic0nic.speedSMP.enums;

import me.Ic0nic.speedSMP.enums.abilityHandlers.*;
import me.Ic0nic.speedSMP.enums.configData.*;

public enum Style {
    STORM( new StormAbilityHandler(), new StormConfigData(1200), true),
    PHANTOM(new PhantomAbilityHandler(), new PhantomConfigData(1200), true),
    EMBER( new EmberAbilityHandler(), new EmberConfigData(1200), true),
    CHRONO(new ChronoAbilityHandler(), new ChronoConfigData(1200), true),
    BULWARK(new BulwarkAbilityHandler(), new BulwarkConfigData(1200), true),
    CONFUSER(new ConfuserAbilityHandler(), new ConfuserConfigData(1200), true),
    SLIME(new SlimeAbilityHandler(), new SlimeConfigData(1200), true),
    TRICKSTER(new TricksterAbilityHandler(), new TricksterConfigData(1200), false),
    LEAPER(new LeaperAbilityHandler(), new LeaperConfigData(1200), true);

    Style( AbstractAbilityHandler abilityHandler, AbstractConfigData configData, boolean sendAutomaticAbilityMessage) {
        this.abilityHandler = abilityHandler;
        this.configData = configData;
        this.sendAutomaticAbilityMessage = sendAutomaticAbilityMessage;
        this.displayName = name().charAt(0) + name().substring(1).toLowerCase();
    }
    public final AbstractAbilityHandler abilityHandler;
    public final AbstractConfigData configData;
    public final boolean sendAutomaticAbilityMessage;
    public final String displayName;

    public String getDisplayName() {
        return displayName;
    }


    public boolean isEnabled() {
        return this.configData.getEnabled();
    }

}
