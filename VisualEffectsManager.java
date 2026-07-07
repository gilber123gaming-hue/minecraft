package com.economy.plugin;

import com.economy.plugin.PlayerSettings;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class VisualEffectsManager
implements Listener {
    private final PlayerSettings settings;
    private static final double CRYSTAL_RADIUS = 8.0;
    private static final double CRYSTAL_MAX_DAMAGE = 12.0;
    private static final double EFFECT_VIEW_RADIUS = 40.0;

    public VisualEffectsManager(PlayerSettings settings) {
        this.settings = settings;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onCrystalDamage(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof EnderCrystal)) {
            return;
        }
        EnderCrystal crystal = (EnderCrystal)e.getEntity();
        e.setCancelled(true);
        Player attacker = this.resolveAttacker(e.getDamager());
        Location origin = crystal.getLocation().add(0.5, 0.5, 0.5);
        crystal.remove();
        this.detonate(origin, attacker);
    }

    private Player resolveAttacker(Entity damager) {
        ProjectileSource shooter;
        if (damager instanceof Player) {
            return (Player)damager;
        }
        if (damager instanceof Projectile && (shooter = ((Projectile)damager).getShooter()) instanceof Player) {
            return (Player)shooter;
        }
        return null;
    }

    private void detonate(Location origin, Player attacker) {
        for (Entity nearby : origin.getWorld().getNearbyEntities(origin, 8.0, 8.0, 8.0)) {
            double falloff;
            double damage;
            LivingEntity target;
            double dist;
            if (!(nearby instanceof LivingEntity) || (dist = (target = (LivingEntity)nearby).getLocation().distance(origin)) > 8.0 || (damage = 12.0 * (falloff = Math.max((double)0.0, (double)(1.0 - dist / 8.0)))) <= 0.0) continue;
            if (attacker != null) {
                target.damage(damage, (Entity)attacker);
            } else {
                target.damage(damage);
            }
            Vector knockback = target.getLocation().toVector().subtract(origin.toVector());
            if (knockback.lengthSquared() > 1.0E-4) {
                knockback.normalize().multiply(1.2 * falloff + 0.4);
            } else {
                knockback = new Vector(0.0, 0.6, 0.0);
            }
            knockback.setY(Math.max((double)knockback.getY(), (double)0.4));
            target.setVelocity(target.getVelocity().add(knockback));
        }
        for (Player viewer : origin.getWorld().getPlayers()) {
            if (viewer.getLocation().distance(origin) > 40.0) continue;
            if (this.settings.get(viewer.getUniqueId(), PlayerSettings.Setting.EXPLOSION_PARTICLES)) {
                viewer.spawnParticle(Particle.EXPLOSION, origin, 1);
            }
            if (!this.settings.get(viewer.getUniqueId(), PlayerSettings.Setting.EXPLOSION_SOUNDS)) continue;
            viewer.playSound(origin, Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 1.0f);
        }
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onResurrect(EntityResurrectEvent e) {
        if (!(e.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player)e.getEntity();
        e.setCancelled(true);
        ItemStack offHand = player.getInventory().getItemInOffHand();
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (offHand.getType() == Material.TOTEM_OF_UNDYING) {
            offHand.setAmount(offHand.getAmount() - 1);
        } else if (mainHand.getType() == Material.TOTEM_OF_UNDYING) {
            mainHand.setAmount(mainHand.getAmount() - 1);
        } else {
            return;
        }
        player.setHealth(1.0);
        player.setFireTicks(0);
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 900, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 100, 1));
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 800, 0));
        Location loc = player.getLocation();
        for (Player viewer : player.getWorld().getPlayers()) {
            if (viewer.getLocation().distance(loc) > 40.0 || !this.settings.get(viewer.getUniqueId(), PlayerSettings.Setting.TOTEM_PARTICLES)) continue;
            viewer.spawnParticle(Particle.TOTEM_OF_UNDYING, loc.clone().add(0.0, 1.0, 0.0), 30, 0.5, 0.5, 0.5);
            viewer.playSound(loc, Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);
        }
    }
}
