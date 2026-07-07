package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.NumberFormatUtil;
import com.economy.plugin.ScoreboardManager;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;

public class StatsCommand
implements CommandExecutor,
Listener {
    private final EconomyManager economy;

    private String name(OfflinePlayer p) {
        return p.getName() != null ? p.getName() : "Player";
    }

    public StatsCommand(EconomyManager economy) {
        this.economy = economy;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player viewer = (Player)sender;
        if (args.length == 0) {
            this.openStats(viewer, viewer);
            return true;
        }
        Player onlineTarget = Bukkit.getPlayer((String)args[0]);
        if (onlineTarget != null) {
            this.openStats(viewer, onlineTarget);
        } else {
            OfflinePlayer op = Bukkit.getOfflinePlayer((String)args[0]);
            this.openOfflineStats(viewer, op);
        }
        return true;
    }

    public void openStats(Player viewer, Player target) {
        Inventory inv = Bukkit.createInventory(null, (int)27, (String)("stats:" + this.name((OfflinePlayer)target)));
        this.buildStatsGUI(inv, target.getUniqueId(), target.getName(), this.economy.getBalance(target), this.economy.getShards(target), EconomyPlugin.getInstance().getScoreboardManager().getKills(target), EconomyPlugin.getInstance().getScoreboardManager().getDeaths(target), EconomyPlugin.getInstance().getScoreboardManager().getPlaytime(target), false);
        viewer.openInventory(inv);
    }

    public void openOfflineStats(Player viewer, OfflinePlayer target) {
        if (target.getName() == null) {
            viewer.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found!");
            return;
        }
        ScoreboardManager sb = EconomyPlugin.getInstance().getScoreboardManager();
        Inventory inv = Bukkit.createInventory(null, (int)27, (String)("stats:" + this.name(target)));
        this.buildStatsGUI(inv, target.getUniqueId(), target.getName(), this.economy.getBalanceByUUID(target.getUniqueId()), this.economy.getShardsByUUID(target.getUniqueId()), sb.getKillsByUUID(target.getUniqueId()), sb.getDeathsByUUID(target.getUniqueId()), sb.getPlaytimeByUUID(target.getUniqueId()), true);
        viewer.openInventory(inv);
    }

    private void buildStatsGUI(Inventory inv, UUID uuid, String name, double balance, int shards, int kills, int deaths, String playtime, boolean offline) {
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fm = filler.getItemMeta();
        fm.setDisplayName(" ");
        filler.setItemMeta(fm);
        for (int i = 0; i < 27; ++i) {
            inv.setItem(i, filler);
        }
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta sm = (SkullMeta)head.getItemMeta();
        sm.setOwningPlayer(Bukkit.getOfflinePlayer((UUID)uuid));
        sm.setDisplayName(String.valueOf((Object)ChatColor.GOLD) + String.valueOf((Object)ChatColor.BOLD) + name);
        ArrayList hl = new ArrayList();
        hl.add((Object)(offline ? String.valueOf((Object)ChatColor.GRAY) + "Offline" : String.valueOf((Object)ChatColor.GREEN) + "Online"));
        sm.setLore((List)hl);
        head.setItemMeta((ItemMeta)sm);
        inv.setItem(4, head);
        inv.setItem(10, this.statItem(Material.GOLD_INGOT, String.valueOf((Object)ChatColor.YELLOW) + "Balance", String.valueOf((Object)ChatColor.GREEN) + this.formatMoney(balance)));
        inv.setItem(12, this.statItem(Material.AMETHYST_SHARD, String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "Shards", String.valueOf((Object)ChatColor.AQUA) + "\u2726 " + shards));
        inv.setItem(14, this.statItem(Material.DIAMOND_SWORD, String.valueOf((Object)ChatColor.RED) + "Kills", String.valueOf((Object)ChatColor.WHITE) + kills));
        inv.setItem(16, this.statItem(Material.BONE, String.valueOf((Object)ChatColor.DARK_RED) + "Deaths", String.valueOf((Object)ChatColor.WHITE) + deaths));
        double kdr = deaths == 0 ? (double)kills : (double)kills / (double)deaths;
        inv.setItem(20, this.statItem(Material.NETHER_STAR, String.valueOf((Object)ChatColor.AQUA) + "K/D Ratio", String.valueOf((Object)ChatColor.WHITE) + String.format((String)"%.2f", (Object[])new Object[]{kdr})));
        inv.setItem(22, this.statItem(Material.CLOCK, String.valueOf((Object)ChatColor.AQUA) + "Playtime", String.valueOf((Object)ChatColor.WHITE) + playtime));
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.RED) + "X Close");
        close.setItemMeta(cm);
        inv.setItem(26, close);
    }

    private ItemStack statItem(Material mat, String name, String value) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        ArrayList lore = new ArrayList();
        lore.add((Object)value);
        meta.setLore((List)lore);
        item.setItemMeta(meta);
        return item;
    }

    private String formatMoney(double amount) {
        return "$" + NumberFormatUtil.format(amount);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getWhoClicked();
        if (!event.getView().getTitle().startsWith("stats:")) {
            return;
        }
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null) {
            return;
        }
        if (clicked.getType() == Material.BARRIER) {
            player.closeInventory();
        }
    }
}
