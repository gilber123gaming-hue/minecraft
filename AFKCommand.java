package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.Plugin;

public class AFKCommand
implements CommandExecutor,
Listener {
    private final Set<UUID> afkPlayers = new HashSet();
    private final Map<UUID, Location> afkLocations = new HashMap();

    public AFKCommand() {
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean isAFK(Player player) {
        return this.afkPlayers.contains((Object)player.getUniqueId());
    }

    public void removeAFK(Player player) {
        this.afkPlayers.remove((Object)player.getUniqueId());
        this.afkLocations.remove((Object)player.getUniqueId());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        if (label.equalsIgnoreCase("afk-end") || label.equalsIgnoreCase("afkend")) {
            if (!this.afkPlayers.contains((Object)player.getUniqueId())) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You are not AFK!");
                return true;
            }
            this.removeAFK(player);
            player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "You are no longer AFK.");
            player.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "You will no longer earn Shards.");
            return true;
        }
        if (this.afkPlayers.contains((Object)player.getUniqueId())) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You are already AFK! Type /afk-end to leave.");
            return true;
        }
        World world = (World)Bukkit.getWorlds().get(0);
        Random rand = new Random();
        int minZ = -248;
        int maxZ = -231;
        int z = minZ + rand.nextInt(maxZ - minZ + 1);
        Location afkLoc = new Location(world, 53.5, 74.0, (double)z + 0.5, 0.0f, 0.0f);
        player.teleport(afkLoc);
        this.afkPlayers.add((Object)player.getUniqueId());
        this.afkLocations.put((Object)player.getUniqueId(), (Object)afkLoc);
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "You are now AFK!");
        player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Earning " + String.valueOf((Object)ChatColor.GOLD) + "1 Shard" + String.valueOf((Object)ChatColor.YELLOW) + " every minute.");
        player.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Type /afk-end to stop.");
        return true;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!this.afkPlayers.contains((Object)player.getUniqueId())) {
            return;
        }
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) {
            return;
        }
        if (from.getBlockX() != to.getBlockX() || from.getBlockY() != to.getBlockY() || from.getBlockZ() != to.getBlockZ()) {
            event.setTo((Location)this.afkLocations.get((Object)player.getUniqueId()));
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot move while AFK! Type /afk-end to leave.");
        }
    }
}
