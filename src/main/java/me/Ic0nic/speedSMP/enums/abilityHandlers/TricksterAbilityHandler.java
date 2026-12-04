package me.Ic0nic.speedSMP.enums.abilityHandlers;


import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.configData.TricksterConfigData;
import me.Ic0nic.speedSMP.managers.worldGuard.WorldGuardManager;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;


public class TricksterAbilityHandler extends AbstractAbilityHandler {

    public HashMap<Integer, PlayerAbilityState> hiddenArmorPAS = new HashMap<>();
    private final Particle.DustOptions dustOptions1 = new Particle.DustOptions(Color.fromRGB(124, 58, 237), 1.0f),dustOptions2 = new Particle.DustOptions(Color.fromRGB(244, 114, 182), 1.0f);

    @Override
    public boolean ultimateAbility(PlayerAbilityState playerAbilityState) {
        TricksterConfigData configData = (TricksterConfigData) Style.TRICKSTER.configData;


        if (playerAbilityState.tricksterDataHandler.isActive()) {
            playerAbilityState.tricksterDataHandler.stop(false);
            return true;
        }

        Player target = null;
        double closestAngle = 360;

        for (Entity current : playerAbilityState.player.getNearbyEntities(configData.getRange(), configData.getRange(), configData.getRange())) {
            if (!(current instanceof Player)) continue;
            Vector toTarget = current.getLocation().toVector().subtract(playerAbilityState.player.getLocation().toVector()).normalize();
            Vector lookDir = playerAbilityState.player.getLocation().getDirection();
            double angle = Math.toDegrees(Math.acos(toTarget.dot(lookDir)));
            if (angle < closestAngle) {
                closestAngle = angle;
                target = (Player) current;
            }
        }

        if (target == null) {
            playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.TRICKSTER_ULTIMATE_FAIL, null);
            return false;
        }

        playerAbilityState.plugin.sendMessage(playerAbilityState.player, style.configData.getUltimateMessage(), target);
        playerAbilityState.plugin.soundsManager.playSound(target, Sounds.TRICKSTER_ULTIMATE);

        drawLine(playerAbilityState.player.getEyeLocation(), target.getEyeLocation());
        int[] duration = {configData.getDuration(), configData.getFullShuffleDurationRequired()};
        double radius = configData.getFullShuffleRadius(), squaredRadius = radius*radius;
        boolean[] inRange = {false};
        BossBar bar = BossBar.bossBar(MiniMessage.miniMessage().deserialize("<gradient:#7C3AED:#F472B6><bold>Trickster's Ability</bold></gradient>"),
                0,
                BossBar.Color.WHITE,
                BossBar.Overlay.PROGRESS);

        final Player victim = target;

        playerAbilityState.tricksterDataHandler.start(
                Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, () -> {
                    double rotation = 0, increment = Math.PI*2/10,x,y,z;
                    Location location = playerAbilityState.player.getLocation().add(0,1,0);
                    for (int i = 0 ; i < 10; i++) {
                        x = location.getX() + Math.sin(rotation) * radius;
                        y = location.getY();
                        z = location.getZ() + Math.cos(rotation) * radius;


                        location.getWorld().spawnParticle(Particle.DUST, x, y, z,1, dustOptions1 );
                        location.getWorld().spawnParticle(Particle.DUST, x, y, z,1, dustOptions2 );


                        rotation += increment;
                    }
                }, 0L, 10L),
                Bukkit.getScheduler().runTaskTimer(playerAbilityState.plugin, () -> {
                    boolean wasInRange = inRange[0];

                    inRange[0] = playerAbilityState.player.getEyeLocation().distanceSquared(victim.getEyeLocation()) <= squaredRadius && playerAbilityState.player.hasLineOfSight(victim);

                    if (inRange[0] != wasInRange) {
                        if (inRange[0]) {
                            bar.color(BossBar.Color.PURPLE);
                        } else {
                            bar.color(BossBar.Color.WHITE);
                        }
                    }

                    if (inRange[0]) {
                        duration[1]--;
                        bar.progress( 1 - duration[1]/(float)configData.getFullShuffleDurationRequired());
                    } else {
                        duration[0]--;
                        bar.progress(duration[0]/(float)configData.getDuration());
                    }

                    if (duration[1] <= 0) {
                        playerAbilityState.tricksterDataHandler.stop(true);
                    }


                    if (duration[0] <= 0) {
                        playerAbilityState.tricksterDataHandler.stop(false);
                    }
                }, 0L, 1L),
                target, bar);



        /*PlayerInventory inv =  target.getInventory();

        ArrayList<ItemStack> items = new ArrayList<>(9);
        for (int i = 0 ; i < 9 ; i++) items.add(inv.getItem(i));

        Collections.shuffle(items);


        for (int i = 0 ; i<  9; i++ ) inv.setItem(i, items.get(i));*/

        return true;
    }

    private void drawLine(Location start, Location end) {
        Vector difference = end.toVector().subtract(start.toVector());
        int mag = (int) Math.floor(difference.length());
        difference = difference.normalize();
        for (int i = 0 ; i < mag; i++) {
            start.add(difference);
            start.getWorld().spawnParticle(Particle.DUST, start,1, dustOptions1 );
            start.getWorld().spawnParticle(Particle.DUST, start,1, dustOptions2 );
        }

    }

    public void shuffle(PlayerAbilityState playerAbilityState ,Player target, boolean fullInv) {
        if (!fullInv && target.getLocation().distanceSquared(playerAbilityState.player.getLocation()) > Math.pow(((TricksterConfigData) Style.TRICKSTER.configData).getRange(),2)) {
            playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.TRICKSTER_ULTIMATE_FAIL_OUT_OF_RANGE, target);
            return;
        }
        int slotsShuffled = 9;
        if (fullInv) {
            slotsShuffled = 36;
            playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.TRICKSTER_ULTIMATE_SUCCESS_INVENTORY, target);
        } else {
            playerAbilityState.plugin.sendMessage(playerAbilityState.player, Messages.TRICKSTER_ULTIMATE_SUCCESS, target);
        }


        PlayerInventory inv =  target.getInventory();

        ArrayList<ItemStack> items = new ArrayList<>(slotsShuffled);
        for (int i = 0 ; i < slotsShuffled ; i++) items.add(inv.getItem(i));

        Collections.shuffle(items);


        for (int i = 0 ; i<  slotsShuffled; i++ ) inv.setItem(i, items.get(i));

    }



    /**
     * refreshes armor
     *
     * @param playerAbilityState player's abilityState
     */
    public void onStyleEquip(PlayerAbilityState playerAbilityState) {
        playerAbilityState.plugin.packetManager.refreshArmor(playerAbilityState);
        hiddenArmorPAS.put(playerAbilityState.player.getEntityId(), playerAbilityState);
    }

    /**
     * refreshes armor
     * @param playerAbilityState player's abilityState
     */
    public void onStyleUnequip(PlayerAbilityState playerAbilityState) {
        playerAbilityState.plugin.packetManager.refreshArmor(playerAbilityState);
        hiddenArmorPAS.remove(playerAbilityState.player.getEntityId());
    }


    /**
     * produces the passive number that is displayed in actionbar
     * @param playerAbilityState
     * @return
     */
    @Override
    public String getPassiveDisplay(PlayerAbilityState playerAbilityState) {

        return Boolean.toString(!playerAbilityState.player.hasPotionEffect(PotionEffectType.INVISIBILITY) && playerAbilityState.flags.get(WorldGuardManager.Flag.PASSIVE));
    }
}
