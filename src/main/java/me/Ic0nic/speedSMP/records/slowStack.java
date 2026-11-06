package me.Ic0nic.speedSMP.records;

import org.bukkit.Bukkit;

public record slowStack(int slowLevel, int timeApplied) {

    public int timeDifference() {
        return Bukkit.getCurrentTick() - timeApplied;
    }
}
