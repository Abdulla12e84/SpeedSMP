package me.Ic0nic.speedSMP.compat.v26_1;

import io.papermc.paper.datacomponent.item.Consumable;
import me.Ic0nic.speedSMP.compat.ConsumeSoundAdapter;
import net.kyori.adventure.key.Key;

public class ConsumeSound26_1 implements ConsumeSoundAdapter {
    @Override
    public void applySound(Consumable.Builder builder, String soundKey) {
        if (soundKey == null || soundKey.isBlank()) return;
        try {
            builder.sound(Key.key(soundKey.trim().toLowerCase()));
        } catch (IllegalArgumentException ignored) {
        }
    }
}
