package me.Ic0nic.speedSMP;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public enum Style {
    STORM(1200) {
        @Override
        public boolean ultimateAbility(Player player, SpeedSMP plugin) {
            LivingEntity entity = null;
            boolean isChained = plugin.abilityManager.getPlayerAbilityState(player).getUltimateCooldown() <= 30;
            double closestAngle = plugin.configManager.stormUltimateAngleTolerance();
            if (isChained) closestAngle = plugin.configManager.stormUltimateChainedAngleTolerance();

            for (Entity current : player.getNearbyEntities(15, 15, 15)) {
                if (!(current instanceof LivingEntity)) continue;
                Vector toTarget = current.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
                Vector lookDir = player.getLocation().getDirection();
                double angle = Math.toDegrees(Math.acos(toTarget.dot(lookDir)));
                if (angle < closestAngle && player.hasLineOfSight(current)) {
                    closestAngle = angle;
                    entity = (LivingEntity) current;
                }
            }

            if (entity == null) {
                plugin.sendMessage(player, Messages.MISSED_STORM_ULTIMATE, null);
                return false;
            }

            // 1. تأثير البارتكلز المطاردة من اللاعب إلى الهدف

            Location loc = player.getLocation();
            loc.set(entity.getLocation().x(), entity.getLocation().y(), entity.getLocation().z());
            player.teleport(loc);
            player.getWorld().strikeLightningEffect(entity.getLocation());
            Vector knockbackVec = null;
            playKnockbackPathEffect(entity, knockbackVec, plugin);

            if (isChained) {
                entity.setHealth(Math.max(0, entity.getHealth() - (entity.getAttribute(Attribute.MAX_HEALTH).getValue() * 0.15)));
            } else {
                entity.setHealth(Math.max(0, entity.getHealth() - (entity.getAttribute(Attribute.MAX_HEALTH).getValue() * 0.25)));
            }

            entity.damage(0.1, player);

            // 2. حساب اتجاه الطيران والقوة
            float yaw = (float) Math.toRadians(loc.getYaw() + (Math.random() * 180 - 90));
            knockbackVec = new Vector(-Math.sin(yaw), 1, Math.cos(yaw));
            entity.setVelocity(entity.getVelocity().add(knockbackVec));

            // 3. تأثير مسار قذف العدو في الهواء
            playKnockbackPathEffect(entity, knockbackVec, plugin);

            plugin.abilityManager.getPlayerAbilityState(player).setChainAttack(Bukkit.getCurrentTick());
            return true;
        }

        private void playKnockbackPathEffect(LivingEntity entity, Vector velocity, SpeedSMP plugin) {
            new BukkitRunnable() {
                int ticks = 0;
                boolean hasLanded = false;
                Location lastLoc = entity.getLocation().clone();

                @Override
                public void run() {
                    // 1. حالة الطيران (زيادة الكثافة: 3 -> 8 بارتكلز في كل تيك)
                    // المدة: زادت من 20 إلى 40 تيك
                    if (!hasLanded && ticks < 40) {
                        // رسم أثر كثيف خلف العدو
                        entity.getWorld().spawnParticle(
                                Particle.DUST,
                                entity.getLocation().add(0, 0.5, 0),
                                8, 0.25, 0.25, 0.25, 0.05, // كثافة أعلى
                                new Particle.DustOptions(org.bukkit.Color.fromRGB(0x25, 0xA0, 0xB1), 1.2f) // حجم أكبر
                        );

                        lastLoc = entity.getLocation().clone();

                        // تحقق هل لمس العدو الأرض؟
                        if (entity.isOnGround() && ticks > 5) {
                            hasLanded = true;
                        }
                        ticks++;
                    }
                    // 2. حالة الهبوط (الدائرة البيضاء أصبحت أكثر كثافة)
                    else {
                        // رسم دائرة أكثر كثافة (32 نقطة بدلاً من 16)
                        for (int i = 0; i < 32; i++) {
                            double angle = i * Math.PI / 16;
                            double x = Math.cos(angle) * 1.0; // دائرة أكبر قليلاً
                            double z = Math.sin(angle) * 1.0;

                            entity.getWorld().spawnParticle(
                                    Particle.DUST,
                                    lastLoc.clone().add(0, 0.1, 0).add(x, 0, z),
                                    2, 0.05, 0.05, 0.05, 0,
                                    new Particle.DustOptions(org.bukkit.Color.WHITE, 1.2f)
                            );
                        }
                        this.cancel();
                    }
                }
            }.runTaskTimer(plugin, 0L, 1L);
        }

        @Override
        public void applyPassive(Player player, EntityDamageByEntityEvent event, SpeedSMP plugin) {
            if (event.getDamager() == player && event.getEntity() instanceof Player victim) {
                plugin.abilityManager.applySlowness(victim);
                plugin.abilityManager.getPlayerAbilityState(player).updateLastSlowedPlayer(victim);
            }
        }

        @Override
        public Sounds getUltimateSound() { return Sounds.STORM_ULTIMATE; }
        @Override
        public Messages getUltimateMessage() { return Messages.STORM_ULTIMATE; }
    },
    PHANTOM(1200) {
        @Override
        public boolean ultimateAbility(Player player, SpeedSMP plugin) {
            // 1. إخفاء اللاعب
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.hideEntity(plugin, player);
            }
            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 200, 1, false, false));
            // 2. الأفكت الأول: الدائرة الصاعدة (التي طلبتها سابقاً)
            final double[] radius = {0.5};
            final int[] height = {0};
            BukkitTask effectTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                double y = player.getLocation().getY() + (height[0] * 0.2);
                for (double i = 0; i < Math.PI * 2; i += Math.PI / 8) {
                    double x = Math.cos(i) * radius[0];
                    double z = Math.sin(i) * radius[0];
                    player.getWorld().spawnParticle(Particle.DUST, player.getLocation().getX() + x, y, player.getLocation().getZ() + z, 1,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(97, 110, 144), 1.0f));
                    player.getWorld().spawnParticle(Particle.DUST, player.getLocation().getX() + x, y, player.getLocation().getZ() + z, 1,
                            new Particle.DustOptions(org.bukkit.Color.fromRGB(60, 69, 92), 1.0f));
                }
                radius[0] += 0.05;
                height[0]++;
            }, 0L, 2L);
            Bukkit.getScheduler().runTaskLater(plugin, effectTask::cancel, 20L);

            // 3. انتهاء القدرة: ومضة بيضاء مع أنيميشن بسيط (بدل الدخان)
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    p.showPlayer(plugin, player);
                }
                plugin.playSound(player, Sounds.PHANTOM_ULTIMATE_END);
                plugin.sendMessage(player, Messages.PHANTOM_ULTIMATE_END, null);

                // أنيميشن الومضة النهائية: 3 حلقات متسعة من الـ DUST الأبيض تعطي إيحاء بالانفجار الضوئي
                for (int j = 0; j < 3; j++) {
                    final int wave = j;
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        player.getWorld().spawnParticle(Particle.DUST, player.getLocation().add(0, 1, 0), 100, 0.5 + wave, 0.5 + wave, 0.5 + wave, 0,
                                new Particle.DustOptions(org.bukkit.Color.WHITE, 1.5f + wave));
                    }, j * 2L); // يتوسع الانفجار تدريجياً
                }

                player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 0));
            }, 200L);

            return true;
        }

        @Override
        public void applyPassive(Player player, EntityDamageByEntityEvent event, SpeedSMP plugin) {
            PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);
            if (event.getEntity() == player) {
                if (playerAbilityState.hasAutoDodge()) { event.setCancelled(true); playerAbilityState.removeAutoDodge(); return; }
                playerAbilityState.removeHitCount();
            } else if (event.getDamager() == player) {
                playerAbilityState.incrementHitCount();
                if (playerAbilityState.getUltimateCooldown() <= 200) event.setDamage(event.getDamage() * 0.5);
            }
        }

        @Override
        public Sounds getUltimateSound() { return Sounds.PHANTOM_ULTIMATE; }
        @Override
        public Messages getUltimateMessage() { return Messages.PHANTOM_ULTIMATE; }
    },
    EMBER(1200) {
        @Override
        public boolean ultimateAbility(Player player, SpeedSMP plugin) {
            plugin.abilityManager.getPlayerAbilityState(player).addDoubleSpeed();
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                plugin.playSound(player, Sounds.EMBER_ULTIMATE_END);
                plugin.sendMessage(player, Messages.EMBER_ULTIMATE_END, null);



            }, 300L);

            return true;
        }

        @Override
        public void applyPassive(Player player, EntityDamageByEntityEvent event, SpeedSMP plugin) {
            PlayerAbilityState playerAbilityState = plugin.abilityManager.getPlayerAbilityState(player);

            // حالة: اللاعب تلقى ضربة وهو يجري
            if (event.getEntity() == player && player.isSprinting()) {
                playerAbilityState.sprintStarted();
            }
            // حالة: اللاعب هو من ضرب خصماً
            else if (event.getDamager() == player) {
                // 1. تطبيق الضرر الإضافي
                event.setDamage(event.getDamage() + playerAbilityState.getSprintBonusDamage());

                // 2. تصفير فوري عند الضرب (بدون سماحية)
                playerAbilityState.resetSprint();
            }
        }

        @Override
        public Sounds getUltimateSound() { return Sounds.EMBER_ULTIMATE; }
        @Override
        public Messages getUltimateMessage() { return Messages.EMBER_ULTIMATE; }
    };

    Style(int cooldown) { this.cooldown = cooldown; }
    public final int cooldown;
    public abstract boolean ultimateAbility(Player player, SpeedSMP plugin);
    public abstract void applyPassive(Player player, EntityDamageByEntityEvent event, SpeedSMP plugin);
    public abstract Sounds getUltimateSound();
    public abstract Messages getUltimateMessage();
}