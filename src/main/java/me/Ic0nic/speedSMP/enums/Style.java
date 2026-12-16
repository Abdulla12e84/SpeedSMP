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
        String[] g = defaultGradient(name());
        configData.setDefaultNames(
                g == null ? displayName : "<gradient:#" + g[0] + ":#" + g[1] + ">" + displayName + "</gradient>",
                displayName);
    }
    public final AbstractAbilityHandler abilityHandler;
    public final AbstractConfigData configData;
    public final boolean sendAutomaticAbilityMessage;
    public final String displayName;

    private static String[] defaultGradient(String styleName) {
        return switch (styleName) {
            case "STORM" -> new String[]{"1065C4", "25A0B1"};
            case "PHANTOM" -> new String[]{"616e90", "3c455c"};
            case "EMBER" -> new String[]{"d7af36", "93751d"};
            case "CHRONO" -> new String[]{"4DB083", "278258"};
            case "BULWARK" -> new String[]{"AB6F26", "7D5525"};
            case "CONFUSER" -> new String[]{"CC49CC", "E35DE3"};
            case "SLIME" -> new String[]{"B6F500", "3DDC84"};
            case "TRICKSTER" -> new String[]{"7C3AED", "F472B6"};
            case "LEAPER" -> new String[]{"FDE047", "FFF3B0"};
            default -> null;
        };
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColoredName() {
        return configData.getName();
    }

    public String getUncoloredName() {
        return configData.getUncoloredName();
    }


    public boolean isEnabled() {
        return this.configData.getEnabled();
    }

}
