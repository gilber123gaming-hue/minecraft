package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.ItemPriceManager;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class SellCommand
implements CommandExecutor,
Listener {
    private final EconomyManager economy;
    private final ItemPriceManager prices;
    private static final String SELL_TITLE = String.valueOf((Object)ChatColor.GREEN) + "\u00a7l\ud83d\udcb0 Sell Items";
    private final Set<UUID> inSellGui = new HashSet();

    public SellCommand(EconomyManager economy, ItemPriceManager prices) {
        this.economy = economy;
        this.prices = prices;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        this.openSellGui((Player)sender);
        return true;
    }

    private void openSellGui(Player player) {
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)SELL_TITLE);
        this.inSellGui.add((Object)player.getUniqueId());
        ItemStack filler = new ItemStack(Material.GREEN_STAINED_GLASS_PANE);
        ItemMeta fm = filler.getItemMeta();
        fm.setDisplayName(" ");
        filler.setItemMeta(fm);
        for (int i = 45; i < 54; ++i) {
            inv.setItem(i, filler);
        }
        ItemStack sellBtn = new ItemStack(Material.LIME_WOOL);
        ItemMeta sm = sellBtn.getItemMeta();
        sm.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + "\u00a7l\u2714 SELL ALL");
        ArrayList sl = new ArrayList();
        sl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Click to sell all items above"));
        sl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Closing also sells everything!"));
        sm.setLore((List)sl);
        sellBtn.setItemMeta(sm);
        inv.setItem(49, sellBtn);
        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta im = info.getItemMeta();
        im.setDisplayName(String.valueOf((Object)ChatColor.YELLOW) + "Place items above to sell");
        ArrayList il = new ArrayList();
        il.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "All items will be sold on close"));
        il.add((Object)(String.valueOf((Object)ChatColor.GOLD) + "Balance: " + String.valueOf((Object)ChatColor.GREEN) + this.economy.format(this.economy.getBalance(player))));
        im.setLore((List)il);
        info.setItemMeta(im);
        inv.setItem(45, info);
        player.openInventory(inv);
    }

    private void sellAllInGui(Player player, Inventory inv) {
        double totalEarned = 0.0;
        int totalSold = 0;
        for (int i = 0; i < 45; ++i) {
            ItemPriceManager.ItemEntry entry;
            ItemStack item = inv.getItem(i);
            if (item == null || item.getType().isAir() || (entry = this.prices.getEntry(item.getType())) == null || entry.sellPrice <= 0.0) continue;
            totalEarned += entry.sellPrice * (double)item.getAmount();
            totalSold += item.getAmount();
            inv.setItem(i, null);
        }
        if (totalSold == 0) {
            return;
        }
        this.economy.addBalance(player, totalEarned);
        EconomyPlugin.getInstance().getScoreboardManager().updateScoreboard(player);
        player.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "  \u2714 Sold " + String.valueOf((Object)ChatColor.WHITE) + totalSold + " items");
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "  \ud83d\udcb5 Earned: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(totalEarned));
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "  \ud83d\udcb0 Balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(this.economy.getBalance(player)));
        player.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getWhoClicked();
        if (!event.getView().getTitle().equals((Object)SELL_TITLE)) {
            return;
        }
        int slot = event.getSlot();
        if (slot >= 45) {
            event.setCancelled(true);
            if (slot == 49) {
                this.sellAllInGui(player, event.getInventory());
                this.openSellGui(player);
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getPlayer();
        if (!event.getView().getTitle().equals((Object)SELL_TITLE)) {
            return;
        }
        if (!this.inSellGui.contains((Object)player.getUniqueId())) {
            return;
        }
        this.inSellGui.remove((Object)player.getUniqueId());
        this.sellAllInGui(player, event.getInventory());
    }
}
