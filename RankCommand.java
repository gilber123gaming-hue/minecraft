package com.economy.plugin;

import com.economy.plugin.RankManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class RankCommand
implements CommandExecutor {
    private final RankManager rankManager;

    public RankCommand(RankManager rankManager) {
        this.rankManager = rankManager;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        RankManager.Rank rank;
        if (!(sender.hasPermission("economy.admin") || sender instanceof Player && ((Player)sender).isOp())) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "No permission.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /rank-give <player> <rank> [duration]");
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /rank-remove <player>");
            sender.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Ranks: OWNER, CO_OWNER, SR_MOD, MOD, HELPER, TURBO_PLUS, MEDIA");
            sender.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Duration examples: 7d, 30d, 1y, lifetime");
            return true;
        }
        if (label.equalsIgnoreCase("rank-remove")) {
            OfflinePlayer target = Bukkit.getOfflinePlayer((String)args[0]);
            if (target == null) {
                sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found!");
                return true;
            }
            this.rankManager.removeRank(target.getUniqueId());
            sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Removed rank from " + target.getName());
            if (target.isOnline()) {
                ((Player)target).sendMessage(String.valueOf((Object)ChatColor.RED) + "Your rank has been removed.");
            }
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /rank-give <player> <rank> [duration]");
            return true;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer((String)args[0]);
        if (target == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found!");
            return true;
        }
        try {
            rank = RankManager.Rank.valueOf(args[1].toUpperCase().replace((CharSequence)"-", (CharSequence)"_").replace((CharSequence)"+", (CharSequence)"_PLUS"));
        }
        catch (IllegalArgumentException e) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Invalid rank! Options: OWNER, CO_OWNER, SR_MOD, MOD, HELPER, TURBO_PLUS, MEDIA");
            return true;
        }
        if (rank == RankManager.Rank.DEFAULT) {
            this.rankManager.removeRank(target.getUniqueId());
            sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Reset " + target.getName() + " to default rank.");
            return true;
        }
        String durationStr = args.length >= 3 ? args[2] : "lifetime";
        long expiresAt = RankManager.parseDuration(durationStr);
        this.rankManager.setRank(target.getUniqueId(), rank, expiresAt);
        String expiry = RankManager.formatExpiry(expiresAt);
        sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Gave " + String.valueOf((Object)ChatColor.WHITE) + target.getName() + String.valueOf((Object)ChatColor.GREEN) + " the " + rank.prefix + String.valueOf((Object)ChatColor.GREEN) + " rank for " + expiry);
        if (target.isOnline()) {
            Player onlineTarget = (Player)target;
            onlineTarget.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "You have been given the " + rank.prefix + String.valueOf((Object)ChatColor.GREEN) + " rank for " + expiry + "!");
        }
        return true;
    }
}
