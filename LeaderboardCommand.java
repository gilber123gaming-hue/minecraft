package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.NumberFormatUtil;
import com.economy.plugin.ScoreboardManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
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
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;

public class LeaderboardCommand
implements CommandExecutor,
Listener {
    private final EconomyManager economy;
    private final ScoreboardManager scoreboardManager;
    private static final String TITLE_PREFIX = "lb:";
    private static final int PAGE_SIZE = 10;

    public LeaderboardCommand(EconomyManager economy, ScoreboardManager scoreboardManager) {
        this.economy = economy;
        this.scoreboardManager = scoreboardManager;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this.");
            return true;
        }
        this.openGui((Player)sender, Category.BALANCE);
        return true;
    }

    public void openGui(Player player, Category cat) {
        int i;
        String title = TITLE_PREFIX + cat.name();
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)title);
        ItemStack dark = this.pane(Material.BLACK_STAINED_GLASS_PANE);
        ItemStack gray = this.pane(Material.GRAY_STAINED_GLASS_PANE);
        for (i = 0; i < 54; ++i) {
            inv.setItem(i, dark);
        }
        for (i = 9; i <= 44; ++i) {
            inv.setItem(i, gray);
        }
        Category[] cats = Category.values();
        for (int i2 = 0; i2 < cats.length && i2 < 9; ++i2) {
            Category c = cats[i2];
            boolean active = c == cat;
            ItemStack tab = new ItemStack(c.icon);
            ItemMeta m = tab.getItemMeta();
            m.setDisplayName((active ? String.valueOf((Object)c.color) + String.valueOf((Object)ChatColor.BOLD) : String.valueOf((Object)ChatColor.GRAY)) + c.display);
            m.setLore(Collections.singletonList((Object)(active ? String.valueOf((Object)ChatColor.YELLOW) + "Currently viewing" : String.valueOf((Object)ChatColor.GRAY) + "Click to view")));
            if (active) {
                m.addEnchant(Enchantment.UNBREAKING, 1, true);
                m.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
            }
            tab.setItemMeta(m);
            inv.setItem(i2, tab);
        }
        List<Map.Entry<UUID, ? extends Number>> sorted = this.getSorted(cat);
        int[] slots = new int[]{10, 11, 12, 13, 14, 15, 16, 17, 19, 20};
        int[] entrySlots = new int[]{10, 12, 14, 16, 18, 28, 30, 32, 34, 36};
        String[] medals = new String[]{"\u00a76\u00a7l\ud83e\udd47", "\u00a77\u00a7l\ud83e\udd48", "\u00a7e\u00a7l\ud83e\udd49", "\u00a7f#4", "\u00a7f#5", "\u00a7f#6", "\u00a7f#7", "\u00a7f#8", "\u00a7f#9", "\u00a7f#10"};
        for (int i3 = 0; i3 < Math.min((int)sorted.size(), (int)10); ++i3) {
            Map.Entry entry = (Map.Entry)sorted.get(i3);
            OfflinePlayer op = Bukkit.getOfflinePlayer((UUID)((UUID)entry.getKey()));
            String name = op.getName() != null ? op.getName() : "Unknown";
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta sm = (SkullMeta)head.getItemMeta();
            if (op.getName() != null) {
                sm.setOwningPlayer(op);
            }
            sm.setDisplayName(medals[i3] + " " + String.valueOf((Object)ChatColor.WHITE) + name);
            ArrayList lore = new ArrayList();
            lore.add((Object)"");
            lore.add((Object)(String.valueOf((Object)cat.color) + cat.display + ": " + String.valueOf((Object)ChatColor.WHITE) + this.formatValue(cat, (Number)entry.getValue(), (UUID)entry.getKey())));
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Balance: " + String.valueOf((Object)ChatColor.GREEN) + this.economy.format(this.economy.getBalanceByUUID((UUID)entry.getKey()))));
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Kills: " + String.valueOf((Object)ChatColor.RED) + this.scoreboardManager.getKillsByUUID((UUID)entry.getKey())));
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Deaths: " + String.valueOf((Object)ChatColor.DARK_RED) + this.scoreboardManager.getDeathsByUUID((UUID)entry.getKey())));
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Playtime: " + String.valueOf((Object)ChatColor.AQUA) + this.scoreboardManager.getPlaytimeByUUID((UUID)entry.getKey())));
            lore.add((Object)"");
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Rank #" + (i3 + 1) + " on " + cat.display + " leaderboard"));
            sm.setLore((List)lore);
            head.setItemMeta((ItemMeta)sm);
            inv.setItem(entrySlots[i3], head);
        }
        ItemStack title2 = new ItemStack(Material.PAPER);
        ItemMeta tm = title2.getItemMeta();
        tm.setDisplayName(String.valueOf((Object)cat.color) + String.valueOf((Object)ChatColor.BOLD) + "Top 10 \u2014 " + cat.display);
        tm.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Showing global leaderboard", String.valueOf((Object)ChatColor.GRAY) + "Click a tab to switch category"}));
        title2.setItemMeta(tm);
        inv.setItem(49, title2);
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.RED) + "Close");
        close.setItemMeta(cm);
        inv.setItem(53, close);
        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        String title = e.getView().getTitle();
        if (!title.startsWith(TITLE_PREFIX)) {
            return;
        }
        e.setCancelled(true);
        if (e.getClickedInventory() == null) {
            return;
        }
        if (!e.getClickedInventory().equals((Object)e.getView().getTopInventory())) {
            return;
        }
        Player player = (Player)e.getWhoClicked();
        int slot = e.getSlot();
        if (slot == 53) {
            player.closeInventory();
            return;
        }
        Category[] cats = Category.values();
        if (slot < cats.length) {
            this.openGui(player, cats[slot]);
        }
    }

    public List<Map.Entry<UUID, ? extends Number>> getSorted(Category cat) {
        ArrayList list = new ArrayList((Collection)(switch (cat.ordinal()) {
            case 0 -> this.economy.getAllBalances();
            case 1 -> this.getShardsMap();
            case 2 -> this.getKillsMap();
            case 3 -> this.getDeathsMap();
            case 4 -> this.getPlaytimeMap();
            case 5 -> this.getKdrMap();
            default -> this.economy.getAllBalances();
        }).entrySet());
        list.sort((a, b) -> Double.compare((double)((Number)b.getValue()).doubleValue(), (double)((Number)a.getValue()).doubleValue()));
        return list;
    }

    private Map<UUID, Double> getShardsMap() {
        HashMap m = new HashMap();
        for (UUID uuid : this.economy.getAllBalances().keySet()) {
            m.put((Object)uuid, (Object)this.economy.getShardsByUUID(uuid));
        }
        return m;
    }

    private Map<UUID, Double> getKillsMap() {
        HashMap m = new HashMap();
        for (UUID uuid : this.economy.getAllBalances().keySet()) {
            m.put((Object)uuid, (Object)this.scoreboardManager.getKillsByUUID(uuid));
        }
        return m;
    }

    private Map<UUID, Double> getDeathsMap() {
        HashMap m = new HashMap();
        for (UUID uuid : this.economy.getAllBalances().keySet()) {
            m.put((Object)uuid, (Object)this.scoreboardManager.getDeathsByUUID(uuid));
        }
        return m;
    }

    private Map<UUID, Double> getPlaytimeMap() {
        HashMap m = new HashMap();
        for (UUID uuid : this.economy.getAllBalances().keySet()) {
            String pt = this.scoreboardManager.getPlaytimeByUUID(uuid);
            m.put((Object)uuid, (Object)this.parsePlaytimeToMinutes(pt));
        }
        return m;
    }

    private Map<UUID, Double> getKdrMap() {
        HashMap m = new HashMap();
        for (UUID uuid : this.economy.getAllBalances().keySet()) {
            int k = this.scoreboardManager.getKillsByUUID(uuid);
            int d = this.scoreboardManager.getDeathsByUUID(uuid);
            m.put((Object)uuid, (Object)(d == 0 ? (double)k : (double)k / (double)d));
        }
        return m;
    }

    private double parsePlaytimeToMinutes(String pt) {
        try {
            String[] parts = pt.replace((CharSequence)"h", (CharSequence)"").replace((CharSequence)"m", (CharSequence)"").trim().split("\\s+");
            if (parts.length == 2) {
                return Long.parseLong((String)parts[0]) * 60L + Long.parseLong((String)parts[1]);
            }
            if (parts.length == 1) {
                return Long.parseLong((String)parts[0]);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return 0.0;
    }

    public String formatValue(Category cat, Number value, UUID uuid) {
        switch (cat.ordinal()) {
            case 0: {
                return this.economy.format(value.doubleValue());
            }
            case 1: {
                return NumberFormatUtil.format(value.intValue());
            }
            case 2: {
                return String.valueOf((int)value.intValue());
            }
            case 3: {
                return String.valueOf((int)value.intValue());
            }
            case 4: {
                return this.scoreboardManager.getPlaytimeByUUID(uuid);
            }
            case 5: {
                return String.format((String)"%.2f", (Object[])new Object[]{value.doubleValue()});
            }
        }
        return value.toString();
    }

    public List<String> getLeaderboardText(Category cat) {
        ArrayList lines = new ArrayList();
        String[] medals = new String[]{"\u00a76\u00a7l1st", "\u00a77\u00a7l2nd", "\u00a7e\u00a7l3rd", "\u00a7f4th", "\u00a7f5th", "\u00a7f6th", "\u00a7f7th", "\u00a7f8th", "\u00a7f9th", "\u00a7f10th"};
        List<Map.Entry<UUID, ? extends Number>> sorted = this.getSorted(cat);
        lines.add((Object)(String.valueOf((Object)cat.color) + String.valueOf((Object)ChatColor.BOLD) + "\u2014 " + cat.display + " \u2014"));
        for (int i = 0; i < Math.min((int)sorted.size(), (int)10); ++i) {
            UUID uuid = (UUID)((Map.Entry)sorted.get(i)).getKey();
            OfflinePlayer op = Bukkit.getOfflinePlayer((UUID)uuid);
            String name = op.getName() != null ? op.getName() : "Unknown";
            String val = this.formatValue(cat, (Number)((Map.Entry)sorted.get(i)).getValue(), uuid);
            lines.add((Object)(medals[i] + " " + String.valueOf((Object)ChatColor.WHITE) + name + String.valueOf((Object)ChatColor.GRAY) + " - " + String.valueOf((Object)cat.color) + val));
        }
        return lines;
    }

    private ItemStack pane(Material mat) {
        ItemStack item = new ItemStack(mat);
        ItemMeta m = item.getItemMeta();
        m.setDisplayName(" ");
        item.setItemMeta(m);
        return item;
    }

    public static enum Category {
        BALANCE("Balance", Material.EMERALD, ChatColor.GREEN),
        SHARDS("Shards", Material.AMETHYST_SHARD, ChatColor.LIGHT_PURPLE),
        KILLS("Kills", Material.DIAMOND_SWORD, ChatColor.RED),
        DEATHS("Deaths", Material.SKELETON_SKULL, ChatColor.DARK_RED),
        PLAYTIME("Playtime", Material.CLOCK, ChatColor.AQUA),
        KDR("K/D Ratio", Material.GOLDEN_SWORD, ChatColor.GOLD);

        public final String display;
        public final Material icon;
        public final ChatColor color;

        private Category(String display, Material icon, ChatColor color) {
            this.display = display;
            this.icon = icon;
            this.color = color;
        }
    }
}
