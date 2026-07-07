package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.PlayerSettings;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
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
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SettingsCommand
implements CommandExecutor,
Listener {
    private final PlayerSettings ps;
    private static final String TITLE_NOTIF = "settings_notif";
    private static final String TITLE_BOARD = "settings_board";
    private static final String TITLE_VISUAL = "settings_visual";
    private static final Object[][] NOTIF_LAYOUT = new Object[][]{{10, PlayerSettings.Setting.PUBLIC_CHAT, Material.BOOK, "Public Chat"}, {11, PlayerSettings.Setting.PRIVATE_MESSAGES, Material.PAPER, "Private Messages"}, {12, PlayerSettings.Setting.TPA_REQUESTS, Material.ENDER_PEARL, "TPA Requests"}, {13, PlayerSettings.Setting.TPA_HERE, Material.ENDER_EYE, "TPA Here Requests"}, {14, PlayerSettings.Setting.PAYMENT_ALERTS, Material.GOLD_INGOT, "Payment Alerts"}, {15, PlayerSettings.Setting.JOIN_MESSAGES, Material.OAK_DOOR, "Join/Leave Messages"}, {16, PlayerSettings.Setting.DEATH_MESSAGES, Material.SKELETON_SKULL, "Death Messages"}, {19, PlayerSettings.Setting.SHARD_ALERTS, Material.AMETHYST_SHARD, "Shard Alerts"}, {20, PlayerSettings.Setting.MOB_SPAWNS, Material.SPAWNER, "Mob Spawns"}, {21, PlayerSettings.Setting.BOUNTY, Material.DIAMOND, "Bounty Alerts"}, {22, PlayerSettings.Setting.TELEPORT_CONFIRM, Material.COMPASS, "Teleport Confirm"}};
    private static final Object[][] TURBO_LAYOUT = new Object[][]{{29, PlayerSettings.Setting.QUICK_BUY, Material.LIME_CONCRETE, "Quick Buy (TURBO+)"}, {30, PlayerSettings.Setting.QUICK_SELL, Material.EMERALD, "Quick Sell (TURBO+)"}, {31, PlayerSettings.Setting.NIGHT_VISION, Material.POTION, "Night Vision (TURBO+)"}};
    private static final Object[][] BOARD_LAYOUT = new Object[][]{{10, PlayerSettings.Setting.SCOREBOARD, Material.MAP, "Scoreboard (Master)"}, {12, PlayerSettings.Setting.SCOREBOARD_RANK, Material.NETHER_STAR, "Rank"}, {13, PlayerSettings.Setting.SCOREBOARD_MONEY, Material.EMERALD, "Money"}, {14, PlayerSettings.Setting.SCOREBOARD_SHARDS, Material.AMETHYST_SHARD, "Shards"}, {15, PlayerSettings.Setting.SCOREBOARD_KILLS, Material.DIAMOND_SWORD, "Kills"}, {16, PlayerSettings.Setting.SCOREBOARD_DEATHS, Material.SKELETON_SKULL, "Deaths"}, {19, PlayerSettings.Setting.SCOREBOARD_PING, Material.REDSTONE, "Ping"}, {20, PlayerSettings.Setting.SCOREBOARD_TIME, Material.CLOCK, "Playtime"}, {21, PlayerSettings.Setting.SCOREBOARD_ONLINE, Material.PLAYER_HEAD, "Online Count"}, {22, PlayerSettings.Setting.SCOREBOARD_KEY, Material.TRIPWIRE_HOOK, "Key Countdown"}};
    private static final Object[][] VISUAL_LAYOUT = new Object[][]{{12, PlayerSettings.Setting.TOTEM_PARTICLES, Material.TOTEM_OF_UNDYING, "Totem Particles"}, {13, PlayerSettings.Setting.EXPLOSION_PARTICLES, Material.TNT, "Explosion Particles"}, {14, PlayerSettings.Setting.EXPLOSION_SOUNDS, Material.NOTE_BLOCK, "Explosion Sounds"}};

    public SettingsCommand(PlayerSettings ps) {
        this.ps = ps;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            return true;
        }
        this.openNotif((Player)sender);
        return true;
    }

    private void openNotif(Player player) {
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)TITLE_NOTIF);
        UUID uuid = player.getUniqueId();
        boolean turbo = this.ps.isTurboPlus(uuid);
        this.fillBorder(inv);
        inv.setItem(4, this.infoItem(String.valueOf((Object)ChatColor.GOLD) + String.valueOf((Object)ChatColor.BOLD) + "Notification Settings", String.valueOf((Object)ChatColor.GRAY) + "Toggle your personal notification preferences"));
        this.setTabs(inv, 0);
        for (Object[] row : NOTIF_LAYOUT) {
            inv.setItem(((Integer)row[0]).intValue(), this.toggle(uuid, (PlayerSettings.Setting)((Object)row[1]), (Material)row[2], (String)row[3]));
        }
        inv.setItem(27, this.sectionLabel(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + String.valueOf((Object)ChatColor.BOLD) + "TURBO+ Perks" + (turbo ? "" : String.valueOf((Object)ChatColor.GRAY) + " (locked)")));
        for (Object[] row : TURBO_LAYOUT) {
            int slot = (Integer)row[0];
            PlayerSettings.Setting setting = (PlayerSettings.Setting)((Object)row[1]);
            Material mat = (Material)row[2];
            String label = (String)row[3];
            inv.setItem(slot, turbo ? this.toggle(uuid, setting, mat, label) : this.lockedItem(mat, label));
        }
        inv.setItem(46, this.actionBtn(Material.LIME_CONCRETE, String.valueOf((Object)ChatColor.GREEN) + String.valueOf((Object)ChatColor.BOLD) + "Enable All", String.valueOf((Object)ChatColor.GRAY) + "Turn on all notifications"));
        inv.setItem(52, this.actionBtn(Material.RED_CONCRETE, String.valueOf((Object)ChatColor.RED) + String.valueOf((Object)ChatColor.BOLD) + "Disable All", String.valueOf((Object)ChatColor.GRAY) + "Turn off all notifications"));
        player.openInventory(inv);
    }

    private void openBoard(Player player) {
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)TITLE_BOARD);
        UUID uuid = player.getUniqueId();
        this.fillBorder(inv);
        inv.setItem(4, this.infoItem(String.valueOf((Object)ChatColor.AQUA) + String.valueOf((Object)ChatColor.BOLD) + "Scoreboard Settings", String.valueOf((Object)ChatColor.GRAY) + "Toggle what shows on your sidebar"));
        this.setTabs(inv, 1);
        for (Object[] row : BOARD_LAYOUT) {
            inv.setItem(((Integer)row[0]).intValue(), this.toggle(uuid, (PlayerSettings.Setting)((Object)row[1]), (Material)row[2], (String)row[3]));
        }
        inv.setItem(46, this.actionBtn(Material.LIME_CONCRETE, String.valueOf((Object)ChatColor.GREEN) + String.valueOf((Object)ChatColor.BOLD) + "Enable All", String.valueOf((Object)ChatColor.GRAY) + "Show everything"));
        inv.setItem(52, this.actionBtn(Material.RED_CONCRETE, String.valueOf((Object)ChatColor.RED) + String.valueOf((Object)ChatColor.BOLD) + "Disable All", String.valueOf((Object)ChatColor.GRAY) + "Hide everything"));
        player.openInventory(inv);
    }

    private void openVisuals(Player player) {
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)TITLE_VISUAL);
        UUID uuid = player.getUniqueId();
        this.fillBorder(inv);
        inv.setItem(4, this.infoItem(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + String.valueOf((Object)ChatColor.BOLD) + "Visual Settings", String.valueOf((Object)ChatColor.GRAY) + "Toggle totem and explosion effects"));
        this.setTabs(inv, 2);
        for (Object[] row : VISUAL_LAYOUT) {
            inv.setItem(((Integer)row[0]).intValue(), this.toggle(uuid, (PlayerSettings.Setting)((Object)row[1]), (Material)row[2], (String)row[3]));
        }
        inv.setItem(46, this.actionBtn(Material.LIME_CONCRETE, String.valueOf((Object)ChatColor.GREEN) + String.valueOf((Object)ChatColor.BOLD) + "Enable All", String.valueOf((Object)ChatColor.GRAY) + "Show all effects"));
        inv.setItem(52, this.actionBtn(Material.RED_CONCRETE, String.valueOf((Object)ChatColor.RED) + String.valueOf((Object)ChatColor.BOLD) + "Disable All", String.valueOf((Object)ChatColor.GRAY) + "Hide all effects"));
        player.openInventory(inv);
    }

    private void setTabs(Inventory inv, int activeTab) {
        inv.setItem(0, this.tabItem(Material.BELL, activeTab == 0 ? String.valueOf((Object)ChatColor.YELLOW) + String.valueOf((Object)ChatColor.BOLD) + "Notifications" : String.valueOf((Object)ChatColor.GRAY) + "Notifications", activeTab == 0));
        inv.setItem(1, this.tabItem(Material.MAP, activeTab == 1 ? String.valueOf((Object)ChatColor.YELLOW) + String.valueOf((Object)ChatColor.BOLD) + "Scoreboard" : String.valueOf((Object)ChatColor.GRAY) + "Scoreboard", activeTab == 1));
        inv.setItem(2, this.tabItem(Material.TOTEM_OF_UNDYING, activeTab == 2 ? String.valueOf((Object)ChatColor.YELLOW) + String.valueOf((Object)ChatColor.BOLD) + "Visuals" : String.valueOf((Object)ChatColor.GRAY) + "Visuals", activeTab == 2));
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        String title = e.getView().getTitle();
        boolean isNotif = title.equals((Object)TITLE_NOTIF);
        boolean isBoard = title.equals((Object)TITLE_BOARD);
        boolean isVisual = title.equals((Object)TITLE_VISUAL);
        if (!(isNotif || isBoard || isVisual)) {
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
        UUID uuid = player.getUniqueId();
        int slot = e.getSlot();
        boolean turbo = this.ps.isTurboPlus(uuid);
        if (slot == 0 && !isNotif) {
            this.openNotif(player);
            return;
        }
        if (slot == 1 && !isBoard) {
            this.openBoard(player);
            return;
        }
        if (slot == 2 && !isVisual) {
            this.openVisuals(player);
            return;
        }
        if (slot == 46 || slot == 52) {
            Object[][] layout;
            boolean val;
            boolean bl = val = slot == 46;
            for (Object[] row : layout = isNotif ? NOTIF_LAYOUT : (isBoard ? BOARD_LAYOUT : VISUAL_LAYOUT)) {
                this.ps.set(uuid, (PlayerSettings.Setting)((Object)row[1]), val);
            }
            if (isNotif && turbo) {
                for (Object[] row : TURBO_LAYOUT) {
                    this.ps.set(uuid, (PlayerSettings.Setting)((Object)row[1]), val);
                }
            }
            if (isNotif) {
                this.openNotif(player);
            } else if (isBoard) {
                this.openBoard(player);
                this.refreshBoard(player);
            } else {
                this.openVisuals(player);
            }
            return;
        }
        if (isNotif) {
            for (Object[] row : NOTIF_LAYOUT) {
                if ((Integer)row[0] != slot) continue;
                this.ps.toggle(uuid, (PlayerSettings.Setting)((Object)row[1]));
                this.applyEffect(player, (PlayerSettings.Setting)((Object)row[1]));
                this.openNotif(player);
                return;
            }
            if (turbo) {
                for (Object[] row : TURBO_LAYOUT) {
                    if ((Integer)row[0] != slot) continue;
                    this.ps.toggle(uuid, (PlayerSettings.Setting)((Object)row[1]));
                    this.applyEffect(player, (PlayerSettings.Setting)((Object)row[1]));
                    this.openNotif(player);
                    return;
                }
            }
        }
        if (isBoard) {
            for (Object[] row : BOARD_LAYOUT) {
                if ((Integer)row[0] != slot) continue;
                this.ps.toggle(uuid, (PlayerSettings.Setting)((Object)row[1]));
                this.openBoard(player);
                this.refreshBoard(player);
                return;
            }
        }
        if (isVisual) {
            for (Object[] row : VISUAL_LAYOUT) {
                if ((Integer)row[0] != slot) continue;
                this.ps.toggle(uuid, (PlayerSettings.Setting)((Object)row[1]));
                this.openVisuals(player);
                return;
            }
        }
    }

    private void applyEffect(Player player, PlayerSettings.Setting setting) {
        if (setting == PlayerSettings.Setting.NIGHT_VISION) {
            if (this.ps.get(player.getUniqueId(), PlayerSettings.Setting.NIGHT_VISION)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false, false));
            } else {
                player.removePotionEffect(PotionEffectType.NIGHT_VISION);
            }
        }
    }

    private void refreshBoard(Player player) {
        EconomyPlugin.getInstance().getScoreboardManager().updateScoreboard(player);
    }

    private ItemStack toggle(UUID uuid, PlayerSettings.Setting setting, Material mat, String label) {
        boolean on = this.ps.get(uuid, setting);
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)(on ? ChatColor.GREEN : ChatColor.RED)) + String.valueOf((Object)ChatColor.BOLD) + label);
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + setting.description, "", String.valueOf((Object)ChatColor.GRAY) + "Status: " + (on ? String.valueOf((Object)ChatColor.GREEN) + "Enabled" : String.valueOf((Object)ChatColor.RED) + "Disabled"), "", String.valueOf((Object)(on ? ChatColor.RED : ChatColor.GREEN)) + "Click to " + (on ? "disable" : "enable")}));
        if (on) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
        }
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack lockedItem(Material mat, String label) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)ChatColor.DARK_GRAY) + String.valueOf((Object)ChatColor.BOLD) + label);
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.RED) + "Requires TURBO+ rank", String.valueOf((Object)ChatColor.GRAY) + "Purchase TURBO+ to unlock"}));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack tabItem(Material mat, String name, boolean active) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Collections.singletonList((Object)(active ? String.valueOf((Object)ChatColor.YELLOW) + "Currently viewing" : String.valueOf((Object)ChatColor.GRAY) + "Click to switch")));
        if (active) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
        }
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack infoItem(String name, String lore) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Collections.singletonList((Object)lore));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack sectionLabel(String name) {
        ItemStack item = new ItemStack(Material.MAGENTA_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Collections.emptyList());
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack actionBtn(Material mat, String name, String lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Collections.singletonList((Object)lore));
        item.setItemMeta(meta);
        return item;
    }

    private void fillBorder(Inventory inv) {
        ItemStack dark = this.pane(Material.BLACK_STAINED_GLASS_PANE);
        ItemStack gray = this.pane(Material.GRAY_STAINED_GLASS_PANE);
        ItemStack white = this.pane(Material.WHITE_STAINED_GLASS_PANE);
        for (int i = 0; i < 54; ++i) {
            inv.setItem(i, dark);
        }
        for (int row = 1; row <= 4; ++row) {
            for (int col = 1; col <= 7; ++col) {
                inv.setItem(row * 9 + col, gray);
            }
        }
        for (int col = 0; col < 9; ++col) {
            inv.setItem(45 + col, white);
        }
    }

    private ItemStack pane(Material mat) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(" ");
        item.setItemMeta(meta);
        return item;
    }
}
