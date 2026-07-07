package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import java.util.Arrays;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BalanceCommand
implements CommandExecutor {
    private final EconomyManager economy;

    public BalanceCommand(EconomyManager economy) {
        this.economy = economy;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Console must specify a player: /balance <player>");
                return true;
            }
            Player player = (Player)sender;
            sender.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "  \ud83d\udcb0 Your Balance: " + String.valueOf((Object)ChatColor.GREEN) + this.economy.format(this.economy.getBalance(player)));
            sender.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
            return true;
        }
        Player target = Bukkit.getPlayer((String)args[0]);
        if (target != null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "  \ud83d\udcb0 " + target.getName() + "'s Balance: " + String.valueOf((Object)ChatColor.GREEN) + this.economy.format(this.economy.getBalance(target)));
            sender.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
            return true;
        }
        OfflinePlayer offline = (OfflinePlayer)Arrays.stream((Object[])Bukkit.getOfflinePlayers()).filter(p -> p.getName() != null && p.getName().equalsIgnoreCase(args[0])).findFirst().orElse(null);
        if (offline == null || offline.getName() == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found: " + args[0]);
            return true;
        }
        UUID uuid = offline.getUniqueId();
        double bal = this.economy.getBalanceByUUID(uuid);
        sender.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
        sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "  \ud83d\udcb0 " + offline.getName() + "'s Balance: " + String.valueOf((Object)ChatColor.GREEN) + this.economy.format(bal) + String.valueOf((Object)ChatColor.GRAY) + " (offline)");
        sender.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
        return true;
    }
}
