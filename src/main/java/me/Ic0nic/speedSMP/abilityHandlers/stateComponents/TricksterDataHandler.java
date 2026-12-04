package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.enums.abilityHandlers.TricksterAbilityHandler;
import me.Ic0nic.speedSMP.enums.configData.TricksterConfigData;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

public class TricksterDataHandler {
    private final PlayerAbilityState playerAbilityState;

    public TricksterDataHandler(PlayerAbilityState playerAbilityState) {
        this.playerAbilityState = playerAbilityState;
    }

    private boolean active = false;
    private BukkitTask effectTask, updateTask;
    private Player target;
    private BossBar bossBar;


    public void start(BukkitTask effectTask, BukkitTask updateTask, Player target, BossBar bossBar) {
        active = true;
        cleanTasks();
        this.effectTask = effectTask;
        this.updateTask = updateTask;
        this.target = target;
        this.bossBar = bossBar;
        bossBar.addViewer(target);
        bossBar.addViewer(playerAbilityState.player);
    }


    public boolean isActive() {
        return active;
    }


    public void stop(boolean fullInv) {
        active = false;
        cleanTasks();

        if (bossBar != null) {
            target.hideBossBar(bossBar);
            playerAbilityState.player.hideBossBar(bossBar);
            bossBar = null;
        }
        ((TricksterAbilityHandler)Style.TRICKSTER.abilityHandler).shuffle(playerAbilityState,target, fullInv);

        target = null;
    }

    private void cleanTasks() {
        if (effectTask != null) {
            effectTask.cancel();
            effectTask = null;
        }
        if (updateTask != null) {
            updateTask.cancel();
            updateTask = null;
        }
    }
}
