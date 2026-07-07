package com.economy.plugin;

import com.economy.plugin.SpawnProtectionManager;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class CombatManager
implements Listener {
    private static final long COMBAT_DURATION_MS = 10000L;
    private final Map<UUID, Long> combatExpiry = new HashMap();
    private final SpawnProtectionManager spawnProtection;

    public CombatManager(SpawnProtectionManager spawnProtection) {
        this.spawnProtection = spawnProtection;
    }

    public boolean isInCombat(Player player) {
        Long expires = (Long)this.combatExpiry.get((Object)player.getUniqueId());
        if (expires == null) {
            return false;
        }
        if (System.currentTimeMillis() > expires) {
            this.combatExpiry.remove((Object)player.getUniqueId());
            return false;
        }
        return true;
    }

    public void tag(Player player) {
        this.combatExpiry.put((Object)player.getUniqueId(), (Object)(System.currentTimeMillis() + 10000L));
    }

    public long getSecondsLeft(Player player) {
        Long expires = (Long)this.combatExpiry.get((Object)player.getUniqueId());
        if (expires == null) {
            return 0L;
        }
        long msLeft = expires - System.currentTimeMillis();
        return Math.max((long)0L, (long)((msLeft + 999L) / 1000L));
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onDamage(EntityDamageByEntityEvent e) {
        Projectile proj;
        if (!(e.getEntity() instanceof Player)) {
            return;
        }
        Player victim = (Player)e.getEntity();
        Player attacker = null;
        if (e.getDamager() instanceof Player) {
            attacker = (Player)e.getDamager();
        } else if (e.getDamager() instanceof Projectile && (proj = (Projectile)e.getDamager()).getShooter() instanceof Player) {
            attacker = (Player)proj.getShooter();
        }
        if (attacker == null || attacker.equals((Object)victim)) {
            return;
        }
        this.tag(victim);
        this.tag(attacker);
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onMove(PlayerMoveEvent e) {
        if (e.getTo() == null) {
            return;
        }
        if (e.getFrom().getBlockX() == e.getTo().getBlockX() && e.getFrom().getBlockY() == e.getTo().getBlockY() && e.getFrom().getBlockZ() == e.getTo().getBlockZ()) {
            return;
        }
        Player player = e.getPlayer();
        if (!this.isInCombat(player)) {
            return;
        }
        if (this.spawnProtection.isProtected(e.getTo()) && !this.spawnProtection.isProtected(e.getFrom())) {
            e.setCancelled(true);
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot enter spawn while in combat!");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        this.combatExpiry.remove((Object)e.getPlayer().getUniqueId());
    }
}
