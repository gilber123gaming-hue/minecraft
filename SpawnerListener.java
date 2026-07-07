package com.economy.plugin;

import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.SpawnerDataStore;
import com.economy.plugin.SpawnerManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

public class SpawnerListener
implements Listener {
    private final SpawnerManager spawnerManager;
    private final EconomyManager economy;
    private final Map<String, List<ItemStack>> lootStorage = new HashMap();
    private final Map<UUID, String> openSpawner = new HashMap();
    private final Map<UUID, Integer> openPage = new HashMap();
    private static final int GUI_SIZE = 54;
    private static final int SLOTS_PER_PAGE = 45;
    private static final int LOOT_AREA_END = 44;
    private static final int PREV_PAGE_SLOT = 45;
    private static final int DROP_SLOT = 47;
    private static final int SELL_SLOT = 49;
    private static final int INFO_SLOT = 51;
    private static final int NEXT_PAGE_SLOT = 53;
    private static final Set<Integer> BUTTON_SLOTS = new HashSet((Collection)Arrays.asList((Object[])new Integer[]{47, 49, 51, 45, 53}));

    public SpawnerListener(SpawnerManager spawnerManager, EconomyManager economy) {
        this.spawnerManager = spawnerManager;
        this.economy = economy;
        this.startProductionLoop();
    }

    private String keyOf(Location loc) {
        return loc.getWorld().getName() + "_" + loc.getBlockX() + "_" + loc.getBlockY() + "_" + loc.getBlockZ();
    }

    private void startProductionLoop() {
        Bukkit.getScheduler().runTaskTimer((Plugin)EconomyPlugin.getInstance(), () -> {
            Set validKeys = SpawnerDataStore.getAll().keySet();
            this.lootStorage.keySet().removeIf(key -> !validKeys.contains(key));
            for (Map.Entry entry : SpawnerDataStore.getAll().entrySet()) {
                String key2 = (String)entry.getKey();
                SpawnerDataStore.PlacedSpawner data = (SpawnerDataStore.PlacedSpawner)entry.getValue();
                List<ItemStack> drops = this.spawnerManager.getDrops(data.type, data.count);
                List storage = (List)this.lootStorage.computeIfAbsent((Object)key2, k -> new ArrayList());
                for (ItemStack drop : drops) {
                    this.mergeIntoStorage((List<ItemStack>)storage, drop);
                }
            }
        }, 1200L, 1200L);
    }

    private void mergeIntoStorage(List<ItemStack> storage, ItemStack drop) {
        for (ItemStack item : storage) {
            if (item.getType() != drop.getType() || item.getAmount() >= item.getMaxStackSize()) continue;
            int space = item.getMaxStackSize() - item.getAmount();
            int toAdd = Math.min((int)space, (int)drop.getAmount());
            item.setAmount(item.getAmount() + toAdd);
            drop.setAmount(drop.getAmount() - toAdd);
            if (drop.getAmount() > 0) continue;
            return;
        }
        while (drop.getAmount() > 0) {
            int stackAmount = Math.min((int)drop.getAmount(), (int)drop.getMaxStackSize());
            ItemStack newStack = drop.clone();
            newStack.setAmount(stackAmount);
            storage.add((Object)newStack);
            drop.setAmount(drop.getAmount() - stackAmount);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        ItemStack item = e.getItemInHand();
        SpawnerManager.SpawnerType type = this.spawnerManager.getSpawnerType(item);
        if (type == null) {
            return;
        }
        Location loc = e.getBlock().getLocation();
        String key = this.keyOf(loc);
        this.lootStorage.remove((Object)key);
        SpawnerDataStore.set(loc, type, e.getPlayer().getUniqueId());
        e.getPlayer().sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Placed a " + String.valueOf((Object)ChatColor.LIGHT_PURPLE) + type.displayName + " Spawner" + String.valueOf((Object)ChatColor.GREEN) + "! It will start producing drops every minute.");
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (e.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Block block = e.getClickedBlock();
        if (block == null || block.getType() != Material.SPAWNER) {
            return;
        }
        SpawnerDataStore.PlacedSpawner data = SpawnerDataStore.get(block.getLocation());
        if (data == null) {
            return;
        }
        Player player = e.getPlayer();
        ItemStack inHand = player.getInventory().getItemInMainHand();
        SpawnerManager.SpawnerType heldType = this.spawnerManager.getSpawnerType(inHand);
        e.setCancelled(true);
        if (heldType != null) {
            if (heldType != data.type) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You can only stack the same spawner type!");
                return;
            }
            int toAdd = player.isSneaking() ? inHand.getAmount() : 1;
            data.count += toAdd;
            SpawnerDataStore.save();
            inHand.setAmount(inHand.getAmount() - toAdd);
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Stacked! " + String.valueOf((Object)ChatColor.LIGHT_PURPLE) + data.type.displayName + " Spawner" + String.valueOf((Object)ChatColor.GREEN) + " x" + data.count);
            return;
        }
        String key = this.keyOf(block.getLocation());
        this.openSpawner.put((Object)player.getUniqueId(), (Object)key);
        this.openPage.put((Object)player.getUniqueId(), (Object)0);
        player.openInventory(this.buildGui(key, data, 0));
    }

    private List<ItemStack> getGroupedStorage(String key) {
        List storage = (List)this.lootStorage.computeIfAbsent((Object)key, k -> new ArrayList());
        LinkedHashMap grouped = new LinkedHashMap();
        for (ItemStack item : storage) {
            ((List)grouped.computeIfAbsent((Object)item.getType(), k -> new ArrayList())).add((Object)item);
        }
        ArrayList result = new ArrayList();
        for (List group : grouped.values()) {
            result.addAll((Collection)group);
        }
        return result;
    }

    private int getMaxPage(String key) {
        int size = this.getGroupedStorage(key).size();
        return Math.max((int)0, (int)((size - 1) / 45));
    }

    private Inventory buildGui(String key, SpawnerDataStore.PlacedSpawner data, int page) {
        int maxPage = this.getMaxPage(key);
        if (page > maxPage) {
            page = maxPage;
        }
        if (page < 0) {
            page = 0;
        }
        String pageLabel = maxPage > 0 ? " (Page " + (page + 1) + "/" + (maxPage + 1) + ")" : "";
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + String.valueOf((Object)ChatColor.BOLD) + data.count + " " + data.type.displayName + " Spawner" + String.valueOf((Object)ChatColor.GRAY) + pageLabel));
        List<ItemStack> grouped = this.getGroupedStorage(key);
        int start = page * 45;
        int end = Math.min((int)(start + 45), (int)grouped.size());
        for (int i = start; i < end; ++i) {
            inv.setItem(i - start, (ItemStack)grouped.get(i));
        }
        if (page > 0) {
            inv.setItem(45, this.makeButton(Material.ARROW, String.valueOf((Object)ChatColor.YELLOW) + "Previous Page", String.valueOf((Object)ChatColor.GRAY) + "Go to page " + page));
        }
        inv.setItem(47, this.makeButton(Material.HOPPER, String.valueOf((Object)ChatColor.YELLOW) + "Drop Loot", String.valueOf((Object)ChatColor.GRAY) + "Click to drop all loot on the ground"));
        inv.setItem(49, this.makeButton(Material.EMERALD, String.valueOf((Object)ChatColor.GREEN) + "Sell All", String.valueOf((Object)ChatColor.GRAY) + "Click to sell all stored loot"));
        inv.setItem(51, this.makeInfoButton((List<ItemStack>)((List)this.lootStorage.computeIfAbsent((Object)key, k -> new ArrayList()))));
        if (page < maxPage) {
            inv.setItem(53, this.makeButton(Material.ARROW, String.valueOf((Object)ChatColor.YELLOW) + "Next Page", String.valueOf((Object)ChatColor.GRAY) + "Go to page " + (page + 2)));
        }
        return inv;
    }

    private ItemStack makeButton(Material mat, String name, String lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Collections.singletonList((Object)lore));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack makeInfoButton(List<ItemStack> storage) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)ChatColor.AQUA) + String.valueOf((Object)ChatColor.BOLD) + "Storage Info");
        LinkedHashMap totals = new LinkedHashMap();
        for (ItemStack i : storage) {
            totals.merge((Object)i.getType(), (Object)i.getAmount(), Integer::sum);
        }
        ArrayList lore = new ArrayList();
        if (totals.isEmpty()) {
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "No items stored yet."));
        } else {
            for (Map.Entry e : totals.entrySet()) {
                String name = ((Material)e.getKey()).name().replace((CharSequence)"_", (CharSequence)" ").toLowerCase();
                name = Character.toUpperCase((char)name.charAt(0)) + name.substring(1);
                lore.add((Object)(String.valueOf((Object)ChatColor.WHITE) + name + ": " + String.valueOf((Object)ChatColor.YELLOW) + String.valueOf((Object)e.getValue())));
            }
        }
        meta.setLore((List)lore);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)e.getWhoClicked();
        String key = (String)this.openSpawner.get((Object)player.getUniqueId());
        if (key == null) {
            return;
        }
        Inventory top = e.getView().getTopInventory();
        boolean clickedTop = e.getClickedInventory() != null && e.getClickedInventory().equals((Object)top);
        int slot = e.getSlot();
        if (clickedTop && BUTTON_SLOTS.contains((Object)slot)) {
            e.setCancelled(true);
            if (slot == 47) {
                int page = (Integer)this.openPage.getOrDefault((Object)player.getUniqueId(), (Object)0);
                this.dropLoot(player, key, page);
            } else if (slot == 49) {
                this.sellLoot(player, key);
            } else if (slot == 45) {
                this.changePage(player, key, -1);
            } else if (slot == 53) {
                this.changePage(player, key, 1);
            }
            return;
        }
        if (!clickedTop && e.isShiftClick()) {
            e.setCancelled(true);
            return;
        }
        if (clickedTop && slot <= 44) {
            ItemStack cursor = e.getCursor();
            if (cursor != null && cursor.getType() != Material.AIR) {
                e.setCancelled(true);
                return;
            }
            UUID uuid = player.getUniqueId();
            Bukkit.getScheduler().runTask((Plugin)EconomyPlugin.getInstance(), () -> {
                this.syncCurrentPageFromGui(top, key, (Integer)this.openPage.getOrDefault((Object)uuid, (Object)0));
                this.refreshGui(player, key);
            });
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)e.getWhoClicked();
        String key = (String)this.openSpawner.get((Object)player.getUniqueId());
        if (key == null) {
            return;
        }
        Inventory top = e.getView().getTopInventory();
        Iterator iterator = e.getRawSlots().iterator();
        while (iterator.hasNext()) {
            int slot = (Integer)iterator.next();
            if (slot >= top.getSize()) continue;
            e.setCancelled(true);
            return;
        }
    }

    private void changePage(Player player, String key, int delta) {
        int current = (Integer)this.openPage.getOrDefault((Object)player.getUniqueId(), (Object)0);
        int maxPage = this.getMaxPage(key);
        int next = Math.max((int)0, (int)Math.min((int)maxPage, (int)(current + delta)));
        this.openPage.put((Object)player.getUniqueId(), (Object)next);
        this.refreshGui(player, key);
    }

    private void syncCurrentPageFromGui(Inventory top, String key, int page) {
        int i;
        List<ItemStack> grouped = this.getGroupedStorage(key);
        int start = page * 45;
        int end = Math.min((int)(start + 45), (int)grouped.size());
        ArrayList newStorage = new ArrayList();
        for (i = 0; i < start; ++i) {
            newStorage.add((Object)((ItemStack)grouped.get(i)));
        }
        for (i = 0; i < 45; ++i) {
            ItemStack item = top.getItem(i);
            if (item == null || item.getType() == Material.AIR) continue;
            newStorage.add((Object)item.clone());
        }
        for (i = end; i < grouped.size(); ++i) {
            newStorage.add((Object)((ItemStack)grouped.get(i)));
        }
        this.lootStorage.put((Object)key, (Object)newStorage);
    }

    private void refreshGui(Player player, String key) {
        int maxPage;
        SpawnerDataStore.PlacedSpawner data = this.findDataByKey(key);
        if (data == null) {
            return;
        }
        int page = (Integer)this.openPage.getOrDefault((Object)player.getUniqueId(), (Object)0);
        if (page > (maxPage = this.getMaxPage(key))) {
            page = maxPage;
        }
        this.openPage.put((Object)player.getUniqueId(), (Object)page);
        player.getOpenInventory().getTopInventory().setContents(this.buildGui(key, data, page).getContents());
    }

    private SpawnerDataStore.PlacedSpawner findDataByKey(String key) {
        return (SpawnerDataStore.PlacedSpawner)SpawnerDataStore.getAll().get((Object)key);
    }

    private void dropLoot(Player player, String key, int page) {
        List<ItemStack> grouped = this.getGroupedStorage(key);
        if (grouped.isEmpty()) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "No loot to drop!");
            return;
        }
        int start = page * 45;
        int end = Math.min((int)(start + 45), (int)grouped.size());
        if (start >= end) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "No loot to drop on this page!");
            return;
        }
        ArrayList pageItems = new ArrayList((Collection)grouped.subList(start, end));
        Vector direction = player.getLocation().getDirection().normalize();
        Location dropLoc = player.getLocation().add(direction.multiply(1.5));
        dropLoc.setY(player.getLocation().getY() + 1.0);
        for (ItemStack item : pageItems) {
            Item dropped = player.getWorld().dropItem(dropLoc, item);
            dropped.setVelocity(direction.multiply(0.4).setY(0.2));
        }
        ArrayList newStorage = new ArrayList();
        newStorage.addAll((Collection)grouped.subList(0, start));
        newStorage.addAll((Collection)grouped.subList(end, grouped.size()));
        this.lootStorage.put((Object)key, (Object)newStorage);
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Dropped this page's loot on the ground!");
        this.refreshGui(player, key);
    }

    private void sellLoot(Player player, String key) {
        List storage = (List)this.lootStorage.get((Object)key);
        if (storage == null || storage.isEmpty()) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "No loot to sell!");
            return;
        }
        double total = 0.0;
        for (ItemStack item : storage) {
            total += this.spawnerManager.getSellPrice(item.getType()) * (double)item.getAmount();
        }
        storage.clear();
        this.economy.addBalance(player, total);
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Sold all loot for " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(total) + String.valueOf((Object)ChatColor.GREEN) + "!");
        this.refreshGui(player, key);
    }

    @EventHandler
    public void onSpawnerBreak(BlockBreakEvent e) {
        int toTake;
        if (e.getBlock().getType() != Material.SPAWNER) {
            return;
        }
        SpawnerDataStore.PlacedSpawner data = SpawnerDataStore.get(e.getBlock().getLocation());
        if (data == null) {
            return;
        }
        e.setCancelled(true);
        Player player = e.getPlayer();
        boolean silkTouch = player.getInventory().getItemInMainHand().containsEnchantment(Enchantment.SILK_TOUCH);
        String key = this.keyOf(e.getBlock().getLocation());
        int count = data.count--;
        if (!silkTouch) {
            if (data.count <= 0) {
                e.getBlock().setType(Material.AIR);
                SpawnerDataStore.remove(e.getBlock().getLocation());
                this.lootStorage.remove((Object)key);
            } else {
                SpawnerDataStore.save();
            }
            return;
        }
        int n = toTake = player.isSneaking() ? Math.min((int)count, (int)64) : 1;
        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Inventory full!");
            return;
        }
        ItemStack stack = this.spawnerManager.createSpawnerItem(data.type);
        stack.setAmount(toTake);
        player.getInventory().addItem(new ItemStack[]{stack});
        data.count -= toTake;
        if (data.count <= 0) {
            e.getBlock().setType(Material.AIR);
            SpawnerDataStore.remove(e.getBlock().getLocation());
            this.lootStorage.remove((Object)key);
        } else {
            SpawnerDataStore.save();
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Took " + toTake + "x " + data.type.displayName + " Spawner. " + String.valueOf((Object)ChatColor.GRAY) + data.count + " remaining.");
        }
    }

    @EventHandler
    public void onVanillaMine(BlockBreakEvent e) {
        if (e.getBlock().getType() != Material.SPAWNER) {
            return;
        }
        if (SpawnerDataStore.get(e.getBlock().getLocation()) != null) {
            return;
        }
        ItemStack tool = e.getPlayer().getInventory().getItemInMainHand();
        if (!tool.containsEnchantment(Enchantment.SILK_TOUCH)) {
            return;
        }
        e.setCancelled(true);
        e.getBlock().setType(Material.AIR);
        SpawnerManager.SpawnerType[] types = SpawnerManager.SpawnerType.values();
        SpawnerManager.SpawnerType randomType = types[new Random().nextInt(types.length)];
        ItemStack spawnerItem = this.spawnerManager.createSpawnerItem(randomType);
        e.getBlock().getWorld().dropItemNaturally(e.getBlock().getLocation(), spawnerItem);
        e.getPlayer().sendMessage(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "\u2726 You found a " + randomType.displayName + " Spawner!");
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player)) {
            return;
        }
        Player player = (Player)e.getPlayer();
        this.openSpawner.remove((Object)player.getUniqueId());
        this.openPage.remove((Object)player.getUniqueId());
    }
}
