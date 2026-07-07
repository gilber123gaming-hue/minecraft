package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import com.economy.plugin.EnderChestManager;
import com.economy.plugin.KeyManager;
import com.economy.plugin.RankManager;
import com.economy.plugin.ScoreboardManager;
import java.util.ArrayList;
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

public class WipeCommand
implements CommandExecutor,
TabCompleter {
    private final EconomyManager economy;
    private final ScoreboardManager scoreboardManager;
    private final KeyManager keyManager;
    private final EnderChestManager enderChestManager;
    private final RankManager rankManager;

    public WipeCommand(EconomyManager economy, ScoreboardManager scoreboardManager, KeyManager keyManager, EnderChestManager enderChestManager, RankManager rankManager) {
        this.economy = economy;
        this.scoreboardManager = scoreboardManager;
        this.keyManager = keyManager;
        this.enderChestManager = enderChestManager;
        this.rankManager = rankManager;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        RankManager.Rank rank = this.rankManager.getRank(player.getUniqueId());
        if (rank != RankManager.Rank.OWNER) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You don't have permission to use this command.");
            return true;
        }
        if (args.length < 1) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Usage: /wipe <player>");
            return true;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer((String)args[0]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "That player has never joined this server!");
            return true;
        }
        UUID uuid = target.getUniqueId();
        String targetName = target.getName() != null ? target.getName() : args[0];
        this.economy.resetPlayer(uuid);
        this.scoreboardManager.resetStats(uuid);
        this.keyManager.resetKeys(uuid);
        this.enderChestManager.clearChest(uuid);
        Player online = target.getPlayer();
        if (online != null) {
            online.getInventory().clear();
            online.getInventory().setArmorContents(null);
            online.getInventory().setItemInOffHand(null);
            this.scoreboardManager.updateScoreboard(online);
            online.sendMessage(String.valueOf((Object)ChatColor.RED) + "Your progress has been fully wiped by an Owner.");
        }
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Wiped " + String.valueOf((Object)ChatColor.WHITE) + targetName + String.valueOf((Object)ChatColor.GREEN) + ": balance, shards, kills, deaths, playtime, keys, ender chest" + (online != null ? " and inventory." : " (inventory NOT wiped - player is offline, run again while they're online)."));
        return true;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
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
