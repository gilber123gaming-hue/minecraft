package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import com.economy.plugin.NumberFormatUtil;
import com.economy.plugin.RankManager;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class ShardTakeCommand
implements CommandExecutor,
TabCompleter {
    private final EconomyManager economy;
    private final RankManager rankManager;

    public ShardTakeCommand(EconomyManager economy, RankManager rankManager) {
        this.economy = economy;
        this.rankManager = rankManager;
    }

    private boolean isOwner(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return false;
        }
        UUID uuid = ((Player)sender).getUniqueId();
        return this.rankManager.getRank(uuid) == RankManager.Rank.OWNER;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!this.isOwner(sender)) {
            return Collections.emptyList();
        }
        return null;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        if (!this.isOwner(sender)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Unknown command.");
            return true;
        }
        Player player = (Player)sender;
        int amount = 1000;
        if (args.length >= 1) {
            try {
                amount = Integer.parseInt((String)args[0]);
            }
            catch (NumberFormatException e) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Invalid amount!");
                return true;
            }
        }
        Player target = player;
        if (args.length >= 2) {
            Player found = Bukkit.getPlayer((String)args[1]);
            if (found == null) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found: " + args[1]);
                return true;
            }
            target = found;
        }
        int current = this.economy.getShards(target);
        int taken = Math.min((int)amount, (int)current);
        this.economy.withdrawShards(target, taken);
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Took " + String.valueOf((Object)ChatColor.AQUA) + "\u2726 " + taken + String.valueOf((Object)ChatColor.GREEN) + " shards from " + target.getName() + String.valueOf((Object)ChatColor.GREEN) + " | Remaining: " + String.valueOf((Object)ChatColor.AQUA) + "\u2726 " + NumberFormatUtil.format(this.economy.getShards(target)));
        if (!target.equals((Object)player)) {
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + "\u2726 " + NumberFormatUtil.format(taken) + " shards were taken from you by an admin.");
        }
        return true;
    }
}
