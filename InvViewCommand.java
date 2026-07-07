package com.economy.plugin;

import com.economy.plugin.RankManager;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

public class InvViewCommand
implements CommandExecutor,
TabCompleter {
    private final RankManager rankManager;

    public InvViewCommand(RankManager rankManager) {
        this.rankManager = rankManager;
    }

    private boolean hasPermission(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return false;
        }
        UUID uuid = ((Player)sender).getUniqueId();
        RankManager.Rank rank = this.rankManager.getRank(uuid);
        return rank == RankManager.Rank.OWNER || rank == RankManager.Rank.CO_OWNER || rank == RankManager.Rank.SR_MOD || rank == RankManager.Rank.MOD;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!this.hasPermission(sender)) {
            return Collections.emptyList();
        }
        return null;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        int i;
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        if (!this.hasPermission(sender)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Unknown command.");
            return true;
        }
        if (args.length < 1) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /inventory <player>");
            return true;
        }
        Player staff = (Player)sender;
        Player target = Bukkit.getPlayer((String)args[0]);
        if (target == null) {
            staff.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found or not online: " + args[0]);
            return true;
        }
        if (target.equals((Object)staff)) {
            staff.sendMessage(String.valueOf((Object)ChatColor.RED) + "Just open your own inventory!");
            return true;
        }
        PlayerInventory pi = target.getInventory();
        Inventory view = Bukkit.createInventory(null, (int)54, (String)(String.valueOf((Object)ChatColor.DARK_GREEN) + target.getName() + "'s Inventory"));
        ItemStack[] armor = pi.getArmorContents();
        view.setItem(0, armor[3]);
        view.setItem(1, armor[2]);
        view.setItem(2, armor[1]);
        view.setItem(3, armor[0]);
        view.setItem(4, pi.getItemInOffHand());
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = filler.getItemMeta();
        meta.setDisplayName(" ");
        filler.setItemMeta(meta);
        for (i = 5; i < 9; ++i) {
            view.setItem(i, filler);
        }
        for (i = 9; i <= 35; ++i) {
            view.setItem(i, pi.getItem(i));
        }
        for (i = 36; i < 45; ++i) {
            view.setItem(i, filler);
        }
        for (i = 0; i < 9; ++i) {
            view.setItem(45 + i, pi.getItem(i));
        }
        staff.openInventory(view);
        staff.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Viewing " + target.getName() + "'s inventory (read-only).");
        return true;
    }
}
