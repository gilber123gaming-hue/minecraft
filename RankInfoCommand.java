package com.economy.plugin;

import java.util.Arrays;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

public class RankInfoCommand
implements CommandExecutor {
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        if (label.equalsIgnoreCase("turbo_plus")) {
            this.openTurboPlus(player);
        } else {
            this.openMedia(player);
        }
        return true;
    }

    private void openMedia(Player player) {
        Inventory inv = Bukkit.createInventory(null, (int)27, (String)"MEDIA RANK");
        ItemStack item = new ItemStack(Material.LEATHER_HELMET);
        LeatherArmorMeta meta = (LeatherArmorMeta)item.getItemMeta();
        meta.setColor(Color.PURPLE);
        meta.setDisplayName(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "\u2726 Media Rank");
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "Requirements: " + String.valueOf((Object)ChatColor.GRAY) + "(only one needed)", String.valueOf((Object)ChatColor.WHITE) + "- 5 average viewers on a Stream", String.valueOf((Object)ChatColor.WHITE) + "- 10 average viewers on a Tiktok Stream", String.valueOf((Object)ChatColor.WHITE) + "- 1k Views on a YouTube Video", String.valueOf((Object)ChatColor.WHITE) + "- 10k views on a TikTok", String.valueOf((Object)ChatColor.WHITE) + "- 10k views on a YouTube Short", String.valueOf((Object)ChatColor.WHITE) + "- 10k views on a Instagram Reels", "", String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "Reminders:", String.valueOf((Object)ChatColor.GRAY) + "- Must have the IP on screen", String.valueOf((Object)ChatColor.GRAY) + "- Create a ticket in Discord for the rank", String.valueOf((Object)ChatColor.GRAY) + "- It lasts 90 days of TURBO+"}));
        item.setItemMeta((ItemMeta)meta);
        inv.setItem(13, item);
        player.openInventory(inv);
    }

    private void openTurboPlus(Player player) {
        Inventory inv = Bukkit.createInventory(null, (int)27, (String)"TURBO+ RANK");
        ItemStack helmet = new ItemStack(Material.LEATHER_HELMET);
        LeatherArmorMeta meta = (LeatherArmorMeta)helmet.getItemMeta();
        meta.setColor(Color.GREEN);
        meta.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + "\u2726 TURBO+ Rank");
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GREEN) + "Perks:", String.valueOf((Object)ChatColor.WHITE) + "- Quick Buy on /ah " + String.valueOf((Object)ChatColor.GRAY) + "(no confirm screen)", String.valueOf((Object)ChatColor.WHITE) + "- Quick Sell on /ah " + String.valueOf((Object)ChatColor.GRAY) + "(no confirm screen)", String.valueOf((Object)ChatColor.WHITE) + "- Permanent Night Vision toggle", String.valueOf((Object)ChatColor.WHITE) + "- Bigger Ender Chest", String.valueOf((Object)ChatColor.WHITE) + "- More /sethome slots", String.valueOf((Object)ChatColor.WHITE) + "- Fast RTP " + String.valueOf((Object)ChatColor.GRAY) + "(3s instead of 5s)", "", String.valueOf((Object)ChatColor.YELLOW) + "Buy in Discord \u2014 link in TURBO_Trash's bio"}));
        helmet.setItemMeta((ItemMeta)meta);
        inv.setItem(13, helmet);
        player.openInventory(inv);
    }
}
