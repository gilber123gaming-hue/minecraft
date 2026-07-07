package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.NumberFormatUtil;
import com.economy.plugin.StatsCommand;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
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

public class BalTopCommand
implements CommandExecutor,
Listener {
    private final EconomyManager economy;
    private final StatsCommand stats;
    private static final int PAGE_SIZE = 45;

    public BalTopCommand(EconomyManager economy, StatsCommand stats) {
        this.economy = economy;
        this.stats = stats;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        this.openBalTop((Player)sender, 0);
        return true;
    }

    private List<Map.Entry<UUID, Double>> getSorted() {
        Map<UUID, Double> balances = this.economy.getAllBalances();
        ArrayList sorted = new ArrayList((Collection)balances.entrySet());
        sorted.sort((a, b) -> Double.compare((double)((Double)b.getValue()), (double)((Double)a.getValue())));
        return sorted;
    }

    public void openBalTop(Player player, int page) {
        int start;
        List<Map.Entry<UUID, Double>> sorted = this.getSorted();
        int totalPages = Math.max((int)1, (int)((int)Math.ceil((double)((double)sorted.size() / 45.0))));
        if (page < 0) {
            page = 0;
        }
        if (page >= totalPages) {
            page = totalPages - 1;
        }
        String title = "baltop:" + page;
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)title);
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fm = filler.getItemMeta();
        fm.setDisplayName(" ");
        filler.setItemMeta(fm);
        for (int i = 45; i < 54; ++i) {
            inv.setItem(i, filler);
        }
        for (int i = start = page * 45; i < Math.min((int)(start + 45), (int)sorted.size()); ++i) {
            Map.Entry entry = (Map.Entry)sorted.get(i);
            OfflinePlayer op = Bukkit.getOfflinePlayer((UUID)((UUID)entry.getKey()));
            String name = op.getName() != null ? op.getName() : "Unknown";
            int rank = i + 1;
            String medal = rank == 1 ? "\ud83e\udd47 " : (rank == 2 ? "\ud83e\udd48 " : (rank == 3 ? "\ud83e\udd49 " : "#" + rank + " "));
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta sm = (SkullMeta)head.getItemMeta();
            sm.setOwningPlayer(op);
            sm.setDisplayName(String.valueOf((Object)ChatColor.GOLD) + medal + name);
            ArrayList lore = new ArrayList();
            lore.add((Object)"");
            lore.add((Object)(String.valueOf((Object)ChatColor.YELLOW) + "Balance: " + String.valueOf((Object)ChatColor.GREEN) + this.economy.format((Double)entry.getValue())));
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Shards: " + String.valueOf((Object)ChatColor.AQUA) + "\u2726 " + NumberFormatUtil.format(this.economy.getShardsByUUID((UUID)entry.getKey()))));
            lore.add((Object)"");
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Click to view stats"));
            sm.setLore((List)lore);
            head.setItemMeta((ItemMeta)sm);
            inv.setItem(i - start, head);
        }
        if (page > 0) {
            ItemStack prev = new ItemStack(Material.ARROW);
            ItemMeta pm = prev.getItemMeta();
            pm.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + "< Previous");
            prev.setItemMeta(pm);
            inv.setItem(45, prev);
        }
        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta im = info.getItemMeta();
        im.setDisplayName(String.valueOf((Object)ChatColor.GOLD) + "Top Balances - Page " + (page + 1) + "/" + totalPages);
        ArrayList il = new ArrayList();
        il.add((Object)(String.valueOf((Object)ChatColor.GRAY) + sorted.size() + " players total"));
        im.setLore((List)il);
        info.setItemMeta(im);
        inv.setItem(49, info);
        if (page < totalPages - 1) {
            ItemStack next = new ItemStack(Material.ARROW);
            ItemMeta nm = next.getItemMeta();
            nm.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + "Next >");
            next.setItemMeta(nm);
            inv.setItem(53, next);
        }
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.RED) + "X Close");
        close.setItemMeta(cm);
        inv.setItem(47, close);
        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getWhoClicked();
        String title = event.getView().getTitle();
        if (!title.startsWith("baltop:")) {
            return;
        }
        event.setCancelled(true);
        int page = 0;
        try {
            page = Integer.parseInt((String)title.replace((CharSequence)"baltop:", (CharSequence)""));
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }
        int slot = event.getSlot();
        if (slot == 45 && clicked.getType() == Material.ARROW) {
            this.openBalTop(player, page - 1);
            return;
        }
        if (slot == 53 && clicked.getType() == Material.ARROW) {
            this.openBalTop(player, page + 1);
            return;
        }
        if (slot == 47 && clicked.getType() == Material.BARRIER) {
            player.closeInventory();
            return;
        }
        if (slot >= 45) {
            return;
        }
        if (clicked.getType() == Material.PLAYER_HEAD) {
            int index = page * 45 + slot;
            List<Map.Entry<UUID, Double>> sorted = this.getSorted();
            if (index >= sorted.size()) {
                return;
            }
            UUID uuid = (UUID)((Map.Entry)sorted.get(index)).getKey();
            Player target = Bukkit.getPlayer((UUID)uuid);
            if (target != null) {
                this.stats.openStats(player, target);
            } else {
                OfflinePlayer op = Bukkit.getOfflinePlayer((UUID)uuid);
                this.stats.openOfflineStats(player, op);
            }
        }
    }
}
