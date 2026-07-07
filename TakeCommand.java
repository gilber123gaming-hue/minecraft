package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.RankManager;
import java.util.Arrays;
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

public class TakeCommand
implements CommandExecutor,
TabCompleter {
    private final EconomyManager economy;
    private final RankManager rankManager;

    public TakeCommand(EconomyManager economy, RankManager rankManager) {
        this.economy = economy;
        this.rankManager = rankManager;
    }

    private boolean hasPermission(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return true;
        }
        UUID uuid = ((Player)sender).getUniqueId();
        RankManager.Rank rank = this.rankManager.getRank(uuid);
        return rank == RankManager.Rank.OWNER || rank == RankManager.Rank.CO_OWNER || rank == RankManager.Rank.SR_MOD;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!this.hasPermission(sender)) {
            return Collections.emptyList();
        }
        return null;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        double amount;
        if (!this.hasPermission(sender)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Unknown command.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /take <player> <amount>");
            return true;
        }
        try {
            amount = Double.parseDouble((String)args[1]);
        }
        catch (NumberFormatException e) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Invalid amount!");
            return true;
        }
        if (amount <= 0.0) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Amount must be positive!");
            return true;
        }
        Player target = Bukkit.getPlayer((String)args[0]);
        if (target != null) {
            double current = this.economy.getBalance(target);
            double taken = Math.min((double)amount, (double)current);
            this.economy.withdraw(target, taken);
            sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Took " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(taken) + String.valueOf((Object)ChatColor.GREEN) + " from " + String.valueOf((Object)ChatColor.WHITE) + target.getName() + String.valueOf((Object)ChatColor.GREEN) + " | Their balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(this.economy.getBalance(target)));
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + "\u26a0 " + this.economy.format(taken) + " was taken from your balance by staff.");
            EconomyPlugin.getInstance().getScoreboardManager().updateScoreboard(target);
            return true;
        }
        OfflinePlayer offline = (OfflinePlayer)Arrays.stream((Object[])Bukkit.getOfflinePlayers()).filter(p -> p.getName() != null && p.getName().equalsIgnoreCase(args[0])).findFirst().orElse(null);
        if (offline == null || offline.getName() == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found: " + args[0]);
            return true;
        }
        UUID uuid = offline.getUniqueId();
        double current = this.economy.getBalanceByUUID(uuid);
        double taken = Math.min((double)amount, (double)current);
        this.economy.withdrawByUUID(uuid, taken);
        sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Took " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(taken) + String.valueOf((Object)ChatColor.GREEN) + " from " + String.valueOf((Object)ChatColor.WHITE) + offline.getName() + String.valueOf((Object)ChatColor.GRAY) + " (offline)" + String.valueOf((Object)ChatColor.GREEN) + " | Their balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(this.economy.getBalanceByUUID(uuid)));
        return true;
    }
}
