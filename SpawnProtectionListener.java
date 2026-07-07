package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.SpawnProtectionManager;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.Plugin;

public class SpawnProtectionListener
implements Listener {
    private final SpawnProtectionManager spawnProtection;

    public SpawnProtectionListener(SpawnProtectionManager spawnProtection) {
        this.spawnProtection = spawnProtection;
        this.startMobSweep();
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onBlockBreak(BlockBreakEvent e) {
        if (this.spawnProtection.isProtected(e.getBlock().getLocation()) && !this.spawnProtection.isBypassing(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onBlockPlace(BlockPlaceEvent e) {
        if (this.spawnProtection.isProtected(e.getBlock().getLocation()) && !this.spawnProtection.isBypassing(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent e) {
        Block clicked = e.getClickedBlock();
        if (clicked == null) {
            return;
        }
        if (this.spawnProtection.isProtected(clicked.getLocation()) && !this.spawnProtection.isBypassing(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onPvP(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player)) {
            return;
        }
        if (!(e.getDamager() instanceof Player)) {
            return;
        }
        Player victim = (Player)e.getEntity();
        Player damager = (Player)e.getDamager();
        if (this.spawnProtection.isProtected(victim.getLocation()) && !this.spawnProtection.isBypassing(damager)) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onExplode(EntityExplodeEvent e) {
        e.blockList().removeIf(b -> this.spawnProtection.isProtected(b.getLocation()));
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onBlockExplode(BlockExplodeEvent e) {
        e.blockList().removeIf(b -> this.spawnProtection.isProtected(b.getLocation()));
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onMobSpawn(CreatureSpawnEvent e) {
        if (this.spawnProtection.isProtected(e.getLocation())) {
            e.setCancelled(true);
        }
    }

    private void startMobSweep() {
        Bukkit.getScheduler().runTaskTimer((Plugin)EconomyPlugin.getInstance(), () -> {
            for (World w : Bukkit.getWorlds()) {
                for (Entity entity : w.getEntities()) {
                    if (!(entity instanceof LivingEntity) || entity instanceof Player || !this.spawnProtection.isProtected(entity.getLocation())) continue;
                    entity.remove();
                }
            }
        }, 10L, 10L);
    }
}
