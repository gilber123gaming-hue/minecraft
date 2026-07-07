package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.RankManager;
import com.economy.plugin.SpawnProtectionManager;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpawnEditCommand
implements CommandExecutor {
    private final SpawnProtectionManager spawnProtection;

    public SpawnEditCommand(SpawnProtectionManager spawnProtection) {
        this.spawnProtection = spawnProtection;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        RankManager rankManager = EconomyPlugin.getInstance().getRankManager();
        RankManager.Rank rank = rankManager.getRank(player.getUniqueId());
        if (rank != RankManager.Rank.OWNER && rank != RankManager.Rank.CO_OWNER) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You don't have permission to use this command.");
            return true;
        }
        if (command.getName().equalsIgnoreCase("spawnscan")) {
            World world = player.getWorld();
            int startX = 12;
            int startZ = -240;
            int wallY = 63;
            int bottomY = 50;
            int topY = 320;
            if (args.length >= 3) {
                try {
                    startX = Integer.parseInt((String)args[0]);
                    wallY = Integer.parseInt((String)args[1]);
                    startZ = Integer.parseInt((String)args[2]);
                }
                catch (NumberFormatException e) {
                    player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Usage: /spawnscan [x y z]");
                    return true;
                }
            }
            int count = this.spawnProtection.scan(world, startX, wallY, startZ, bottomY, topY);
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Spawn protection scanned: " + count + " columns protected (Y " + bottomY + "-" + topY + ").");
            return true;
        }
        boolean nowBypassing = this.spawnProtection.toggleBypass(player);
        if (nowBypassing) {
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Spawn edit mode " + String.valueOf((Object)ChatColor.BOLD) + "ENABLED" + String.valueOf((Object)ChatColor.GREEN) + ". You can now break/place/interact inside spawn protection.");
        } else {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "\u2716 Spawn edit mode " + String.valueOf((Object)ChatColor.BOLD) + "DISABLED" + String.valueOf((Object)ChatColor.RED) + ". Spawn protection restored for you.");
        }
        return true;
    }
}
