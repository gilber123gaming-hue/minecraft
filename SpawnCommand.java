package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpawnCommand
implements CommandExecutor {
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        if (EconomyPlugin.getInstance().getCombatManager().isInCombat(player)) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot enter spawn while in combat!");
            return true;
        }
        if (EconomyPlugin.getInstance().getWagerManager().isInDuel(player)) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot enter spawn while in a duel!");
            return true;
        }
        SpawnCommand.tpToSpawn(player);
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Teleported to spawn!");
        return true;
    }

    public static void tpToSpawn(Player player) {
        World world = (World)Bukkit.getWorlds().get(0);
        Location spawn = new Location(world, 12.5, 65.0, -240.5, -90.0f, 0.0f);
        spawn.getChunk();
        player.teleport(spawn);
    }
}
