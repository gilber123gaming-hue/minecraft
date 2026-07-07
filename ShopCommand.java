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

public class ShopCommand
implements CommandExecutor,
Listener {
    private final EconomyManager economy;
    private final ItemPriceManager prices;
    private final Set<UUID> inShop = new HashSet();
    private static final String SHOP_TITLE = "turboshop";

    public ShopCommand(EconomyManager economy, ItemPriceManager prices) {
        this.economy = economy;
        this.prices = prices;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        this.openShop((Player)sender);
        return true;
    }

    private int getMaxBuyAmount(Material mat) {
        if (mat == Material.ENDER_PEARL) {
            return 16;
        }
        return mat.getMaxStackSize();
    }

    private int getFreeSpace(Player player, Material mat) {
        int freeSpace = 0;
        for (ItemStack inv : player.getInventory().getStorageContents()) {
            if (inv == null || inv.getType().isAir()) {
                freeSpace += mat.getMaxStackSize();
                continue;
            }
            if (inv.getType() != mat || inv.getAmount() >= inv.getMaxStackSize()) continue;
            freeSpace += inv.getMaxStackSize() - inv.getAmount();
        }
        return freeSpace;
    }

    private void openShop(Player player) {
        List<ItemPriceManager.ItemEntry> shopItems = this.prices.getShopItems();
        int rows = (int)Math.ceil((double)((double)shopItems.size() / 9.0)) + 1;
        if ((rows = Math.max((int)rows, (int)3)) > 6) {
            rows = 6;
        }
        int size = rows * 9;
        Inventory inv = Bukkit.createInventory(null, (int)size, (String)SHOP_TITLE);
        this.inShop.add((Object)player.getUniqueId());
        for (int i = 0; i < shopItems.size() && i < size - 9; ++i) {
            inv.setItem(i, this.createShopItem((ItemPriceManager.ItemEntry)shopItems.get(i), player));
        }
        int bottomStart = size - 9;
        ItemStack balItem = new ItemStack(Material.GOLD_INGOT);
        ItemMeta bm = balItem.getItemMeta();
        bm.setDisplayName(String.valueOf((Object)ChatColor.GOLD) + "Balance: " + String.valueOf((Object)ChatColor.GREEN) + this.economy.format(this.economy.getBalance(player)));
        ArrayList bl = new ArrayList();
        bl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Click to buy 1x"));
        bl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Shift-click to fill inventory"));
        bm.setLore((List)bl);
        balItem.setItemMeta(bm);
        inv.setItem(bottomStart + 4, balItem);
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.RED) + "X Close Shop");
        close.setItemMeta(cm);
        inv.setItem(bottomStart + 8, close);
        player.openInventory(inv);
    }

    private ItemStack createShopItem(ItemPriceManager.ItemEntry entry, Player player) {
        ItemStack item = new ItemStack(entry.material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)ChatColor.YELLOW) + String.valueOf((Object)ChatColor.BOLD) + entry.displayName);
        int maxBuy = this.getMaxBuyAmount(entry.material);
        int freeSpace = this.getFreeSpace(player, entry.material);
        int fillQty = Math.min((int)freeSpace, (int)Integer.MAX_VALUE);
        ArrayList lore = new ArrayList();
        lore.add((Object)"");
        lore.add((Object)(String.valueOf((Object)ChatColor.AQUA) + "Buy (1x): " + String.valueOf((Object)ChatColor.WHITE) + this.economy.format(entry.buyPrice)));
        lore.add((Object)(String.valueOf((Object)ChatColor.AQUA) + "Shift-click: fill inventory"));
        lore.add((Object)"");
        lore.add((Object)(String.valueOf((Object)ChatColor.GREEN) + "Sell price: " + String.valueOf((Object)ChatColor.WHITE) + this.economy.format(entry.sellPrice) + " each"));
        lore.add((Object)"");
        if (this.economy.getBalance(player) >= entry.buyPrice) {
            lore.add((Object)(String.valueOf((Object)ChatColor.GREEN) + "Click to buy 1x"));
            lore.add((Object)(String.valueOf((Object)ChatColor.GREEN) + "Shift-click to fill inventory"));
        } else {
            lore.add((Object)(String.valueOf((Object)ChatColor.RED) + "Insufficient funds"));
        }
        meta.setLore((List)lore);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getWhoClicked();
        if (!event.getView().getTitle().equals((Object)SHOP_TITLE)) {
            return;
        }
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }
        int slot = event.getSlot();
        int invSize = event.getInventory().getSize();
        int bottomStart = invSize - 9;
        if (slot == invSize - 1 && clicked.getType() == Material.BARRIER) {
            player.closeInventory();
            return;
        }
        if (slot >= bottomStart) {
            return;
        }
        List<ItemPriceManager.ItemEntry> shopItems = this.prices.getShopItems();
        if (slot >= shopItems.size()) {
            return;
        }
        ItemPriceManager.ItemEntry entry = (ItemPriceManager.ItemEntry)shopItems.get(slot);
        if (event.isShiftClick()) {
            int give;
            int freeSpace = this.getFreeSpace(player, entry.material);
            if (freeSpace <= 0) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Your inventory is full!");
                return;
            }
            double totalCost = entry.buyPrice * (double)freeSpace;
            double balance = this.economy.getBalance(player);
            int canAfford = (int)Math.floor((double)(balance / entry.buyPrice));
            int qty = Math.min((int)freeSpace, (int)canAfford);
            if (qty <= 0) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Not enough money!");
                return;
            }
            double cost = entry.buyPrice * (double)qty;
            this.economy.withdraw(player, cost);
            int maxStack = entry.material.getMaxStackSize();
            for (int remaining = qty; remaining > 0; remaining -= give) {
                give = Math.min((int)remaining, (int)maxStack);
                player.getInventory().addItem(new ItemStack[]{new ItemStack(entry.material, give)});
            }
            EconomyPlugin.getInstance().getScoreboardManager().updateScoreboard(player);
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Bought " + qty + "x " + String.valueOf((Object)ChatColor.WHITE) + entry.displayName + String.valueOf((Object)ChatColor.GREEN) + " for " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(cost));
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(this.economy.getBalance(player)));
        } else {
            if (!this.economy.withdraw(player, entry.buyPrice)) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Not enough money! Need " + this.economy.format(entry.buyPrice));
                return;
            }
            player.getInventory().addItem(new ItemStack[]{new ItemStack(entry.material, 1)});
            EconomyPlugin.getInstance().getScoreboardManager().updateScoreboard(player);
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Bought 1x " + String.valueOf((Object)ChatColor.WHITE) + entry.displayName + String.valueOf((Object)ChatColor.GREEN) + " for " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(entry.buyPrice));
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(this.economy.getBalance(player)));
        }
        this.openShop(player);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player && event.getView().getTitle().equals((Object)SHOP_TITLE)) {
            this.inShop.remove((Object)event.getPlayer().getUniqueId());
        }
    }
}
