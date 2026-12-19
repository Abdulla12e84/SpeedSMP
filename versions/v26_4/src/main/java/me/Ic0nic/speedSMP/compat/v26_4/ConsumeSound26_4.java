package me.Ic0nic.speedSMP.compat.v26_4;

import io.papermc.paper.datacomponent.item.Consumable;
import me.Ic0nic.speedSMP.compat.ConsumeSoundAdapter;
import org.bukkit.Sound;

public class ConsumeSound26_4 implements ConsumeSoundAdapter {
    @Override
    public void applySound(Consumable.Builder builder, String soundKey) {
        if (soundKey == null || soundKey.isBlank()) return;
        try {
            Sound sound = Sound.valueOf(soundKey.trim().toUpperCase().replace('.', '_'));
            builder.sound(sound);
        } catch (IllegalArgumentException ignored) {
        }
    }
}
