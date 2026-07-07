package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.PlayerSettings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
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

public class AuctionHouse
implements CommandExecutor,
Listener {
    private final EconomyManager economy;
    private static final String AH_TITLE_PREFIX = "ah:";
    private static final String MY_LISTINGS_TITLE = "mylistings";
    private static final int PAGE_SIZE = 45;
    private final List<Listing> listings = new ArrayList();
    private final Map<UUID, String> searchFilters = new HashMap();
    private final Map<UUID, SortMode> sortModes = new HashMap();
    private static final String SELL_CONFIRM_PREFIX = "ahsell:";
    private static final String BUY_CONFIRM_PREFIX = "ahbuy:";
    private final Map<UUID, Listing> pendingBuy = new HashMap();
    private final Map<UUID, Object[]> pendingSell = new HashMap();

    public AuctionHouse(EconomyManager economy) {
        this.economy = economy;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        if (args.length >= 2 && args[0].equalsIgnoreCase("sell")) {
            double price = AuctionHouse.parseAmount(args[1]);
            if (price <= 0.0) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Invalid price! Use numbers like 1000, 1k, 1m, 1b");
                return true;
            }
            ItemStack held = player.getInventory().getItemInMainHand();
            if (held == null || held.getType().isAir()) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Hold the item you want to list!");
                return true;
            }
            PlayerSettings pSettings = EconomyPlugin.getInstance().getPlayerSettings();
            if (pSettings.get(player.getUniqueId(), PlayerSettings.Setting.QUICK_SELL) && pSettings.isTurboPlus(player.getUniqueId())) {
                this.listings.add((Object)new Listing(player.getUniqueId(), player.getName(), held.clone(), price));
                player.getInventory().setItemInMainHand(null);
                player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Listed " + String.valueOf((Object)ChatColor.WHITE) + this.itemLabel(held) + String.valueOf((Object)ChatColor.GREEN) + " for " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(price));
            } else {
                this.openSellConfirm(player, held, price);
            }
            return true;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("search")) {
            if (args.length == 1) {
                this.searchFilters.remove((Object)player.getUniqueId());
                player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Search filter cleared.");
            } else {
                String term = String.join((CharSequence)" ", (CharSequence[])((CharSequence[])Arrays.copyOfRange((Object[])args, (int)1, (int)args.length))).toLowerCase();
                this.searchFilters.put((Object)player.getUniqueId(), (Object)term);
                player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Searching for: " + String.valueOf((Object)ChatColor.WHITE) + term);
            }
            this.openAH(player, 0);
            return true;
        }
        this.openAH(player, 0);
        return true;
    }

    private List<Listing> getView(Player player) {
        SortMode mode;
        ArrayList result = new ArrayList(this.listings);
        String filter = (String)this.searchFilters.get((Object)player.getUniqueId());
        if (filter != null && !filter.isEmpty()) {
            result = (List)result.stream().filter(l -> this.itemLabel(l.item).toLowerCase().contains((CharSequence)filter)).collect(Collectors.toList());
        }
        if ((mode = (SortMode)((Object)this.sortModes.getOrDefault((Object)player.getUniqueId(), (Object)SortMode.NONE))) == SortMode.PRICE_ASC) {
            result.sort(Comparator.comparingDouble(l -> l.price));
        } else if (mode == SortMode.PRICE_DESC) {
            result.sort((a, b) -> Double.compare((double)b.price, (double)a.price));
        }
        return result;
    }

    public static double parseAmount(String input) {
        if (input == null || input.isEmpty()) {
            return -1.0;
        }
        input = input.toLowerCase().trim();
        try {
            if (input.endsWith("t")) {
                return Double.parseDouble((String)input.replace((CharSequence)"t", (CharSequence)"")) * 1.0E12;
            }
            if (input.endsWith("b")) {
                return Double.parseDouble((String)input.replace((CharSequence)"b", (CharSequence)"")) * 1.0E9;
            }
            if (input.endsWith("m")) {
                return Double.parseDouble((String)input.replace((CharSequence)"m", (CharSequence)"")) * 1000000.0;
            }
            if (input.endsWith("k")) {
                return Double.parseDouble((String)input.replace((CharSequence)"k", (CharSequence)"")) * 1000.0;
            }
            return Double.parseDouble((String)input);
        }
        catch (NumberFormatException e) {
            return -1.0;
        }
    }

    private void openSellConfirm(Player player, ItemStack item, double price) {
        String title = "ahsell:Confirm Listing";
        Inventory inv = Bukkit.createInventory(null, (int)27, (String)title);
        this.fillConfirmPanes(inv);
        inv.setItem(13, item.clone());
        ItemStack confirm = new ItemStack(Material.LIME_CONCRETE);
        ItemMeta cm = confirm.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + String.valueOf((Object)ChatColor.BOLD) + "Confirm Listing");
        cm.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "List for: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(price), "", String.valueOf((Object)ChatColor.GREEN) + "Click to confirm"}));
        confirm.setItemMeta(cm);
        inv.setItem(11, confirm);
        ItemStack cancel = new ItemStack(Material.RED_CONCRETE);
        ItemMeta xm = cancel.getItemMeta();
        xm.setDisplayName(String.valueOf((Object)ChatColor.RED) + String.valueOf((Object)ChatColor.BOLD) + "Cancel");
        xm.setLore(Collections.singletonList((Object)(String.valueOf((Object)ChatColor.GRAY) + "Keep the item")));
        cancel.setItemMeta(xm);
        inv.setItem(15, cancel);
        this.pendingSell.put((Object)player.getUniqueId(), (Object)new Object[]{item.clone(), price});
        player.openInventory(inv);
    }

    private void openBuyConfirm(Player player, Listing listing) {
        String title = "ahbuy:Confirm Purchase";
        Inventory inv = Bukkit.createInventory(null, (int)27, (String)title);
        this.fillConfirmPanes(inv);
        inv.setItem(13, listing.item.clone());
        ItemStack confirm = new ItemStack(Material.LIME_CONCRETE);
        ItemMeta cm = confirm.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + String.valueOf((Object)ChatColor.BOLD) + "Confirm Purchase");
        cm.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Price: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(listing.price), String.valueOf((Object)ChatColor.GRAY) + "Seller: " + String.valueOf((Object)ChatColor.WHITE) + listing.sellerName, String.valueOf((Object)ChatColor.GRAY) + "Your balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(this.economy.getBalance(player)), "", String.valueOf((Object)ChatColor.GREEN) + "Click to buy"}));
        confirm.setItemMeta(cm);
        inv.setItem(11, confirm);
        ItemStack cancel = new ItemStack(Material.RED_CONCRETE);
        ItemMeta xm = cancel.getItemMeta();
        xm.setDisplayName(String.valueOf((Object)ChatColor.RED) + String.valueOf((Object)ChatColor.BOLD) + "Cancel");
        xm.setLore(Collections.singletonList((Object)(String.valueOf((Object)ChatColor.GRAY) + "Return to auction house")));
        cancel.setItemMeta(xm);
        inv.setItem(15, cancel);
        this.pendingBuy.put((Object)player.getUniqueId(), (Object)listing);
        player.openInventory(inv);
    }

    private void fillConfirmPanes(Inventory inv) {
        ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta m = pane.getItemMeta();
        m.setDisplayName(" ");
        pane.setItemMeta(m);
        for (int i = 0; i < 27; ++i) {
            inv.setItem(i, pane);
        }
    }

    @EventHandler
    public void onConfirmClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)e.getWhoClicked();
        String title = e.getView().getTitle();
        boolean isSell = title.startsWith(SELL_CONFIRM_PREFIX);
        boolean isBuy = title.startsWith(BUY_CONFIRM_PREFIX);
        if (!isSell && !isBuy) {
            return;
        }
        e.setCancelled(true);
        if (e.getClickedInventory() == null) {
            return;
        }
        if (!e.getClickedInventory().equals((Object)e.getView().getTopInventory())) {
            return;
        }
        int slot = e.getSlot();
        if (isSell) {
            Object[] data = (Object[])this.pendingSell.remove((Object)player.getUniqueId());
            if (data == null) {
                player.closeInventory();
                return;
            }
            ItemStack item = (ItemStack)data[0];
            double price = (Double)data[1];
            if (slot == 11) {
                ItemStack hand = player.getInventory().getItemInMainHand();
                if (hand == null || hand.getType().isAir() || !hand.isSimilar(item)) {
                    player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You are no longer holding that item!");
                    player.closeInventory();
                    return;
                }
                this.listings.add((Object)new Listing(player.getUniqueId(), player.getName(), item.clone(), price));
                player.getInventory().setItemInMainHand(null);
                player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Listed " + String.valueOf((Object)ChatColor.WHITE) + this.itemLabel(item) + String.valueOf((Object)ChatColor.GREEN) + " for " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(price));
                player.closeInventory();
            } else if (slot == 15) {
                player.closeInventory();
            }
        }
        if (isBuy) {
            Listing listing = (Listing)this.pendingBuy.remove((Object)player.getUniqueId());
            if (listing == null) {
                player.closeInventory();
                return;
            }
            if (slot == 11) {
                if (!this.listings.contains((Object)listing)) {
                    player.sendMessage(String.valueOf((Object)ChatColor.RED) + "That item was already sold!");
                    player.closeInventory();
                    return;
                }
                if (listing.sellerUUID.equals((Object)player.getUniqueId())) {
                    player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot buy your own listing!");
                    player.closeInventory();
                    return;
                }
                if (this.economy.getBalance(player) < listing.price) {
                    player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot afford this!");
                    player.closeInventory();
                    return;
                }
                if (player.getInventory().firstEmpty() == -1) {
                    player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Your inventory is full!");
                    player.closeInventory();
                    return;
                }
                this.economy.withdraw(player, listing.price);
                this.economy.addBalanceByUUID(listing.sellerUUID, listing.price);
                this.listings.remove((Object)listing);
                player.getInventory().addItem(new ItemStack[]{listing.item.clone()});
                player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Bought " + String.valueOf((Object)ChatColor.WHITE) + this.itemLabel(listing.item) + String.valueOf((Object)ChatColor.GREEN) + " for " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(listing.price));
                Player seller = Bukkit.getPlayer((UUID)listing.sellerUUID);
                if (seller != null) {
                    seller.sendMessage(String.valueOf((Object)ChatColor.GREEN) + player.getName() + " bought your " + this.itemLabel(listing.item) + " for " + this.economy.format(listing.price));
                }
                player.closeInventory();
            } else if (slot == 15) {
                player.closeInventory();
                this.openAH(player, 0);
            }
        }
    }

    private String itemLabel(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null && meta.hasDisplayName()) {
            return ChatColor.stripColor((String)meta.getDisplayName());
        }
        return this.formatName(item.getType().name());
    }

    private void openAH(Player player, int page) {
        int start;
        List<Listing> view = this.getView(player);
        int totalPages = Math.max((int)1, (int)((int)Math.ceil((double)((double)view.size() / 45.0))));
        if (page < 0) {
            page = 0;
        }
        if (page >= totalPages) {
            page = totalPages - 1;
        }
        String title = AH_TITLE_PREFIX + page;
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)title);
        for (int i = start = page * 45; i < Math.min((int)(start + 45), (int)view.size()); ++i) {
            ArrayList lore;
            ItemMeta meta;
            Listing listing = (Listing)view.get(i);
            ItemStack display = listing.item.clone();
            ItemMeta itemMeta = meta = display.hasItemMeta() && display.getItemMeta() != null ? display.getItemMeta() : Bukkit.getItemFactory().getItemMeta(display.getType());
            if (!meta.hasDisplayName()) {
                meta.setDisplayName(String.valueOf((Object)ChatColor.YELLOW) + this.formatName(display.getType().name()));
            }
            ArrayList arrayList = lore = meta.hasLore() && meta.getLore() != null ? new ArrayList((Collection)meta.getLore()) : new ArrayList();
            if (!lore.isEmpty()) {
                lore.add((Object)"");
            }
            lore.add((Object)(String.valueOf((Object)ChatColor.AQUA) + "Price: " + String.valueOf((Object)ChatColor.WHITE) + this.economy.format(listing.price)));
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Seller: " + String.valueOf((Object)ChatColor.WHITE) + listing.sellerName));
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Amount: " + String.valueOf((Object)ChatColor.WHITE) + listing.item.getAmount()));
            lore.add((Object)"");
            if (listing.sellerUUID.equals((Object)player.getUniqueId())) {
                lore.add((Object)(String.valueOf((Object)ChatColor.RED) + "Click to cancel listing"));
            } else {
                lore.add((Object)(String.valueOf((Object)ChatColor.GREEN) + "Click to buy!"));
            }
            meta.setLore((List)lore);
            display.setItemMeta(meta);
            inv.setItem(i - start, display);
        }
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fm = filler.getItemMeta();
        fm.setDisplayName(" ");
        filler.setItemMeta(fm);
        for (int i = 45; i < 54; ++i) {
            inv.setItem(i, filler);
        }
        if (page > 0) {
            ItemStack prev = new ItemStack(Material.ARROW);
            ItemMeta pm = prev.getItemMeta();
            pm.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + "< Previous");
            prev.setItemMeta(pm);
            inv.setItem(45, prev);
        }
        ItemStack myListings = new ItemStack(Material.CHEST);
        ItemMeta ml = myListings.getItemMeta();
        long myCount = this.listings.stream().filter(l -> l.sellerUUID.equals((Object)player.getUniqueId())).count();
        ml.setDisplayName(String.valueOf((Object)ChatColor.AQUA) + "My Listings (" + myCount + ")");
        ArrayList mll = new ArrayList();
        mll.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Click to view and cancel your listings"));
        ml.setLore((List)mll);
        myListings.setItemMeta(ml);
        inv.setItem(46, myListings);
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.RED) + "X Close");
        close.setItemMeta(cm);
        inv.setItem(47, close);
        ItemStack search = new ItemStack(Material.COMPASS);
        ItemMeta sm = search.getItemMeta();
        sm.setDisplayName(String.valueOf((Object)ChatColor.YELLOW) + "Search");
        ArrayList sl = new ArrayList();
        String currentFilter = (String)this.searchFilters.get((Object)player.getUniqueId());
        if (currentFilter != null && !currentFilter.isEmpty()) {
            sl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Active: " + String.valueOf((Object)ChatColor.WHITE) + currentFilter));
        } else {
            sl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "No filter active"));
        }
        sl.add((Object)"");
        sl.add((Object)(String.valueOf((Object)ChatColor.WHITE) + "/ah search <name>" + String.valueOf((Object)ChatColor.GRAY) + " to filter"));
        sl.add((Object)(String.valueOf((Object)ChatColor.WHITE) + "/ah search" + String.valueOf((Object)ChatColor.GRAY) + " to clear"));
        sm.setLore((List)sl);
        search.setItemMeta(sm);
        inv.setItem(48, search);
        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta im = info.getItemMeta();
        im.setDisplayName(String.valueOf((Object)ChatColor.GOLD) + "Auction House - Page " + (page + 1) + "/" + totalPages);
        ArrayList il = new ArrayList();
        il.add((Object)(String.valueOf((Object)ChatColor.GRAY) + view.size() + " listings shown" + (view.size() != this.listings.size() ? " (filtered)" : "")));
        il.add((Object)(String.valueOf((Object)ChatColor.YELLOW) + "Use /ah sell <price> to list"));
        im.setLore((List)il);
        info.setItemMeta(im);
        inv.setItem(49, info);
        SortMode mode = (SortMode)((Object)this.sortModes.getOrDefault((Object)player.getUniqueId(), (Object)SortMode.NONE));
        ItemStack sort = new ItemStack(Material.HOPPER);
        ItemMeta hm = sort.getItemMeta();
        hm.setDisplayName(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "Sort: " + String.valueOf((Object)ChatColor.WHITE) + this.sortLabel(mode));
        ArrayList hl = new ArrayList();
        hl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Click to cycle sort order"));
        hm.setLore((List)hl);
        sort.setItemMeta(hm);
        inv.setItem(50, sort);
        if (page < totalPages - 1) {
            ItemStack next = new ItemStack(Material.ARROW);
            ItemMeta nm = next.getItemMeta();
            nm.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + "Next >");
            next.setItemMeta(nm);
            inv.setItem(53, next);
        }
        player.openInventory(inv);
    }

    private String sortLabel(SortMode mode) {
        switch (mode.ordinal()) {
            case 1: {
                return "Price \u2191";
            }
            case 2: {
                return "Price \u2193";
            }
        }
        return "Off";
    }

    private void openMyListings(Player player) {
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)MY_LISTINGS_TITLE);
        List mine = (List)this.listings.stream().filter(l -> l.sellerUUID.equals((Object)player.getUniqueId())).collect(Collectors.toList());
        for (int i = 0; i < Math.min((int)mine.size(), (int)45); ++i) {
            ArrayList lore;
            ItemMeta meta;
            Listing listing = (Listing)mine.get(i);
            ItemStack display = listing.item.clone();
            ItemMeta itemMeta = meta = display.hasItemMeta() && display.getItemMeta() != null ? display.getItemMeta() : Bukkit.getItemFactory().getItemMeta(display.getType());
            if (!meta.hasDisplayName()) {
                meta.setDisplayName(String.valueOf((Object)ChatColor.YELLOW) + this.formatName(display.getType().name()));
            }
            ArrayList arrayList = lore = meta.hasLore() && meta.getLore() != null ? new ArrayList((Collection)meta.getLore()) : new ArrayList();
            if (!lore.isEmpty()) {
                lore.add((Object)"");
            }
            lore.add((Object)(String.valueOf((Object)ChatColor.AQUA) + "Price: " + String.valueOf((Object)ChatColor.WHITE) + this.economy.format(listing.price)));
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Amount: " + String.valueOf((Object)ChatColor.WHITE) + listing.item.getAmount()));
            lore.add((Object)"");
            lore.add((Object)(String.valueOf((Object)ChatColor.RED) + "Click to cancel and retrieve"));
            meta.setLore((List)lore);
            display.setItemMeta(meta);
            inv.setItem(i, display);
        }
        ItemStack filler = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta fm = filler.getItemMeta();
        fm.setDisplayName(" ");
        filler.setItemMeta(fm);
        for (int i = 45; i < 54; ++i) {
            inv.setItem(i, filler);
        }
        ItemStack back = new ItemStack(Material.ARROW);
        ItemMeta bm = back.getItemMeta();
        bm.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + "< Back to AH");
        back.setItemMeta(bm);
        inv.setItem(45, back);
        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta im = info.getItemMeta();
        im.setDisplayName(String.valueOf((Object)ChatColor.AQUA) + "My Listings (" + mine.size() + ")");
        ArrayList il = new ArrayList();
        il.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Click any item to cancel listing"));
        im.setLore((List)il);
        info.setItemMeta(im);
        inv.setItem(49, info);
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.RED) + "X Close");
        close.setItemMeta(cm);
        inv.setItem(53, close);
        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getWhoClicked();
        String title = event.getView().getTitle();
        if (title.equals((Object)MY_LISTINGS_TITLE)) {
            event.setCancelled(true);
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType().isAir()) {
                return;
            }
            int slot = event.getSlot();
            if (slot == 45 && clicked.getType() == Material.ARROW) {
                this.openAH(player, 0);
                return;
            }
            if (slot == 53 && clicked.getType() == Material.BARRIER) {
                player.closeInventory();
                return;
            }
            if (slot >= 45) {
                return;
            }
            List mine = (List)this.listings.stream().filter(l -> l.sellerUUID.equals((Object)player.getUniqueId())).collect(Collectors.toList());
            if (slot >= mine.size()) {
                return;
            }
            Listing listing = (Listing)mine.get(slot);
            this.listings.remove((Object)listing);
            HashMap leftover = player.getInventory().addItem(new ItemStack[]{listing.item});
            for (ItemStack drop : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Listing cancelled, item returned.");
            this.openMyListings(player);
            return;
        }
        if (!title.startsWith(AH_TITLE_PREFIX)) {
            return;
        }
        event.setCancelled(true);
        int page = 0;
        try {
            page = Integer.parseInt((String)title.replace((CharSequence)AH_TITLE_PREFIX, (CharSequence)""));
        }
        catch (NumberFormatException slot) {
            // empty catch block
        }
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }
        int slot = event.getSlot();
        if (slot == 45 && clicked.getType() == Material.ARROW) {
            this.openAH(player, page - 1);
            return;
        }
        if (slot == 53 && clicked.getType() == Material.ARROW) {
            this.openAH(player, page + 1);
            return;
        }
        if (slot == 47 && clicked.getType() == Material.BARRIER) {
            player.closeInventory();
            return;
        }
        if (slot == 46 && clicked.getType() == Material.CHEST) {
            this.openMyListings(player);
            return;
        }
        if (slot == 48 && clicked.getType() == Material.COMPASS) {
            player.closeInventory();
            player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Type " + String.valueOf((Object)ChatColor.WHITE) + "/ah search <item name>" + String.valueOf((Object)ChatColor.YELLOW) + " to filter, or " + String.valueOf((Object)ChatColor.WHITE) + "/ah search" + String.valueOf((Object)ChatColor.YELLOW) + " with nothing to clear it.");
            return;
        }
        if (slot == 50 && clicked.getType() == Material.HOPPER) {
            SortMode current = (SortMode)((Object)this.sortModes.getOrDefault((Object)player.getUniqueId(), (Object)SortMode.NONE));
            SortMode next = current == SortMode.NONE ? SortMode.PRICE_ASC : (current == SortMode.PRICE_ASC ? SortMode.PRICE_DESC : SortMode.NONE);
            this.sortModes.put((Object)player.getUniqueId(), (Object)next);
            this.openAH(player, 0);
            return;
        }
        if (slot >= 45) {
            return;
        }
        int listingIndex = page * 45 + slot;
        List<Listing> view = this.getView(player);
        if (listingIndex >= view.size()) {
            return;
        }
        Listing listing = (Listing)view.get(listingIndex);
        if (listing.sellerUUID.equals((Object)player.getUniqueId())) {
            this.listings.remove((Object)listing);
            HashMap leftover = player.getInventory().addItem(new ItemStack[]{listing.item});
            for (ItemStack drop : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Listing cancelled, item returned.");
            this.openAH(player, page);
        } else {
            if (!this.economy.withdraw(player, listing.price)) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Not enough money! Need " + this.economy.format(listing.price));
                return;
            }
            Player seller = Bukkit.getPlayer((UUID)listing.sellerUUID);
            if (seller != null) {
                this.economy.addBalance(seller, listing.price);
                seller.sendMessage(String.valueOf((Object)ChatColor.GREEN) + player.getName() + " bought your " + String.valueOf((Object)ChatColor.WHITE) + this.itemLabel(listing.item) + String.valueOf((Object)ChatColor.GREEN) + " for " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(listing.price));
                EconomyPlugin.getInstance().getScoreboardManager().updateScoreboard(seller);
            } else {
                this.economy.addBalanceByUUID(listing.sellerUUID, listing.price);
            }
            this.listings.remove((Object)listing);
            HashMap leftover = player.getInventory().addItem(new ItemStack[]{listing.item});
            for (ItemStack drop : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            EconomyPlugin.getInstance().getScoreboardManager().updateScoreboard(player);
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Bought " + String.valueOf((Object)ChatColor.WHITE) + this.itemLabel(listing.item) + String.valueOf((Object)ChatColor.GREEN) + " for " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(listing.price));
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(this.economy.getBalance(player)));
            this.openAH(player, page);
        }
    }

    private String formatName(String materialName) {
        String[] words = materialName.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            sb.append(Character.toUpperCase((char)word.charAt(0)));
            sb.append(word.substring(1)).append(" ");
        }
        return sb.toString().trim();
    }

    public static class Listing {
        public final UUID sellerUUID;
        public final String sellerName;
        public final ItemStack item;
        public final double price;

        public Listing(UUID sellerUUID, String sellerName, ItemStack item, double price) {
            this.sellerUUID = sellerUUID;
            this.sellerName = sellerName;
            this.item = item.clone();
            this.price = price;
        }
    }

    private static enum SortMode {
        NONE,
        PRICE_ASC,
        PRICE_DESC;

    }
}
