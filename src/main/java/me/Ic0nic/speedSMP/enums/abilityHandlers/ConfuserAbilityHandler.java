package me.Ic0nic.speedSMP.enums.abilityHandlers;

import com.destroystokyo.paper.event.entity.EntityKnockbackByEntityEvent;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;

import me.Ic0nic.speedSMP.enums.configData.ConfuserConfigData;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public class ConfuserAbilityHandler extends AbstractAbilityHandler {
    private final NamespacedKey key = new NamespacedKey("speedsmp", "confuser");

    private final Particle.DustOptions dustOptions1 = new Particle.DustOptions(Color.fromRGB(97, 29, 97), 1.0f),dustOptions2 = new Particle.DustOptions(Color.fromRGB(204, 63, 204), 1.0f);

    /**
     * Swaps positions with the last attacked player if they're in range, have a line of sight
     * @param playerAbilityState The playerAbilityState that activates the
     * @return If ability has been triggered successfully
     *
     *
     * Notes : Missing Effects
     */
    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        ConfuserConfigData configData = (ConfuserConfigData) Style.CONFUSER.configData;

        if (playerAbilityState.lastAttackedPlayer ==null || !playerAbilityState.lastAttackedPlayer.isOnline()) {
            playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.CONFUSER_ULTIMATE_FAIL_PLAYER, null);
            return false;
        }

        Location targetedLoc = playerAbilityState.lastAttackedPlayer.getLocation();

        if (targetedLoc.getWorld() != playerAbilityState.player.getLocation().getWorld() || targetedLoc.distance(playerAbilityState.player.getLocation()) > configData.getRange()) {
            playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.CONFUSER_ULTIMATE_FAIL_RANGE, null);
            return false;
        }

        if (configData.requiresSight() && !playerAbilityState.player.hasLineOfSight(playerAbilityState.lastAttackedPlayer)) {
            playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.CONFUSER_ULTIMATE_FAIL_SIGHT, null);
            return false;
        }

        //playerAbilityState.plugin.soundsManager.playSound(playerAbilityState.player, Sounds.CONFUSER_ULTIMATE);
        playerAbilityState.plugin.soundsManager.playSound(playerAbilityState.lastAttackedPlayer, Sounds.CONFUSER_ULTIMATE);

        playerAbilityState.lastAttackedPlayer.teleport(playerAbilityState.player.getLocation());
        playerAbilityState.player.teleport(targetedLoc);


        int[] particles = {20};

        Location effectLoc = playerAbilityState.player.getLocation().add(0,1,0), effectLocTargted = playerAbilityState.lastAttackedPlayer.getLocation().add(0,1,0);
        Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, task -> {

            playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, effectLoc, particles[0],0.5,0.5,0.5,dustOptions1) ;
            playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, effectLoc, particles[0],0.5,0.5,0.5,dustOptions2) ;

            playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, effectLocTargted, particles[0],0.5,0.5,0.5,dustOptions1) ;
            playerAbilityState.player.getWorld().spawnParticle(Particle.DUST, effectLocTargted, particles[0],0.5,0.5,0.5,dustOptions2) ;

            if (--particles[0] == 0) {
                task.cancel();
            }
        }, 0L, 1L);




        return true;
    }



    /**
     * Modifies the player air drag
     * @param playerAbilityState player's abilityState
     */
    public void onStyleEquip(PlayerAbilityState playerAbilityState) {
        onStyleUnequip(playerAbilityState);
        if (!playerAbilityState.plugin.versionManager.is26_2()) return;
        ConfuserConfigData configData = (ConfuserConfigData) Style.CONFUSER.configData;
        AttributeInstance airDragAttr = playerAbilityState.player.getAttribute(Attribute.AIR_DRAG_MODIFIER);

        if (airDragAttr == null) return;

        airDragAttr.addModifier(new AttributeModifier(key, configData.getAirDragReduction(), AttributeModifier.Operation.ADD_NUMBER));
    }

    /**
     * Removes air drag modifier
     * @param playerAbilityState player's abilityState
     */
    public void onStyleUnequip(PlayerAbilityState playerAbilityState) {
        if (!playerAbilityState.plugin.versionManager.is26_2()) return;
        AttributeInstance airDragAttr = playerAbilityState.player.getAttribute(Attribute.AIR_DRAG_MODIFIER);

        if (airDragAttr == null) return;

        airDragAttr.removeModifier(key);

    }

    /**
     * Increases knockback vertical strength
     * @param playerAbilityState Victim
     * @param event knockback event
     */
    public void onAttemptsKnockbacked(PlayerAbilityState playerAbilityState, EntityKnockbackByEntityEvent event) {
        if (event.getCause() != EntityKnockbackEvent.Cause.ENTITY_ATTACK && event.getCause() != EntityKnockbackEvent.Cause.SWEEP_ATTACK ) return;
        ConfuserConfigData configData = (ConfuserConfigData) Style.CONFUSER.configData;
        Vector knockback = event.getKnockback();
        knockback.setY(knockback.getY() * (1 + configData.getVerticalKnockbackBoost()));
        event.setKnockback(knockback);
    }

    /**
     * Saves last player attacked
     * @param playerAbilityState The attacker
     * @param event The damage event
     */
    public void onAttack(PlayerAbilityState playerAbilityState, EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        playerAbilityState.lastAttackedPlayer = victim;
    }

}
