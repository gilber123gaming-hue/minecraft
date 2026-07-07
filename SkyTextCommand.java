package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.RankManager;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class SkyTextCommand
implements CommandExecutor {
    private final RankManager rankManager;
    private static final NamespacedKey MARKER_KEY = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "sky_text");

    public SkyTextCommand(RankManager rankManager) {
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
        if (label.equalsIgnoreCase("textremove")) {
            return this.handleRemove(player);
        }
        if (args.length == 0) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Usage: /textadd <text>  (use & for color, e.g. &6&lWelcome!)");
            return true;
        }
        String raw = String.join((CharSequence)" ", (CharSequence[])args);
        String colored = ChatColor.translateAlternateColorCodes((char)'&', (String)raw);
        Location loc = player.getLocation().clone();
        TextDisplay display = (TextDisplay)player.getWorld().spawn(loc, TextDisplay.class);
        display.setText(colored);
        display.setBillboard(Display.Billboard.CENTER);
        display.setBackgroundColor(Color.fromARGB((int)0, (int)0, (int)0, (int)0));
        display.setShadowed(false);
        display.setPersistent(true);
        display.getPersistentDataContainer().set(MARKER_KEY, PersistentDataType.BYTE, (Object)1);
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Sky text added at your location!");
        player.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Preview: " + colored);
        return true;
    }

    private boolean handleRemove(Player player) {
        double radius = 15.0;
        TextDisplay nearest = null;
        double nearestDist = Double.MAX_VALUE;
        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            double dist;
            if (!(entity instanceof TextDisplay) || !entity.getPersistentDataContainer().has(MARKER_KEY, PersistentDataType.BYTE) || !((dist = entity.getLocation().distanceSquared(player.getLocation())) < nearestDist)) continue;
            nearestDist = dist;
            nearest = (TextDisplay)entity;
        }
        if (nearest == null) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "No sky text found within " + (int)radius + " blocks of you.");
            return true;
        }
        nearest.remove();
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Removed the nearest sky text.");
        return true;
    }
}
