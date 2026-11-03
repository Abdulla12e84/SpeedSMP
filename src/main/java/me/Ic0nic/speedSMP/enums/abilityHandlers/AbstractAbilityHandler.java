package me.Ic0nic.speedSMP.enums.abilityHandlers;

import me.Ic0nic.speedSMP.SpeedSMP;
import me.Ic0nic.speedSMP.enums.Style;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;


/***
 * This class will have all behavioral methods for style enums
 */
public abstract class AbstractAbilityHandler {

    public Style style;

    public void start(Style style) { this.style = style; }

    public abstract boolean ultimateAbility(Player player, SpeedSMP plugin);
    public abstract void applyPassive(Player player, EntityDamageByEntityEvent event, SpeedSMP plugin);
}
