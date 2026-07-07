package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.RTPCommand;
import com.economy.plugin.SpawnCommand;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public class WagerManager
implements Listener {
    private final EconomyManager economy;
    private final Map<UUID, WagerRequest> pendingRequests = new HashMap();
    private final Map<UUID, Duel> activeDuels = new HashMap();
    private final Map<UUID, Long> lastBoundaryWarning = new HashMap();

    public WagerManager(EconomyManager economy) {
        this.economy = economy;
    }

    public boolean isInDuel(Player player) {
        return this.activeDuels.containsKey((Object)player.getUniqueId());
    }

    public void sendRequest(Player from, Player to, double amount) {
        this.cancelRequest(from.getUniqueId());
        WagerRequest req = new WagerRequest(from.getUniqueId(), to.getUniqueId(), amount);
        this.pendingRequests.put((Object)from.getUniqueId(), (Object)req);
        req.expireTask = Bukkit.getScheduler().runTaskLater((Plugin)EconomyPlugin.getInstance(), () -> {
            if (this.pendingRequests.remove((Object)from.getUniqueId()) != null) {
                from.sendMessage(String.valueOf((Object)ChatColor.RED) + "Your wager request to " + to.getName() + " expired.");
                if (to.isOnline()) {
                    to.sendMessage(String.valueOf((Object)ChatColor.RED) + "Wager request from " + from.getName() + " expired.");
                }
            }
        }, 600L);
        from.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Sent a wager of " + String.valueOf((Object)ChatColor.GOLD) + this.economy.format(amount) + String.valueOf((Object)ChatColor.YELLOW) + " to " + String.valueOf((Object)ChatColor.WHITE) + to.getName());
        to.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2694 " + from.getName() + " wants to wager " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(amount) + String.valueOf((Object)ChatColor.GOLD) + " on a 1v1 duel!");
        to.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Type /wageraccept to accept, or /wagerdeny to decline.");
    }

    public void acceptRequest(Player target) {
        WagerRequest req = null;
        for (WagerRequest r : this.pendingRequests.values()) {
            if (!r.to.equals((Object)target.getUniqueId())) continue;
            req = r;
            break;
        }
        if (req == null) {
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + "You have no pending wager requests!");
            return;
        }
        Player challenger = Bukkit.getPlayer((UUID)req.from);
        if (challenger == null || !challenger.isOnline()) {
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + "That player is no longer online!");
            this.cancelRequest(req.from);
            return;
        }
        if (this.isInDuel(challenger) || this.isInDuel(target)) {
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + "One of you is already in a duel!");
            this.cancelRequest(req.from);
            return;
        }
        if (this.economy.getBalance(challenger) < req.amount) {
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + challenger.getName() + " no longer has enough money for this wager!");
            this.cancelRequest(req.from);
            return;
        }
        if (this.economy.getBalance(target) < req.amount) {
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + "You don't have enough money for this wager! Need " + this.economy.format(req.amount));
            return;
        }
        this.economy.withdraw(challenger, req.amount);
        this.economy.withdraw(target, req.amount);
        this.cancelRequest(req.from);
        challenger.sendMessage(String.valueOf((Object)ChatColor.GREEN) + target.getName() + " accepted your wager! Teleporting you both...");
        target.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "You accepted the wager! Teleporting you both...");
        this.startDuel(challenger, target, req.amount);
    }

    public void denyRequest(Player target) {
        UUID fromUUID = null;
        for (WagerRequest r : this.pendingRequests.values()) {
            if (!r.to.equals((Object)target.getUniqueId())) continue;
            fromUUID = r.from;
            break;
        }
        if (fromUUID == null) {
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + "You have no pending wager requests!");
            return;
        }
        Player challenger = Bukkit.getPlayer(fromUUID);
        this.cancelRequest(fromUUID);
        target.sendMessage(String.valueOf((Object)ChatColor.RED) + "Wager declined.");
        if (challenger != null && challenger.isOnline()) {
            challenger.sendMessage(String.valueOf((Object)ChatColor.RED) + target.getName() + " declined your wager.");
        }
    }

    private void cancelRequest(UUID fromUUID) {
        WagerRequest req = (WagerRequest)this.pendingRequests.remove((Object)fromUUID);
        if (req != null && req.expireTask != null) {
            req.expireTask.cancel();
        }
    }

    private void startDuel(Player p1, Player p2, double amount) {
        World world = Bukkit.getWorld((String)"world");
        if (world == null) {
            world = (World)Bukkit.getWorlds().get(0);
        }
        World overworld = world;
        p1.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Finding an arena...");
        p2.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Finding an arena...");
        Bukkit.getScheduler().runTaskAsynchronously((Plugin)EconomyPlugin.getInstance(), () -> {
            Random rand = new Random();
            int range = 10000;
            int minRange = 1000;
            Location found = null;
            for (int attempt = 0; attempt < 50; ++attempt) {
                int z;
                int x = (rand.nextInt(range - minRange) + minRange) * (rand.nextBoolean() ? 1 : -1);
                Location loc = RTPCommand.findOverworldSafe(overworld, x, z = (rand.nextInt(range - minRange) + minRange) * (rand.nextBoolean() ? 1 : -1));
                if (loc == null) continue;
                found = loc;
                break;
            }
            Location center = found;
            Bukkit.getScheduler().runTask((Plugin)EconomyPlugin.getInstance(), () -> {
                if (center == null) {
                    p1.sendMessage(String.valueOf((Object)ChatColor.RED) + "Could not find a safe arena! Wager cancelled, refunding both.");
                    p2.sendMessage(String.valueOf((Object)ChatColor.RED) + "Could not find a safe arena! Wager cancelled, refunding both.");
                    this.economy.addBalance(p1, amount);
                    this.economy.addBalance(p2, amount);
                    return;
                }
                Duel duel = new Duel(p1.getUniqueId(), p2.getUniqueId(), amount, center, 50);
                this.activeDuels.put((Object)p1.getUniqueId(), (Object)duel);
                this.activeDuels.put((Object)p2.getUniqueId(), (Object)duel);
                Location p2Spot = center.clone().add(5.0, 0.0, 5.0);
                center.getChunk();
                p2Spot.getChunk();
                p1.teleport(center);
                p2.teleport(p2Spot);
                p1.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2694 The duel has begun! Kill " + p2.getName() + " to win " + this.economy.format(amount) + "!");
                p2.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2694 The duel has begun! Kill " + p1.getName() + " to win " + this.economy.format(amount) + "!");
                Bukkit.broadcastMessage((String)(String.valueOf((Object)ChatColor.GOLD) + "\u2694 " + p1.getName() + " and " + p2.getName() + " are duking it out for " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(amount) + String.valueOf((Object)ChatColor.GOLD) + "!"));
            });
        });
    }

    private void endDuel(Duel duel, Player winner, Player loser, String reason) {
        this.activeDuels.remove((Object)duel.player1);
        this.activeDuels.remove((Object)duel.player2);
        this.economy.addBalance(winner, duel.amount * 2.0);
        if (winner.isOnline()) {
            winner.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2694 You won the duel" + reason + "! You received " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(duel.amount) + String.valueOf((Object)ChatColor.GREEN) + "!");
            SpawnCommand.tpToSpawn(winner);
            EconomyPlugin.getInstance().getScoreboardManager().updateScoreboard(winner);
        }
        if (loser != null && loser.isOnline()) {
            loser.sendMessage(String.valueOf((Object)ChatColor.RED) + "\u2694 You lost the duel and " + this.economy.format(duel.amount) + "!");
            SpawnCommand.tpToSpawn(loser);
        }
        Bukkit.broadcastMessage((String)(String.valueOf((Object)ChatColor.GOLD) + "\u2694 " + winner.getName() + " won a " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(duel.amount) + String.valueOf((Object)ChatColor.GOLD) + " duel" + reason + "!"));
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent e) {
        Player dead = e.getEntity();
        Duel duel = (Duel)this.activeDuels.get((Object)dead.getUniqueId());
        if (duel == null) {
            return;
        }
        Player winner = Bukkit.getPlayer((UUID)duel.other(dead.getUniqueId()));
        if (winner == null) {
            return;
        }
        this.endDuel(duel, winner, dead, "");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Duel duel = (Duel)this.activeDuels.get((Object)e.getPlayer().getUniqueId());
        if (duel == null) {
            return;
        }
        Player winner = Bukkit.getPlayer((UUID)duel.other(e.getPlayer().getUniqueId()));
        if (winner == null) {
            this.activeDuels.remove((Object)duel.player1);
            this.activeDuels.remove((Object)duel.player2);
            this.economy.addBalanceByUUID(duel.player1, duel.amount);
            this.economy.addBalanceByUUID(duel.player2, duel.amount);
            return;
        }
        this.endDuel(duel, winner, null, " (opponent disconnected)");
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onMove(PlayerMoveEvent e) {
        if (e.getTo() == null) {
            return;
        }
        Duel duel = (Duel)this.activeDuels.get((Object)e.getPlayer().getUniqueId());
        if (duel == null) {
            return;
        }
        if (!duel.isInsideBounds(e.getTo())) {
            e.setCancelled(true);
            this.warnBoundary(e.getPlayer());
        }
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onTeleport(PlayerTeleportEvent e) {
        if (e.getTo() == null) {
            return;
        }
        Duel duel = (Duel)this.activeDuels.get((Object)e.getPlayer().getUniqueId());
        if (duel == null) {
            return;
        }
        if (!duel.isInsideBounds(e.getTo())) {
            e.setCancelled(true);
            this.warnBoundary(e.getPlayer());
        }
    }

    private void warnBoundary(Player player) {
        long now = System.currentTimeMillis();
        Long last = (Long)this.lastBoundaryWarning.get((Object)player.getUniqueId());
        if (last == null || now - last > 3000L) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot leave the arena until the duel ends!");
            this.lastBoundaryWarning.put((Object)player.getUniqueId(), (Object)now);
        }
    }

    public static class WagerRequest {
        public final UUID from;
        public final UUID to;
        public final double amount;
        public BukkitTask expireTask;

        public WagerRequest(UUID from, UUID to, double amount) {
            this.from = from;
            this.to = to;
            this.amount = amount;
        }
    }

    public static class Duel {
        public final UUID player1;
        public final UUID player2;
        public final double amount;
        public final Location center;
        public final int halfSize;
        public final World world;

        public Duel(UUID player1, UUID player2, double amount, Location center, int halfSize) {
            this.player1 = player1;
            this.player2 = player2;
            this.amount = amount;
            this.center = center;
            this.halfSize = halfSize;
            this.world = center.getWorld();
        }

        public UUID other(UUID uuid) {
            return uuid.equals((Object)this.player1) ? this.player2 : this.player1;
        }

        public boolean isInsideBounds(Location loc) {
            if (loc.getWorld() == null || !loc.getWorld().equals((Object)this.world)) {
                return false;
            }
            double dx = Math.abs((double)(loc.getX() - this.center.getX()));
            double dz = Math.abs((double)(loc.getZ() - this.center.getZ()));
            return dx <= (double)this.halfSize && dz <= (double)this.halfSize;
        }
    }
}
