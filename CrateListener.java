package com.economy.plugin;

import com.economy.plugin.CombatManager;
import com.economy.plugin.CrateManager;
import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.ItemPriceManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

public class CrateListener
implements Listener {
    private final CrateManager crateManager;
    private final EconomyManager economy;
    private final CombatManager combatManager;
    private final Map<UUID, Long> shardBoosters = new HashMap();
    private static final Set<Material> LOG_TYPES = new HashSet((Collection)Arrays.asList((Object[])new Material[]{Material.OAK_LOG, Material.SPRUCE_LOG, Material.BIRCH_LOG, Material.JUNGLE_LOG, Material.ACACIA_LOG, Material.DARK_OAK_LOG, Material.MANGROVE_LOG, Material.CHERRY_LOG, Material.PALE_OAK_LOG, Material.BAMBOO_BLOCK, Material.OAK_WOOD, Material.SPRUCE_WOOD, Material.BIRCH_WOOD, Material.JUNGLE_WOOD, Material.ACACIA_WOOD, Material.DARK_OAK_WOOD}));
    private static final Set<Material> LEAF_TYPES = new HashSet((Collection)Arrays.asList((Object[])new Material[]{Material.OAK_LEAVES, Material.SPRUCE_LEAVES, Material.BIRCH_LEAVES, Material.JUNGLE_LEAVES, Material.ACACIA_LEAVES, Material.DARK_OAK_LEAVES, Material.MANGROVE_LEAVES, Material.CHERRY_LEAVES, Material.PALE_OAK_LEAVES, Material.AZALEA_LEAVES, Material.FLOWERING_AZALEA_LEAVES}));

    public CrateListener(CrateManager crateManager, EconomyManager economy, CombatManager combatManager) {
        this.crateManager = crateManager;
        this.economy = economy;
        this.combatManager = combatManager;
        this.startBoostCountdownTask();
    }

    private void startBoostCountdownTask() {
        Bukkit.getScheduler().runTaskTimer((Plugin)EconomyPlugin.getInstance(), () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                ItemStack tool;
                Long boosterExp;
                ArrayList active = new ArrayList();
                if (this.combatManager != null && this.combatManager.isInCombat(player)) {
                    active.add((Object)(String.valueOf((Object)ChatColor.RED) + String.valueOf((Object)ChatColor.BOLD) + "COMBAT " + String.valueOf((Object)ChatColor.RED) + this.combatManager.getSecondsLeft(player) + "s"));
                }
                if ((boosterExp = (Long)this.shardBoosters.get((Object)player.getUniqueId())) != null && System.currentTimeMillis() < boosterExp) {
                    active.add((Object)(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "\u2726 Shard Booster: " + this.formatDuration(boosterExp - System.currentTimeMillis())));
                }
                if ((tool = player.getInventory().getItemInMainHand()) != null && tool.getItemMeta() != null) {
                    long left;
                    long exp;
                    ItemMeta meta = tool.getItemMeta();
                    NamespacedKey drillKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "drill_pickaxe");
                    NamespacedKey chopKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "tree_chopper");
                    NamespacedKey chopExpKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "tree_chopper_expires");
                    NamespacedKey sellKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "sell_axe");
                    NamespacedKey sellExpKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "sell_axe_expires");
                    if (meta.getPersistentDataContainer().has(drillKey, PersistentDataType.LONG)) {
                        exp = (Long)meta.getPersistentDataContainer().get(drillKey, PersistentDataType.LONG);
                        left = exp - System.currentTimeMillis();
                        if (left > 0L) {
                            active.add((Object)(String.valueOf((Object)ChatColor.AQUA) + "\u26cf Drill: " + this.formatDuration(left)));
                            this.updateCountdownLore(tool, left);
                        }
                    } else if (meta.getPersistentDataContainer().has(chopKey, PersistentDataType.INTEGER)) {
                        if (meta.getPersistentDataContainer().has(chopExpKey, PersistentDataType.LONG) && (left = (exp = ((Long)meta.getPersistentDataContainer().get(chopExpKey, PersistentDataType.LONG)).longValue()) - System.currentTimeMillis()) > 0L) {
                            active.add((Object)(String.valueOf((Object)ChatColor.GREEN) + "\ud83c\udf33 Tree Chopper: " + this.formatDuration(left)));
                            this.updateCountdownLore(tool, left);
                        }
                    } else if (meta.getPersistentDataContainer().has(sellKey, PersistentDataType.INTEGER) && meta.getPersistentDataContainer().has(sellExpKey, PersistentDataType.LONG) && (left = (exp = ((Long)meta.getPersistentDataContainer().get(sellExpKey, PersistentDataType.LONG)).longValue()) - System.currentTimeMillis()) > 0L) {
                        active.add((Object)(String.valueOf((Object)ChatColor.GOLD) + "$ Sell Axe: " + this.formatDuration(left)));
                        this.updateCountdownLore(tool, left);
                    }
                }
                if (active.isEmpty()) continue;
                String msg = String.join((CharSequence)(String.valueOf((Object)ChatColor.GRAY) + " | "), (Iterable)active);
                player.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent)new TextComponent(msg));
            }
        }, 0L, 20L);
    }

    private void updateCountdownLore(ItemStack item, long msLeft) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        ArrayList lore = meta.hasLore() ? new ArrayList((Collection)meta.getLore()) : new ArrayList();
        String timeLine = String.valueOf((Object)ChatColor.GRAY) + "Time Left: " + String.valueOf((Object)ChatColor.WHITE) + this.formatDuration(msLeft);
        boolean replaced = false;
        for (int i = 0; i < lore.size(); ++i) {
            if (!ChatColor.stripColor((String)((String)lore.get(i))).startsWith("Time Left:")) continue;
            lore.set(i, (Object)timeLine);
            replaced = true;
            break;
        }
        if (!replaced) {
            lore.add((Object)timeLine);
        }
        meta.setLore((List)lore);
        item.setItemMeta(meta);
    }

    private String formatDuration(long millis) {
        long totalSeconds = millis / 1000L;
        long hours = totalSeconds / 3600L;
        long minutes = totalSeconds % 3600L / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0L) {
            return hours + "h " + minutes + "m " + seconds + "s";
        }
        return minutes + "m " + seconds + "s";
    }

    public boolean hasShardBooster(UUID uuid) {
        Long expires = (Long)this.shardBoosters.get((Object)uuid);
        if (expires == null) {
            return false;
        }
        if (System.currentTimeMillis() > expires) {
            this.shardBoosters.remove((Object)uuid);
            return false;
        }
        return true;
    }

    @EventHandler
    public void onDrink(PlayerItemConsumeEvent e) {
        ItemStack item = e.getItem();
        if (item == null) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        NamespacedKey nk = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "shard_booster");
        if (!meta.getPersistentDataContainer().has(nk, PersistentDataType.INTEGER)) {
            return;
        }
        long expiresAt = System.currentTimeMillis() + 172800000L;
        this.shardBoosters.put((Object)e.getPlayer().getUniqueId(), (Object)expiresAt);
        e.getPlayer().sendMessage(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "\u2726 Shard Booster activated! 2x Shards for 48 hours.");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        this.shardBoosters.entrySet().removeIf(entry -> System.currentTimeMillis() > (Long)entry.getValue());
    }

    @EventHandler
    public void onDrillBreak(BlockBreakEvent e) {
        int[][] offsets;
        Player player = e.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (tool == null) {
            return;
        }
        ItemMeta meta = tool.getItemMeta();
        if (meta == null) {
            return;
        }
        NamespacedKey drillKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "drill_pickaxe");
        if (!meta.getPersistentDataContainer().has(drillKey, PersistentDataType.LONG)) {
            return;
        }
        long expires = (Long)meta.getPersistentDataContainer().get(drillKey, PersistentDataType.LONG);
        if (System.currentTimeMillis() > expires) {
            player.getInventory().setItemInMainHand(null);
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Your Drill Pickaxe has expired and crumbled away!");
            return;
        }
        Block center = e.getBlock();
        if (center.getType() == Material.AIR) {
            return;
        }
        Vector dir = player.getLocation().getDirection();
        double ax = Math.abs((double)dir.getX());
        double ay = Math.abs((double)dir.getY());
        double az = Math.abs((double)dir.getZ());
        if (ay > ax && ay > az) {
            offsets = new int[][]{{-1, -1, 0}, {0, -1, 0}, {1, -1, 0}, {-1, 0, 0}, {1, 0, 0}, {-1, 1, 0}, {0, 1, 0}, {1, 1, 0}};
            offsets = new int[][]{{-1, 0, -1}, {0, 0, -1}, {1, 0, -1}, {-1, 0, 0}, {1, 0, 0}, {-1, 0, 1}, {0, 0, 1}, {1, 0, 1}};
        } else {
            offsets = ax > az ? new int[][]{{0, -1, -1}, {0, 0, -1}, {0, 1, -1}, {0, -1, 0}, {0, 1, 0}, {0, -1, 1}, {0, 0, 1}, {0, 1, 1}} : new int[][]{{-1, -1, 0}, {0, -1, 0}, {1, -1, 0}, {-1, 0, 0}, {1, 0, 0}, {-1, 1, 0}, {0, 1, 0}, {1, 1, 0}};
        }
        for (int[] off : offsets) {
            Block b = center.getRelative(off[0], off[1], off[2]);
            if (b.getType() == Material.AIR || b.getType() == Material.BEDROCK) continue;
            b.breakNaturally(tool);
        }
    }

    @EventHandler
    public void onTreeChop(BlockBreakEvent e) {
        Block start;
        Player player = e.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (tool == null) {
            return;
        }
        ItemMeta meta = tool.getItemMeta();
        if (meta == null) {
            return;
        }
        NamespacedKey chopKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "tree_chopper");
        if (!meta.getPersistentDataContainer().has(chopKey, PersistentDataType.INTEGER)) {
            return;
        }
        NamespacedKey chopExpKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "tree_chopper_expires");
        if (meta.getPersistentDataContainer().has(chopExpKey, PersistentDataType.LONG)) {
            long expires = (Long)meta.getPersistentDataContainer().get(chopExpKey, PersistentDataType.LONG);
            if (System.currentTimeMillis() > expires) {
                player.getInventory().setItemInMainHand(null);
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Your Tree Chopper has expired!");
                return;
            }
        }
        if (!LOG_TYPES.contains((Object)(start = e.getBlock()).getType())) {
            return;
        }
        HashSet toBreak = new HashSet();
        LinkedList queue = new LinkedList();
        queue.add((Object)start);
        toBreak.add((Object)start);
        while (!queue.isEmpty() && toBreak.size() < 1000) {
            Block current = (Block)queue.poll();
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dy = -1; dy <= 1; ++dy) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        Material m;
                        Block neighbor = current.getRelative(dx, dy, dz);
                        if (toBreak.contains((Object)neighbor) || !LOG_TYPES.contains((Object)(m = neighbor.getType())) && !LEAF_TYPES.contains((Object)m)) continue;
                        toBreak.add((Object)neighbor);
                        queue.add((Object)neighbor);
                    }
                }
            }
        }
        for (Block b : toBreak) {
            if (b.equals((Object)start)) continue;
            b.breakNaturally(tool);
        }
    }

    @EventHandler
    public void onSellAxe(BlockBreakEvent e) {
        Block block;
        Player player = e.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (tool == null) {
            return;
        }
        ItemMeta meta = tool.getItemMeta();
        if (meta == null) {
            return;
        }
        NamespacedKey sellKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "sell_axe");
        if (!meta.getPersistentDataContainer().has(sellKey, PersistentDataType.INTEGER)) {
            return;
        }
        NamespacedKey sellExpKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "sell_axe_expires");
        if (meta.getPersistentDataContainer().has(sellExpKey, PersistentDataType.LONG)) {
            long expires = (Long)meta.getPersistentDataContainer().get(sellExpKey, PersistentDataType.LONG);
            if (System.currentTimeMillis() > expires) {
                player.getInventory().setItemInMainHand(null);
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Your Sell Axe has expired!");
                return;
            }
        }
        if ((block = e.getBlock()).getType() != Material.CHEST && block.getType() != Material.TRAPPED_CHEST) {
            return;
        }
        e.setCancelled(true);
        Chest chest = (Chest)block.getState();
        Inventory inv = chest.getInventory();
        ItemPriceManager priceManager = EconomyPlugin.getInstance().getPriceManager();
        double total = 0.0;
        for (ItemStack item : inv.getContents()) {
            ItemPriceManager.ItemEntry entry;
            if (item == null || item.getType() == Material.AIR || (entry = priceManager.getByMaterial(item.getType())) == null || !(entry.sellPrice > 0.0)) continue;
            total += entry.sellPrice * (double)item.getAmount();
        }
        if (total <= 0.0) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Nothing in this chest could be sold!");
            return;
        }
        inv.clear();
        this.economy.addBalance(player, total);
        player.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2714 Sell Axe: Sold chest contents for " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(total) + String.valueOf((Object)ChatColor.GOLD) + "!");
    }
}
