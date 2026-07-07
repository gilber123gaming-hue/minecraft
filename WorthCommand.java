package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.ItemPriceManager;
import java.util.ArrayList;
import java.util.List;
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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class WorthCommand
implements CommandExecutor,
Listener {
    private final ItemPriceManager prices;
    private static final int PAGE_SIZE = 45;

    public WorthCommand(ItemPriceManager prices) {
        this.prices = prices;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        this.openWorthMenu((Player)sender, 0);
        return true;
    }

    public void openWorthMenu(Player player, int page) {
        List<ItemPriceManager.ItemEntry> items = this.prices.getAllItems();
        int totalPages = (int)Math.ceil((double)((double)items.size() / 45.0));
        if (totalPages < 1) {
            totalPages = 1;
        }
        if (page < 0) {
            page = 0;
        }
        if (page >= totalPages) {
            page = totalPages - 1;
        }
        String title = "worth:" + page;
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)title);
        int start = page * 45;
        int end = Math.min((int)(start + 45), (int)items.size());
        for (int i = start; i < end; ++i) {
            ItemPriceManager.ItemEntry entry = (ItemPriceManager.ItemEntry)items.get(i);
            ItemStack display = new ItemStack(entry.material);
            ItemMeta meta = display.getItemMeta();
            if (meta == null) continue;
            meta.setDisplayName(String.valueOf((Object)ChatColor.YELLOW) + entry.displayName);
            ArrayList lore = new ArrayList();
            lore.add((Object)(String.valueOf((Object)ChatColor.GREEN) + "Sell: " + String.valueOf((Object)ChatColor.WHITE) + "$" + String.format((String)"%.2f", (Object[])new Object[]{entry.sellPrice}) + " each"));
            if (entry.buyPrice > 0.0) {
                lore.add((Object)(String.valueOf((Object)ChatColor.AQUA) + "Buy:  " + String.valueOf((Object)ChatColor.WHITE) + "$" + String.format((String)"%.2f", (Object[])new Object[]{entry.buyPrice}) + " each"));
            } else {
                lore.add((Object)(String.valueOf((Object)ChatColor.RED) + "Buy:  Not available"));
            }
            meta.setLore((List)lore);
            display.setItemMeta(meta);
            inv.setItem(i - start, display);
        }
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fm = filler.getItemMeta();
        fm.setDisplayName(String.valueOf((Object)ChatColor.DARK_GREEN) + "\u00a7l/worth - Page " + (page + 1) + " of " + totalPages);
        filler.setItemMeta(fm);
        for (int i = 45; i < 54; ++i) {
            inv.setItem(i, filler);
        }
        if (page > 0) {
            ItemStack prev = new ItemStack(Material.ARROW);
            ItemMeta pm = prev.getItemMeta();
            pm.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + "< Previous Page");
            prev.setItemMeta(pm);
            inv.setItem(45, prev);
        }
        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta im = info.getItemMeta();
        im.setDisplayName(String.valueOf((Object)ChatColor.GOLD) + "Page " + (page + 1) + " of " + totalPages);
        ArrayList il = new ArrayList();
        il.add((Object)(String.valueOf((Object)ChatColor.GRAY) + items.size() + " items total"));
        im.setLore((List)il);
        info.setItemMeta(im);
        inv.setItem(49, info);
        if (page < totalPages - 1) {
            ItemStack next = new ItemStack(Material.ARROW);
            ItemMeta nm = next.getItemMeta();
            nm.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + "Next Page >");
            next.setItemMeta(nm);
            inv.setItem(53, next);
        }
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.RED) + "X Close");
        close.setItemMeta(cm);
        inv.setItem(48, close);
        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getWhoClicked();
        String title = event.getView().getTitle();
        if (!title.startsWith("worth:")) {
            return;
        }
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }
        int page = 0;
        try {
            page = Integer.parseInt((String)title.replace((CharSequence)"worth:", (CharSequence)""));
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
        int slot = event.getSlot();
        if (slot == 45 && clicked.getType() == Material.ARROW) {
            this.openWorthMenu(player, page - 1);
        } else if (slot == 53 && clicked.getType() == Material.ARROW) {
            this.openWorthMenu(player, page + 1);
        } else if (slot == 48 && clicked.getType() == Material.BARRIER) {
            player.closeInventory();
        }
    }
}
