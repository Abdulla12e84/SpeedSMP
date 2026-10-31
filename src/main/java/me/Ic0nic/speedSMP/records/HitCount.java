package me.Ic0nic.speedSMP.records;

import org.bukkit.Bukkit;

public record HitCount(int hitNum, int hitTime) {
    public int timeDifference() {
        return Bukkit.getCurrentTick() - hitTime;
    }
}
