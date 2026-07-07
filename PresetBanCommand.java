package com.economy.plugin;

import com.economy.plugin.PunishmentManager;
import com.economy.plugin.RankManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class PresetBanCommand
implements CommandExecutor,
TabCompleter {
    private final PunishmentManager punishments;
    private final RankManager rankManager;
    private static final Map<String, long[]> PRESETS = new LinkedHashMap();
    private static final Map<String, String> PRESET_DISPLAY = new LinkedHashMap();

    public PresetBanCommand(PunishmentManager punishments, RankManager rankManager) {
        this.punishments = punishments;
        this.rankManager = rankManager;
    }

    private boolean hasPermission(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return true;
        }
        UUID uuid = ((Player)sender).getUniqueId();
        RankManager.Rank rank = this.rankManager.getRank(uuid);
        return rank == RankManager.Rank.OWNER || rank == RankManager.Rank.CO_OWNER || rank == RankManager.Rank.SR_MOD || rank == RankManager.Rank.MOD;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!this.hasPermission(sender)) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return new ArrayList((Collection)Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()));
        }
        if (args.length == 2) {
            return new ArrayList((Collection)PRESETS.keySet());
        }
        return Collections.emptyList();
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!this.hasPermission(sender)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Unknown command.");
            return true;
        }
        if (args.length == 0) {
            this.showPresets(sender);
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /banpreset <player> <reason>");
            sender.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Reasons: " + String.join((CharSequence)", ", (Iterable)PRESETS.keySet()));
            return true;
        }
        OfflinePlayer target = this.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found.");
            return true;
        }
        String key = args[1].toLowerCase();
        long[] durations = (long[])PRESETS.get((Object)key);
        if (durations == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Unknown preset. Available: " + String.join((CharSequence)", ", (Iterable)PRESETS.keySet()));
            return true;
        }
        UUID uuid = target.getUniqueId();
        String reasonDisplay = (String)PRESET_DISPLAY.get((Object)key);
        int offence = this.punishments.getOffenceCount(uuid, key);
        int idx = Math.min((int)offence, (int)3);
        long duration = durations[idx];
        if (key.equals((Object)"banevasion") && duration < 0L) {
            long remaining;
            PunishmentManager.Ban existing = this.punishments.getBan(uuid);
            long l = remaining = existing != null && existing.expiresAt != -1L ? Math.max((long)0L, (long)(existing.expiresAt - System.currentTimeMillis())) : 0L;
            long extra = idx == 0 ? 1209600000L : (idx == 1 ? 2592000000L : 6048000000L);
            duration = remaining + extra;
        }
        String by = sender instanceof Player ? sender.getName() : "Console";
        PunishmentManager.Ban ban = this.punishments.ban(uuid, target.getName(), reasonDisplay, by, duration);
        String expires = duration == -1L ? "Permanent" : this.punishments.formatExpiry(ban.expiresAt);
        sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Banned " + String.valueOf((Object)ChatColor.WHITE) + target.getName() + String.valueOf((Object)ChatColor.GREEN) + " for " + String.valueOf((Object)ChatColor.YELLOW) + reasonDisplay + String.valueOf((Object)ChatColor.GREEN) + " | Duration: " + String.valueOf((Object)ChatColor.YELLOW) + expires + String.valueOf((Object)ChatColor.GREEN) + " | Offence #" + String.valueOf((Object)ChatColor.YELLOW) + ban.offenceCount);
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!this.hasPermission((CommandSender)p)) continue;
            p.sendMessage(String.valueOf((Object)ChatColor.DARK_RED) + "[BAN] " + String.valueOf((Object)ChatColor.WHITE) + target.getName() + String.valueOf((Object)ChatColor.GRAY) + " | " + reasonDisplay + " | " + expires + " | by " + by + " (offence #" + ban.offenceCount + ")");
        }
        return true;
    }

    private void showPresets(CommandSender sender) {
        sender.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501 Ban Presets (/banpreset <player> <key>) \u2501\u2501");
        for (Map.Entry entry : PRESET_DISPLAY.entrySet()) {
            long[] d = (long[])PRESETS.get(entry.getKey());
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + (String)entry.getKey() + String.valueOf((Object)ChatColor.GRAY) + " - " + (String)entry.getValue() + String.valueOf((Object)ChatColor.DARK_GRAY) + " [" + this.fmtD(d[0]) + " / " + this.fmtD(d[1]) + " / " + this.fmtD(d[2]) + " / " + this.fmtD(d[3]) + "]");
        }
    }

    private String fmtD(long ms) {
        if (ms == -1L) {
            return "perm";
        }
        if (ms < 0L) {
            return "rem+" + Math.abs((long)(ms / 86400000L)) + "d";
        }
        long d = ms / 86400000L;
        long h = ms % 86400000L / 3600000L;
        if (d > 0L) {
            return d + "d";
        }
        return h + "h";
    }

    private OfflinePlayer getPlayer(String name) {
        Player online = Bukkit.getPlayer((String)name);
        if (online != null) {
            return online;
        }
        for (OfflinePlayer p : Bukkit.getOfflinePlayers()) {
            if (p.getName() == null || !p.getName().equalsIgnoreCase(name)) continue;
            return p;
        }
        return null;
    }

    static {
        long h = 3600000L;
        long d = 86400000L;
        PRESETS.put((Object)"hacks", (Object)new long[]{7L * d, 21L * d, 45L * d, 70L * d});
        PRESETS.put((Object)"xray", (Object)new long[]{3L * d, 7L * d, 21L * d, 45L * d});
        PRESETS.put((Object)"exploit", (Object)new long[]{14L * d, 30L * d, 60L * d, 70L * d});
        PRESETS.put((Object)"lagmachine", (Object)new long[]{30L * d, 70L * d, 70L * d, 70L * d});
        PRESETS.put((Object)"banevasion", (Object)new long[]{-2L, -3L, -4L, 70L * d});
        PRESETS.put((Object)"alt", (Object)new long[]{14L * d, 30L * d, 70L * d, 70L * d});
        PRESETS.put((Object)"dox", (Object)new long[]{30L * d, 70L * d, 70L * d, 70L * d});
        PRESETS.put((Object)"harassment", (Object)new long[]{7L * d, 21L * d, 45L * d, 70L * d});
        PRESETS.put((Object)"advertising", (Object)new long[]{3L * d, 7L * d, 21L * d, 45L * d});
        PRESETS.put((Object)"spam", (Object)new long[]{12L * h, 1L * d, 3L * d, 7L * d});
        PRESETS.put((Object)"impersonation", (Object)new long[]{7L * d, 21L * d, 45L * d, 70L * d});
        PRESET_DISPLAY.put((Object)"hacks", (Object)"Hacked client / Cheats");
        PRESET_DISPLAY.put((Object)"xray", (Object)"X-Ray");
        PRESET_DISPLAY.put((Object)"exploit", (Object)"Exploiting bugs / Duping");
        PRESET_DISPLAY.put((Object)"lagmachine", (Object)"Lag machine / Crashing server");
        PRESET_DISPLAY.put((Object)"banevasion", (Object)"Ban evasion");
        PRESET_DISPLAY.put((Object)"alt", (Object)"Alt account to evade punishment");
        PRESET_DISPLAY.put((Object)"dox", (Object)"Doxxing");
        PRESET_DISPLAY.put((Object)"harassment", (Object)"Serious harassment / Hate speech");
        PRESET_DISPLAY.put((Object)"advertising", (Object)"Advertising other servers");
        PRESET_DISPLAY.put((Object)"spam", (Object)"Spam");
        PRESET_DISPLAY.put((Object)"impersonation", (Object)"Staff impersonation");
    }
}
