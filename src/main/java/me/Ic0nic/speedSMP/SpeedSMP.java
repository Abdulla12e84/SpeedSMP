package me.Ic0nic.speedSMP;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import me.Ic0nic.speedSMP.abilityHandlers.PlayerAbilityState;
import me.Ic0nic.speedSMP.abilityHandlers.stateComponents.SlownessStackCounter;
import me.Ic0nic.speedSMP.commandExecutor.SpeedComExecuter;
import me.Ic0nic.speedSMP.enums.Messages;
import me.Ic0nic.speedSMP.enums.Sounds;
import me.Ic0nic.speedSMP.enums.Style;
import me.Ic0nic.speedSMP.listeners.ActionBarListener;
import me.Ic0nic.speedSMP.listeners.DigestibleSlimeListener;
import me.Ic0nic.speedSMP.listeners.EventListener;
import me.Ic0nic.speedSMP.listeners.StyleCardListener;
import me.Ic0nic.speedSMP.managers.*;
import me.Ic0nic.speedSMP.managers.packet.PacketManager;
import me.Ic0nic.speedSMP.managers.placeholder.PlaceholderManager;
import me.Ic0nic.speedSMP.managers.worldGuard.WorldGuardManager;
import org.bstats.bukkit.Metrics;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import org.jetbrains.annotations.Nullable;
import java.util.List;

public final class SpeedSMP extends JavaPlugin {

    private static SpeedSMP instance;
    public static SpeedSMP getInstance() {
        return instance;
    }

    public DataManager dataManager = new DataManager(this);
    public ConfigManager configManager = new ConfigManager(this);
    public SoundsManager soundsManager = new SoundsManager(this);
    public AbilityManager abilityManager = new AbilityManager(this);
    public MessagesManager messagesManager = new MessagesManager(this);
    public UpdateNotifier updateNotifier = new UpdateNotifier(this);
    public DigestibleSlimeListener digestibleSlimeListener;
    public StyleCardListener styleCardListener;
    public PacketManager packetManager;
    public WorldGuardManager worldGuardManager = new WorldGuardManager(this);
    public PlaceholderManager placeholderManager = new PlaceholderManager(this);
    public VersionManager versionManager;

    public SpeedComExecuter executor;
    public ActionBarListener actionBarListener;

    public final NamespacedKey speedPointKey = new NamespacedKey(this, "speedPoint");
    public final NamespacedKey styleRerollKey = new NamespacedKey(this, "styleReroll");


    @Override
    public void onLoad() {
        worldGuardManager.registerFlags();
    }

    @Override
    public void onEnable() {
        int pluginId = 36074;
        Metrics metrics = new Metrics(this, pluginId);
        instance = this;

        worldGuardManager.onEnable();
        versionManager = new VersionManager(this);

        PlayerAbilityState.speedModifierKey = new NamespacedKey(this, "speedModifierKey");
        SlownessStackCounter.slownessModifierKey = new NamespacedKey(this, "slownessModifierKey");

        for (Style style : Style.values()) {
            style.abilityHandler.start(style);
        }

        packetManager = new PacketManager(this);

        abilityManager.start();
        configManager.start();

        boolean atleast_one_style_enabled = false;
        for (Style style : Style.values()) {
            if (style.isEnabled()) {
                atleast_one_style_enabled = true;
                break;
            }
        }

        if (!atleast_one_style_enabled) {
            getLogger().severe("disabling the plugin because no styles are enabled, please enable styles via config");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }



        dataManager.start();
        messagesManager.start();
        soundsManager.start();

        actionBarListener = new ActionBarListener(this);
        //getServer().getPluginManager().registerEvents(actionBarListener, this);
        actionBarListener.start();

        getServer().getPluginManager().registerEvents(new EventListener(this), this);

        executor = new SpeedComExecuter(this);

        digestibleSlimeListener = new DigestibleSlimeListener(this);
        styleCardListener = new StyleCardListener(this);

        updateNotifier.start();
        placeholderManager.start();
    }

    @Override
    public void onDisable() {
        if (abilityManager != null) {
            for (var entry : abilityManager.getPlayerAbilityStates()) {
                entry.getValue().summonedZombies.forEach(org.bukkit.entity.Zombie::remove);
                entry.getValue().summonedZombies.clear();
            }
        }
        placeholderManager.end();
        if (packetManager != null) {
            packetManager.shutdown();
        }
        dataManager.end();
        instance = null;
    }

    public ItemStack createSpeedJar() {
        ItemStack item = new ItemStack(Material.KNOWLEDGE_BOOK);

        ItemMeta meta = item.getItemMeta();
        meta.setMaxStackSize(64);
        meta.displayName(configManager.getSpeedJarName());
        meta.lore(configManager.getSpeedJarLore());
        float cmd = configManager.getSpeedJarCustomModelData();
        if (cmd > 0) {
            CustomModelDataComponent speedJarCmd = meta.getCustomModelDataComponent();
            speedJarCmd.setFloats(List.of(cmd));
            meta.setCustomModelDataComponent(speedJarCmd);
        }
        if (configManager.getSpeedJarGlowing()) {
            meta.setEnchantmentGlintOverride(true);
        }
        meta.getPersistentDataContainer().set(speedPointKey, PersistentDataType.BOOLEAN, true);
        item.setItemMeta(meta);

        if (configManager.getSpeedJarConsumable()) {
            io.papermc.paper.datacomponent.item.Consumable.Builder consumableBuilder = Consumable.consumable()
                    .consumeSeconds(configManager.getSpeedJarConsumeSeconds())
                    .animation(configManager.getSpeedJarConsumeAnimation())
                    .hasConsumeParticles(configManager.getSpeedJarConsumeParticles());
            getConsumeSoundAdapter().applySound(consumableBuilder, configManager.getSpeedJarConsumeSound());
            item.setData(DataComponentTypes.CONSUMABLE, consumableBuilder.build());
        }
        return item;
    }

    private static me.Ic0nic.speedSMP.compat.ConsumeSoundAdapter consumeSoundAdapter;

    public static me.Ic0nic.speedSMP.compat.ConsumeSoundAdapter getConsumeSoundAdapter() {
        if (consumeSoundAdapter == null) {
            String mcVersion = org.bukkit.Bukkit.getMinecraftVersion();
            if (isAtLeast26_4(mcVersion)) {
                consumeSoundAdapter = new me.Ic0nic.speedSMP.compat.v26_4.ConsumeSound26_4();
            } else {
                consumeSoundAdapter = new me.Ic0nic.speedSMP.compat.v26_1.ConsumeSound26_1();
            }
        }
        return consumeSoundAdapter;
    }

    private static boolean isAtLeast26_4(String version) {
        String[] parts = version.split("\\.");
        try {
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            return major > 26 || (major == 26 && minor >= 4);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public ItemStack createStyleRerollJar() {
        ItemStack item = new ItemStack(Material.KNOWLEDGE_BOOK);
        ItemMeta meta = item.getItemMeta();
        meta.setMaxStackSize(64);
        meta.displayName(Component.text("Style Reroll", NamedTextColor.AQUA).decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.text("Right click to randomly change your style", NamedTextColor.GRAY)));
        CustomModelDataComponent styleRerollCmd = meta.getCustomModelDataComponent();
        styleRerollCmd.setFloats(List.of(2.0f));
        meta.setCustomModelDataComponent(styleRerollCmd);
        meta.getPersistentDataContainer().set(styleRerollKey, PersistentDataType.BOOLEAN, true);
        item.setItemMeta(meta);
        return item;
    }

    public void sendMessage(CommandSender sender, String message) {

        String cleanMessage = message.replaceAll("§[0-9a-fk-or]", "");
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<aqua>" + cleanMessage));
    }

    public void sendMessage(Player sender, Messages messageType, @Nullable Player target) {
        String rawMessage = messagesManager.getMessage(messageType, sender, target);

        String cleanMessage = rawMessage.replaceAll("§[0-9a-fk-or]", "");
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<aqua>" + cleanMessage));
    }

    public void playSound(Player sender, Sounds soundType) {
        if (this.soundsManager != null && sender != null) {
            this.soundsManager.playSound(sender, soundType);
        }
    }

    public void playSound(Player sender, Sounds soundType, float volume, float pitch) {
        if (this.soundsManager != null && sender != null) {
            SoundsManager.BukkitSoundWrapper wrapper = this.soundsManager.getSoundWrapper(soundType);
            if (wrapper != null && wrapper.getSound() != null) {
                sender.playSound(sender.getLocation(), wrapper.getSound(), volume, pitch);
            }
        }
    }

}