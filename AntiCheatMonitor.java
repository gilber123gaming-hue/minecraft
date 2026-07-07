package com.economy.plugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

/**
 * Lightweight suspicion monitor.
 *
 * This intentionally does NOT try to be a full anticheat (movement/fly/reach/nuker/etc).
 * It only looks for patterns associated with three specific categories staff asked for:
 *   - X-Ray (finding valuable ore with no legitimate exposure)
 *   - ESP / wallhack (precisely tracking a player that isn't visible)
 *   - Macros / autoclickers (mechanically consistent click timing)
 *
 * All of these are heuristics. None of them are proof on their own - they exist to
 * populate /sus so staff can go look, not to auto-convict anyone.
 */
public class AntiCheatMonitor implements Listener {

    private final Map<UUID, PlayerData> data = new HashMap<>();
    private final Map<UUID, List<SusFlag>> flags = new HashMap<>();
    private final Map<UUID, Integer> totalVl = new HashMap<>();
    private final RankManager rankManager;

    private static final int AUTO_FLAG_VL = 120;

    // Ores worth checking for "blind" (no exposed face) discovery.
    private static final Material[] VALUABLE_ORES = new Material[]{
            Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
            Material.ANCIENT_DEBRIS,
            Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
            Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE, Material.NETHER_GOLD_ORE
    };

    private static final BlockFace[] CARDINAL_FACES = new BlockFace[]{
            BlockFace.UP, BlockFace.DOWN, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
    };

    public AntiCheatMonitor(RankManager rankManager) {
        this.rankManager = rankManager;
        this.startChecks();
    }

    private PlayerData getData(UUID uuid) {
        return this.data.computeIfAbsent(uuid, k -> new PlayerData());
    }

    private void startChecks() {
        // ESP / wallhack scan: look for players whose aim is locked precisely onto
        // someone they can't actually see.
        Bukkit.getScheduler().runTaskTimer(EconomyPlugin.getInstance(), () -> {
            List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
            for (Player p : online) {
                if (this.isExempt(p)) continue;
                this.checkEsp(p, online);
            }
        }, 20L, 10L);

        // Slowly decay VL so old, stale suspicion doesn't linger forever.
        Bukkit.getScheduler().runTaskTimer(EconomyPlugin.getInstance(), () -> {
            for (UUID uuid : this.totalVl.keySet()) {
                this.totalVl.merge(uuid, -5, Integer::sum);
                if (this.totalVl.get(uuid) < 0) {
                    this.totalVl.put(uuid, 0);
                }
            }
        }, 600L, 600L);
    }

    // ---------------------------------------------------------------
    // X-Ray: valuable ore mined with no naturally-exposed face nearby.
    // A legitimate miner almost always breaks into a cave/tunnel wall and
    // exposes ore before mining it directly; someone beelining straight to
    // ore buried in solid stone repeatedly is a strong xray signal.
    // ---------------------------------------------------------------
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        Player player = e.getPlayer();
        if (this.isExempt(player)) {
            return;
        }
        Block block = e.getBlock();
        if (!this.isValuableOre(block.getType())) {
            return;
        }
        int exposedFaces = 0;
        for (BlockFace face : CARDINAL_FACES) {
            Material neighbor = block.getRelative(face).getType();
            if (neighbor.isAir() || neighbor == Material.WATER || neighbor == Material.LAVA) {
                exposedFaces++;
            }
        }
        UUID uuid = player.getUniqueId();
        PlayerData pd = this.getData(uuid);
        long now = System.currentTimeMillis();
        if (now - pd.oreWindowStart > 900000L) { // 15 minute rolling window
            pd.blindOreCount = 0;
            pd.oreWindowStart = now;
        }
        if (exposedFaces == 0) {
            pd.blindOreCount++;
            if (pd.blindOreCount >= 3) {
                this.flag(player, "Possible X-Ray",
                        "Mined " + this.prettyName(block.getType()) + " fully enclosed in stone (" + pd.blindOreCount + " blind finds recently)",
                        3);
                this.addVl(uuid, 20);
                pd.blindOreCount = 0;
                pd.oreWindowStart = now;
            }
        }
    }

    // ---------------------------------------------------------------
    // Macro / autoclicker: real human clicking has natural jitter in the
    // gaps between clicks. A macro or autoclicker tends to hit with
    // suspiciously uniform timing (very low standard deviation) at a
    // sustained fast rate.
    // ---------------------------------------------------------------
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player)) {
            return;
        }
        Player attacker = (Player) e.getDamager();
        if (this.isExempt(attacker)) {
            return;
        }
        UUID uuid = attacker.getUniqueId();
        PlayerData pd = this.getData(uuid);
        long now = System.currentTimeMillis();
        if (pd.lastHitTime > 0L) {
            long interval = now - pd.lastHitTime;
            // Ignore huge gaps (player stopped and started swinging again).
            if (interval > 0L && interval < 2000L) {
                pd.recentIntervals.add(interval);
                if (pd.recentIntervals.size() > 12) {
                    pd.recentIntervals.remove(0);
                }
            }
        }
        pd.lastHitTime = now;
        if (pd.recentIntervals.size() >= 10) {
            double mean = pd.recentIntervals.stream().mapToLong(Long::longValue).average().orElse(0.0);
            double variance = pd.recentIntervals.stream()
                    .mapToDouble(v -> (v - mean) * (v - mean))
                    .average().orElse(0.0);
            double stdDev = Math.sqrt(variance);
            // Fast (< ~180ms average, i.e. > ~5.5 CPS) AND mechanically consistent (< 10ms stddev).
            if (mean < 180.0 && stdDev < 10.0) {
                double cps = 1000.0 / mean;
                this.flag(attacker, "Possible Macro / Autoclicker",
                        String.format("%.1f CPS with only %.1fms timing variance (very mechanical)", cps, stdDev),
                        3);
                this.addVl(uuid, 20);
                pd.recentIntervals.clear();
            }
        }
    }

    // ---------------------------------------------------------------
    // ESP / wallhack: sustained, pinpoint-precise aim toward a player who
    // is not actually visible (line of sight blocked). A brief coincidental
    // glance isn't enough - this requires several consecutive checks in a
    // row locked onto the same hidden target.
    // ---------------------------------------------------------------
    private void checkEsp(Player player, List<Player> online) {
        UUID uuid = player.getUniqueId();
        PlayerData pd = this.getData(uuid);
        Vector direction = player.getEyeLocation().getDirection();

        Player bestTarget = null;
        double bestAngle = Double.MAX_VALUE;

        for (Player other : online) {
            if (other.getUniqueId().equals(uuid)) continue;
            if (!other.getWorld().equals(player.getWorld())) continue;
            if (this.isStaff(other)) continue; // don't fingerprint staff positions
            double distance = player.getEyeLocation().distance(other.getEyeLocation());
            if (distance < 4.0 || distance > 50.0) continue;
            if (player.hasLineOfSight(other)) continue; // visible normally - not suspicious

            Vector toTarget = other.getEyeLocation().toVector().subtract(player.getEyeLocation().toVector()).normalize();
            double angleDeg = Math.toDegrees(direction.angle(toTarget));
            if (angleDeg < 4.0 && angleDeg < bestAngle) {
                bestAngle = angleDeg;
                bestTarget = other;
            }
        }

        if (bestTarget != null) {
            if (bestTarget.getUniqueId().equals(pd.espLockTarget)) {
                pd.espLockTicks++;
            } else {
                pd.espLockTarget = bestTarget.getUniqueId();
                pd.espLockTicks = 1;
            }
            if (pd.espLockTicks >= 6) { // ~3 seconds of sustained through-wall lock
                this.flag(player, "Possible ESP / Wallhack",
                        "Aim locked within " + String.format("%.1f", bestAngle) + "\u00b0 of " + bestTarget.getName()
                                + " with no line of sight for " + (pd.espLockTicks * 10 / 20) + "s",
                        3);
                this.addVl(uuid, 20);
                pd.espLockTicks = 0;
                pd.espLockTarget = null;
            }
        } else {
            pd.espLockTarget = null;
            pd.espLockTicks = 0;
        }
    }

    private boolean isValuableOre(Material type) {
        for (Material m : VALUABLE_ORES) {
            if (m == type) return true;
        }
        return false;
    }

    private String prettyName(Material m) {
        String[] parts = m.name().toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }

    private void addVl(UUID uuid, int amount) {
        int vl = this.totalVl.merge(uuid, amount, Integer::sum);
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) {
            return;
        }
        if (vl == 40) {
            this.alertStaff(ChatColor.YELLOW + "\u26a0 [AC] " + player.getName() + " VL 40 - worth watching. Use /sus");
        } else if (vl == 80) {
            this.alertStaff(ChatColor.GOLD + "\u26a0\u26a0 [AC] " + player.getName() + " VL 80 - very suspicious! Use /sus");
        } else if (vl >= AUTO_FLAG_VL) {
            this.alertStaff(ChatColor.RED + "\u26d4 [AC] " + player.getName() + " VL " + vl + " - HIGHLY LIKELY CHEATING. Use /sus to catch them!");
            this.flag(player, "HIGH CONFIDENCE", "VL " + vl + " exceeded threshold " + AUTO_FLAG_VL, 3);
            this.totalVl.put(uuid, 60);
        }
    }

    public void flag(Player player, String reason, String detail, int severity) {
        UUID uuid = player.getUniqueId();
        SusFlag flag = new SusFlag(player.getName(), uuid, reason, detail, severity);
        this.flags.computeIfAbsent(uuid, k -> new ArrayList<>()).add(flag);
        if (severity >= 2) {
            String col = severity == 3 ? ChatColor.RED.toString() : ChatColor.YELLOW.toString();
            this.alertStaff(col + "\u26a0 [AC] " + ChatColor.WHITE + player.getName() + ChatColor.GRAY + " | " + reason + ": " + detail
                    + " \u00a77(VL:" + this.totalVl.getOrDefault(uuid, 0) + ")");
        }
    }

    public void addManualFlag(String playerName, UUID uuid, String reason) {
        SusFlag flag = new SusFlag(playerName, uuid, "Manual Flag", reason, 2);
        this.flags.computeIfAbsent(uuid, k -> new ArrayList<>()).add(flag);
        this.addVl(uuid, 15);
    }

    private void alertStaff(String msg) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!this.isStaff(p)) continue;
            p.sendMessage(msg);
        }
    }

    public Map<UUID, List<SusFlag>> getAllFlags() {
        return this.flags;
    }

    public List<SusFlag> getFlags(UUID uuid) {
        return this.flags.getOrDefault(uuid, new ArrayList<>());
    }

    public void clearFlags(UUID uuid) {
        this.flags.remove(uuid);
        this.totalVl.put(uuid, 0);
    }

    public int getFlagCount(UUID uuid) {
        return this.getFlags(uuid).size();
    }

    public int getVl(UUID uuid) {
        return this.totalVl.getOrDefault(uuid, 0);
    }

    private boolean isExempt(Player player) {
        if (player.isOp()) {
            return true;
        }
        if (player.getGameMode() == GameMode.CREATIVE) {
            return true;
        }
        if (player.getGameMode() == GameMode.SPECTATOR) {
            return true;
        }
        return this.isStaff(player);
    }

    private boolean isStaff(Player player) {
        RankManager.Rank rank = this.rankManager.getRank(player.getUniqueId());
        return rank == RankManager.Rank.OWNER || rank == RankManager.Rank.CO_OWNER
                || rank == RankManager.Rank.SR_MOD || rank == RankManager.Rank.MOD
                || rank == RankManager.Rank.HELPER;
    }

    private static class PlayerData {
        // macro/autoclicker tracking
        long lastHitTime;
        List<Long> recentIntervals = new ArrayList<>();

        // xray tracking
        int blindOreCount;
        long oreWindowStart;

        // esp tracking
        UUID espLockTarget;
        int espLockTicks;
    }

    public static class SusFlag {
        public final String playerName;
        public final UUID uuid;
        public final String reason;
        public final String detail;
        public final long timestamp;
        public final int severity;

        public SusFlag(String playerName, UUID uuid, String reason, String detail, int severity) {
            this.playerName = playerName;
            this.uuid = uuid;
            this.reason = reason;
            this.detail = detail;
            this.timestamp = System.currentTimeMillis();
            this.severity = severity;
        }
    }
}
