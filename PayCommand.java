package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import java.util.Arrays;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PayCommand
implements CommandExecutor {
    private final EconomyManager economy;

    public PayCommand(EconomyManager economy) {
        this.economy = economy;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        double amount;
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /pay <player> <amount>");
            return true;
        }
        Player from = (Player)sender;
        try {
            amount = Double.parseDouble((String)args[1]);
        }
        catch (NumberFormatException e) {
            from.sendMessage(String.valueOf((Object)ChatColor.RED) + "Invalid amount: " + args[1]);
            return true;
        }
        if (amount <= 0.0) {
            from.sendMessage(String.valueOf((Object)ChatColor.RED) + "Amount must be positive!");
            return true;
        }
        Player to = Bukkit.getPlayer((String)args[0]);
        if (to != null) {
            if (to.equals((Object)from)) {
                from.sendMessage(String.valueOf((Object)ChatColor.RED) + "You can't pay yourself!");
                return true;
            }
            if (!this.economy.withdraw(from, amount)) {
                from.sendMessage(String.valueOf((Object)ChatColor.RED) + "You don't have enough money! Balance: " + this.economy.format(this.economy.getBalance(from)));
                return true;
            }
            this.economy.addBalance(to, amount);
            from.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Paid " + String.valueOf((Object)ChatColor.WHITE) + to.getName() + String.valueOf((Object)ChatColor.GREEN) + " " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(amount) + String.valueOf((Object)ChatColor.GREEN) + " | Balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(this.economy.getBalance(from)));
            to.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Received " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(amount) + String.valueOf((Object)ChatColor.GREEN) + " from " + String.valueOf((Object)ChatColor.WHITE) + from.getName() + String.valueOf((Object)ChatColor.GREEN) + " | Balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(this.economy.getBalance(to)));
            return true;
        }
        OfflinePlayer offline = (OfflinePlayer)Arrays.stream((Object[])Bukkit.getOfflinePlayers()).filter(p -> p.getName() != null && p.getName().equalsIgnoreCase(args[0])).findFirst().orElse(null);
        if (offline == null || offline.getName() == null) {
            from.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found: " + args[0]);
            return true;
        }
        if (offline.getUniqueId().equals((Object)from.getUniqueId())) {
            from.sendMessage(String.valueOf((Object)ChatColor.RED) + "You can't pay yourself!");
            return true;
        }
        if (!this.economy.withdraw(from, amount)) {
            from.sendMessage(String.valueOf((Object)ChatColor.RED) + "You don't have enough money! Balance: " + this.economy.format(this.economy.getBalance(from)));
            return true;
        }
        this.economy.addPendingPayment(offline.getUniqueId(), amount);
        from.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Paid " + String.valueOf((Object)ChatColor.WHITE) + offline.getName() + String.valueOf((Object)ChatColor.GRAY) + " (offline)" + String.valueOf((Object)ChatColor.GREEN) + " " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(amount) + String.valueOf((Object)ChatColor.GREEN) + " | Balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(this.economy.getBalance(from)));
        from.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "They will receive it when they log on.");
        return true;
    }
}
