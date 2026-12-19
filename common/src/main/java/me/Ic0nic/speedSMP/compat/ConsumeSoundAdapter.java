package me.Ic0nic.speedSMP.compat;

import io.papermc.paper.datacomponent.item.Consumable;

public interface ConsumeSoundAdapter {
    void applySound(Consumable.Builder builder, String soundKey);
}
