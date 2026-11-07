package me.Ic0nic.speedSMP.enums;

import me.Ic0nic.speedSMP.enums.abilityHandlers.*;
import me.Ic0nic.speedSMP.enums.configData.*;

public enum Style {
    STORM( new StormAbilityHandler(), new StormConfigData(1200)),
    PHANTOM(new PhantomAbilityHandler(), new PhantomConfigData(1200)),
    EMBER( new EmberAbilityHandler(), new EmberConfigData(1200)),
    CHRONO(new ChronoAbilityHandler(), new ChronoConfigData(1200)),
    BULWARK(new BulwarkAbilityHandler(), new BulwarkConfigData(1200)),
    CONFUSER(new ConfuserAbilityHandler(), new ConfuserConfigData(1200)),;

    Style( AbstractAbilityHandler abilityHandler, AbstractConfigData configData) {  this.abilityHandler = abilityHandler; this.configData = configData; }
    public final AbstractAbilityHandler abilityHandler;
    public final AbstractConfigData configData;


}
