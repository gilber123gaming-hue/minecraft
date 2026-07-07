package com.economy.plugin;

import com.economy.plugin.AuctionHouse;
import com.economy.plugin.EconomyManager;
import com.economy.plugin.WagerManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class WagerCommand
implements CommandExecutor,
TabCompleter {
    private final EconomyManager economy;
    private final WagerManager wagerManager;

    public WagerCommand(EconomyManager economy, WagerManager wagerManager) {
        this.economy = economy;
        this.wagerManager = wagerManager;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        if (label.equalsIgnoreCase("wageraccept")) {
            this.wagerManager.acceptRequest(player);
            return true;
        }
        if (label.equalsIgnoreCase("wagerdeny")) {
            this.wagerManager.denyRequest(player);
            return true;
        }
        if (this.wagerManager.isInDuel(player)) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You are already in a duel!");
            return true;
        }
        if (args.length < 2) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Usage: /wager <player> <amount>");
            return true;
        }
        Player target = Bukkit.getPlayer((String)args[0]);
        if (target == null || !target.isOnline()) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found: " + args[0]);
            return true;
        }
        if (target.equals((Object)player)) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot wager yourself!");
            return true;
        }
        if (this.wagerManager.isInDuel(target)) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + target.getName() + " is already in a duel!");
            return true;
        }
        double amount = AuctionHouse.parseAmount(args[1]);
        if (amount <= 0.0) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Invalid amount! Use numbers like 1000, 1k, 1m");
            return true;
        }
        if (this.economy.getBalance(player) < amount) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You don't have enough money! Balance: " + this.economy.format(this.economy.getBalance(player)));
            return true;
        }
        this.wagerManager.sendRequest(player, target, amount);
        return true;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (label.equalsIgnoreCase("wager") && args.length == 1) {
            ArrayList result = new ArrayList();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!p.getName().toLowerCase().startsWith(args[0].toLowerCase())) continue;
                result.add((Object)p.getName());
            }
            return result;
        }
        return Collections.emptyList();
    }
}
