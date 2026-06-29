package me.Ic0nic.speedSMP;

import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;

public class EventListener implements Listener {
    private SpeedSMP plugin;
    public EventListener(SpeedSMP plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) { // setting up Players
        Player player = event.getPlayer();
        //player.sendMessage("You have joined the game!, this is speed smp v1.3");
        plugin.dataManager.registerPlayer(player);


    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.dataManager.unRegisterPlayer(player);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) { // Drops the speed point, or give it to the killer
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        if (killer != null && plugin.dataManager.getPlayerSpeed(victim) > plugin.configManager.minLevel() && plugin.dataManager.getPlayerSpeed(killer) < plugin.configManager.maxLevel()) {
            plugin.dataManager.setPlayerSpeed(killer, plugin.dataManager.getPlayerSpeed(killer)+1);
            //plugin.sendMessage(killer,"Your new speed level is " + plugin.dataManager.getPlayerSpeed(killer)+".speed");
            plugin.sendMessage(killer,Messages.KILL, null);
        } else {
            victim.getWorld().dropItemNaturally(victim.getLocation(),plugin.createSpeedJar());
        }

        plugin.dataManager.setPlayerSpeed(victim, plugin.dataManager.getPlayerSpeed(victim)-1);
        //plugin.sendMessage(victim,"Your new speed level is " + plugin.dataManager.getPlayerSpeed(victim));
        plugin.sendMessage(victim,Messages.DIE, null);

    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) { // Registers when a speed Jar is used
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_AIR) return;

        ItemStack item = event.getItem();

        if (item.getItemMeta().getPersistentDataContainer().has(plugin.speedPointKey)) { // use speed jar


            Player player = event.getPlayer();
            if (plugin.dataManager.getPlayerSpeed(player) >= plugin.configManager.maxLevel()) return;

            item.setAmount(item.getAmount() - 1);
            player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
            player.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0.1);
            plugin.dataManager.setPlayerSpeed(player, plugin.dataManager.getPlayerSpeed(player) + 1);
            //plugin.sendMessage(player,"You have consumed a speed jar, your new level is " + plugin.dataManager.getPlayerSpeed(player));
            plugin.sendMessage(player, Messages.USE_SPEED_JAR, null);

        } else if (item.getItemMeta().getPersistentDataContainer().has(plugin.styleRerollKey)) { // use style Rerolll

            Player player = event.getPlayer();

            item.setAmount(item.getAmount() - 1);
            plugin.dataManager.rerollStyle(player);
            plugin.sendMessage(player,"You have used a style reroll, your new style is " + plugin.dataManager.getPlayerStyle(player));
        }
    }

    // make the hit counter
    //public HashMap<Player, HitCount> hits = new HashMap<>();

    @EventHandler
    public void onPlayerHit(EntityDamageByEntityEvent event) {
        //if (event.getEntity() instanceof Player) return;
        //if (event.getDamager() instanceof Player) return;

        if (event.getEntity() instanceof Player player) {
            if (plugin.dataManager.getPlayerSpeed(player) >= plugin.configManager.passiveLevelRequirement()) {
                if (plugin.configManager.countEntitiesHit() || event.getDamager() instanceof Player)
                    plugin.dataManager.getPlayerStyle(player).applyPassive(player, event, plugin);
            }
        }
        if (event.getDamager() instanceof Player player) {
            //plugin.getLogger().info("player attacks smth");
            if (plugin.dataManager.getPlayerSpeed(player) >= plugin.configManager.passiveLevelRequirement()) {
                //plugin.getLogger().info("enough level for passive");
                if (plugin.configManager.countEntitiesHit() || event.getEntity() instanceof Player) {
                    plugin.dataManager.getPlayerStyle(player).applyPassive(player, event, plugin);
                }
            }
        }

        /*if (!plugin.configManager.countEntitiesHit()) {
            plugin.getLogger().info("count entities is off");
            if (!(event.getEntity() instanceof Player && event.getDamager() instanceof Player)) return;
        }
        // Player hits player logic
        //Player /*victim = (Player) event.getEntity(),*/ //attacker = (Player) event.getDamager();


        // Handle Victim logic
        /*if (event.getEntity() instanceof Player victim) {
            if (plugin.dataManager.getPlayerSpeed(victim) >= plugin.configManager.passiveLevelRequirement()) {
                if (plugin.dataManager.getPlayerStyle(victim) == Style.PHANTOM) {
                    // Autododge (if possible)
                    if (plugin.abilityManager.hasAutoDodge(victim)) {
                        event.setCancelled(true);
                        plugin.abilityManager.removeAutoDodge(victim);
                        return;
                    }
                    // Reset Hit Counter
                    hits.remove(victim);

                } else if (plugin.dataManager.getPlayerStyle(victim) == Style.EMBER) {
                    if (victim.isSprinting())
                        plugin.abilityManager.sprintStarted(victim);
                }
            }
        }

        // Handle Attacker logic
        if (event.getDamager() instanceof Player attacker) {
            if (plugin.dataManager.getPlayerSpeed(attacker) >= plugin.configManager.passiveLevelRequirement()) {
                if (plugin.dataManager.getPlayerStyle(attacker) == Style.PHANTOM) {
                    if (!plugin.abilityManager.hasAutoDodge(attacker)) {
                        HitCount lastRecord = hits.get(attacker);
                        if (lastRecord == null) // if there are no records
                            lastRecord = new HitCount(0, -1);

                        if (Bukkit.getCurrentTick() - lastRecord.hitTime() >= 30) { // if last hit was too long ago
                            hits.put(attacker, new HitCount(1, Bukkit.getCurrentTick()));
                            plugin.sendMessage(attacker, "Difference " + (Bukkit.getCurrentTick() - lastRecord.hitTime()));
                        } else { // if a valid hit
                            if (lastRecord.hitNum() == 2) { // aka, about to be 3
                                plugin.abilityManager.addAutoDodge(attacker);
                                hits.remove(attacker);
                                //plugin.sendMessage(attacker, "earned your autododge");
                                plugin.sendMessage(attacker, "Difference " + (Bukkit.getCurrentTick() - lastRecord.hitTime()));
                            } else {
                                //plugin.sendMessage(attacker, "your combo counter is " + (lastRecord.hitNum()+1));
                                hits.put(attacker, new HitCount(lastRecord.hitNum() + 1, Bukkit.getCurrentTick()));
                                plugin.sendMessage(attacker, "Difference " + (Bukkit.getCurrentTick() - lastRecord.hitTime()));
                            }


                        }
                    }
                } else if (plugin.dataManager.getPlayerStyle(attacker) == Style.STORM) {
                    if (event.getEntity() instanceof Player victim) {
                        plugin.abilityManager.applySlowness(victim);
                        plugin.sendMessage(attacker, "Slowness applied");
                    }

                } else if (plugin.dataManager.getPlayerStyle(attacker) == Style.EMBER) {
                    event.setDamage(event.getDamage() + plugin.abilityManager.getSprintBonusDamage(attacker));
                    plugin.abilityManager.sprintEnded(attacker);
                    //plugin.sendMessage(attacker,"applied damage");
                }
            }
        }*/


    }

    @EventHandler
    public void onPlayerSprint(PlayerToggleSprintEvent event) {
        if (plugin.dataManager.getPlayerStyle(event.getPlayer()) != Style.EMBER|| plugin.dataManager.getPlayerSpeed(event.getPlayer()) < plugin.configManager.passiveLevelRequirement()) return;
        PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(event.getPlayer());
        if (event.isSprinting()) {
            playerAbilityState.sprintStarted();
        } else
            playerAbilityState.sprintEnded();
    }

    @EventHandler
    public void onAbilityActivate(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        if (plugin.abilityManager.activateUltimate(player))
            event.setCancelled(true);
    }

}
