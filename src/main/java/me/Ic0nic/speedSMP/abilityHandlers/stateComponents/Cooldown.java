package me.Ic0nic.speedSMP.abilityHandlers.stateComponents;

import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import org.bukkit.Bukkit;

import java.util.concurrent.atomic.AtomicInteger;

public class Cooldown {
    private final PlayerAbilityState playerAbilityState;

    public Cooldown(PlayerAbilityState playerAbilityState) {
        this.playerAbilityState = playerAbilityState;

        ultimateCooldown = new AtomicInteger(Bukkit.getCurrentTick());
    }

    private final AtomicInteger ultimateCooldown;


    /**
     * Sets The ultimate cooldown
     *
     * this works by setting it to the current tick, The time when the ability was activated
     *
     * Notes : in the future, this is planned to work Differently, it would be changed to when the cooldown should be over
     */
    public void setUltimateCooldown() {
        ultimateCooldown.set(Bukkit.getCurrentTick());
    }


    /**
     * It finds if the cooldown is active by checking if the current tick has passed ultimateCooldown value + style's cooldown
     * @return If the cooldown is active
     *
     * Notes : in the future, this is planned to work Differently, it would be changed to just check if the current tick has passed ultimateCooldown
     */
    public boolean isUltimateCooldownActive() {

        return Bukkit.getCurrentTick()-ultimateCooldown.get() <= playerAbilityState.getStyle().configData.getCooldown();
    }

    /**
     * It returns the ultimate cooldown in ticks. works by subtracting currentTick by ultimateCooldown
     * @return Remaining ultimate cooldown (in ticks)
     *
     * Notes : in the future, this is planned to work Differently, it would be changed to substracting ultimateCooldown by currentTick
     */
    public int getUltimateCooldown() {

        return Bukkit.getCurrentTick()-ultimateCooldown.get();
    }


    /**
     *
     * @return Remaining ultimate cooldown (in seconds)
     */
    public double getUltimateCooldownRemaining() {
        if (ultimateCooldown == null) return 0;
        return Math.max(((playerAbilityState.getStyle().configData.getCooldown()-(Bukkit.getCurrentTick()-ultimateCooldown.get()))/2.)/10, 0);
    }

    /**
     *
     * @return the tick cooldown was triggered
     */
    public int getUltimateCooldownStart() {
        return ultimateCooldown.get();
    }
}
