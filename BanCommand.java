package com.economy.plugin;

import com.economy.plugin.PunishmentManager;
import com.economy.plugin.RankManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class BanCommand
implements CommandExecutor,
TabCompleter {
    private final PunishmentManager punishments;
    private final RankManager rankManager;

    public BanCommand(PunishmentManager punishments, RankManager rankManager) {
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
        return null;
    }

    /*
     * Exception decompiling
     */
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.SwitchStringRewriter$TooOptimisticMatchException
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:1580986)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4198595)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4200357)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3554934)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3555056)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:907620)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4176904)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:524672)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3959296)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    private boolean handleBan(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /ban <player> <duration> [reason]");
            sender.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Duration examples: 7d, 12h, 30m, perm");
            return true;
        }
        OfflinePlayer target = this.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found.");
            return true;
        }
        String durationStr = args[1];
        long duration = durationStr.equalsIgnoreCase("perm") ? -1L : PunishmentManager.parseDuration(durationStr);
        String reason = args.length > 2 ? String.join((CharSequence)" ", (CharSequence[])((CharSequence[])Arrays.copyOfRange((Object[])args, (int)2, (int)args.length))) : "No reason provided";
        String by = sender instanceof Player ? sender.getName() : "Console";
        PunishmentManager.Ban ban = this.punishments.ban(target.getUniqueId(), target.getName(), reason, by, duration);
        String expires = duration == -1L ? "Permanent" : this.punishments.formatExpiry(ban.expiresAt);
        sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Banned " + String.valueOf((Object)ChatColor.WHITE) + target.getName() + String.valueOf((Object)ChatColor.GREEN) + " | Reason: " + String.valueOf((Object)ChatColor.YELLOW) + reason + String.valueOf((Object)ChatColor.GREEN) + " | Expires: " + String.valueOf((Object)ChatColor.YELLOW) + expires + String.valueOf((Object)ChatColor.GREEN) + " | Offence #" + String.valueOf((Object)ChatColor.YELLOW) + ban.offenceCount);
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!this.hasPermission((CommandSender)p)) continue;
            p.sendMessage(String.valueOf((Object)ChatColor.DARK_RED) + "[BAN] " + String.valueOf((Object)ChatColor.WHITE) + target.getName() + String.valueOf((Object)ChatColor.GRAY) + " banned by " + by + " for: " + reason + " (" + expires + ")");
        }
        return true;
    }

    private boolean handleUnban(CommandSender sender, String[] args) {
        if (args.length < 1) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /unban <player>");
            return true;
        }
        OfflinePlayer target = this.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found.");
            return true;
        }
        if (!this.punishments.isBanned(target.getUniqueId())) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + target.getName() + " is not banned.");
            return true;
        }
        this.punishments.unban(target.getUniqueId());
        sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Unbanned " + target.getName());
        return true;
    }

    private boolean handleBanList(CommandSender sender) {
        Collection<PunishmentManager.Ban> all = this.punishments.getAllBans();
        ArrayList active = new ArrayList();
        for (PunishmentManager.Ban b : all) {
            if (!b.isActive()) continue;
            active.add((Object)b);
        }
        if (active.isEmpty()) {
            sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "No active bans.");
            return true;
        }
        sender.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501 Active Bans (" + active.size() + ") \u2501\u2501");
        for (PunishmentManager.Ban b : active) {
            sender.sendMessage(String.valueOf((Object)ChatColor.WHITE) + b.playerName + String.valueOf((Object)ChatColor.GRAY) + " | " + b.reason + String.valueOf((Object)ChatColor.GRAY) + " | Expires: " + this.punishments.formatExpiry(b.expiresAt) + String.valueOf((Object)ChatColor.GRAY) + " | By: " + b.bannedBy);
        }
        return true;
    }

    private boolean handleCheckBan(CommandSender sender, String[] args) {
        if (args.length < 1) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /checkban <player>");
            return true;
        }
        OfflinePlayer target = this.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found.");
            return true;
        }
        PunishmentManager.Ban ban = this.punishments.getBan(target.getUniqueId());
        if (ban == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + target.getName() + " is not banned.");
        } else {
            sender.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501 Ban Info: " + target.getName() + " \u2501\u2501");
            sender.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Reason: " + String.valueOf((Object)ChatColor.WHITE) + ban.reason);
            sender.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Banned by: " + String.valueOf((Object)ChatColor.WHITE) + ban.bannedBy);
            sender.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Expires: " + String.valueOf((Object)ChatColor.WHITE) + this.punishments.formatExpiry(ban.expiresAt));
            sender.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Offence #: " + String.valueOf((Object)ChatColor.WHITE) + ban.offenceCount);
        }
        return true;
    }

    private OfflinePlayer getPlayer(String name) {
        OfflinePlayer[] offline;
        Player online = Bukkit.getPlayer((String)name);
        if (online != null) {
            return online;
        }
        for (OfflinePlayer p : offline = Bukkit.getOfflinePlayers()) {
            if (p.getName() == null || !p.getName().equalsIgnoreCase(name)) continue;
            return p;
        }
        return null;
    }
}
