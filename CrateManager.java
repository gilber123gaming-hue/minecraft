package com.economy.plugin;

import com.economy.plugin.CrateRewards;
import com.economy.plugin.CrateType;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.KeyManager;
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
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class CrateManager
implements Listener {
    private final KeyManager keyManager;
    private final Map<UUID, String> openGui = new HashMap();
    private final Map<UUID, Integer> pendingSlot = new HashMap();
    private static final String TITLE_HUB = "crate_hub";
    private static final String HUB_DISPLAY = String.valueOf((Object)ChatColor.GOLD) + String.valueOf((Object)ChatColor.BOLD) + "\u2726 TURBO's Crates";
    private static final String TITLE_PICK = "crate_pick_";
    private static final String TITLE_CONFIRM = "crate_confirm_";
    private static final String HUB = "hub";
    private static final String CRATE_PREFIX = "crate_";
    private static final String CONFIRM_PREFIX = "confirm_";

    public CrateManager(KeyManager keyManager) {
        this.keyManager = keyManager;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public void openHub(Player player) {
        Inventory inv = Bukkit.createInventory(null, (int)27, (String)HUB_DISPLAY);
        int[] slots = new int[]{10, 13, 16};
        CrateType[] types = CrateType.values();
        for (int i = 0; i < types.length && i < slots.length; ++i) {
            CrateType type = types[i];
            int keys = this.keyManager.getKeys(player.getUniqueId(), type);
            ItemStack icon = new ItemStack(type.crateBlock);
            ItemMeta meta = icon.getItemMeta();
            meta.setDisplayName(String.valueOf((Object)type.color) + String.valueOf((Object)ChatColor.BOLD) + type.displayName);
            meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Keys: " + String.valueOf((Object)ChatColor.YELLOW) + keys, "", String.valueOf((Object)ChatColor.GRAY) + "Click to open"}));
            icon.setItemMeta(meta);
            inv.setItem(slots[i], icon);
        }
        ItemStack pane = this.pane(Material.BLACK_STAINED_GLASS_PANE);
        for (int i = 0; i < 27; ++i) {
            if (inv.getItem(i) != null) continue;
            inv.setItem(i, pane);
        }
        this.openGui.put((Object)player.getUniqueId(), (Object)HUB);
        this.pendingSlot.remove((Object)player.getUniqueId());
        player.openInventory(inv);
    }

    private void openCrateGui(Player player, CrateType type) {
        Inventory inv = Bukkit.createInventory(null, (int)54, (String)(TITLE_PICK + type.name()));
        ItemStack pane = this.pane(Material.GRAY_STAINED_GLASS_PANE);
        for (int i = 0; i < 54; ++i) {
            inv.setItem(i, pane);
        }
        List<ItemStack> rewards = CrateRewards.getRewards(type);
        for (int i = 0; i < rewards.size() && i < 9; ++i) {
            inv.setItem(i, this.hintItem((ItemStack)rewards.get(i), String.valueOf((Object)ChatColor.YELLOW) + "Click to select"));
        }
        int keys = this.keyManager.getKeys(player.getUniqueId(), type);
        inv.setItem(45, this.btn(Material.ARROW, String.valueOf((Object)ChatColor.YELLOW) + "\u25c0 Back", String.valueOf((Object)ChatColor.GRAY) + "Return to crate menu"));
        inv.setItem(49, this.keyBtn(type, keys));
        this.openGui.put((Object)player.getUniqueId(), (Object)(CRATE_PREFIX + type.name()));
        this.pendingSlot.remove((Object)player.getUniqueId());
        player.openInventory(inv);
    }

    private void openConfirmGui(Player player, CrateType type, int rewardSlot) {
        Inventory inv = Bukkit.createInventory(null, (int)27, (String)(TITLE_CONFIRM + type.name()));
        ItemStack pane = this.pane(Material.GRAY_STAINED_GLASS_PANE);
        for (int i = 0; i < 27; ++i) {
            inv.setItem(i, pane);
        }
        List<ItemStack> rewards = CrateRewards.getRewards(type);
        if (rewardSlot < rewards.size()) {
            inv.setItem(13, this.hintItem((ItemStack)rewards.get(rewardSlot), String.valueOf((Object)ChatColor.GREEN) + "This is what you will receive"));
        }
        int keys = this.keyManager.getKeys(player.getUniqueId(), type);
        inv.setItem(11, this.btn(Material.ARROW, String.valueOf((Object)ChatColor.YELLOW) + "\u25c0 Back", String.valueOf((Object)ChatColor.GRAY) + "Choose a different item"));
        inv.setItem(15, keys > 0 ? this.btn(Material.LIME_CONCRETE, String.valueOf((Object)ChatColor.GREEN) + String.valueOf((Object)ChatColor.BOLD) + "\u2714 CONFIRM", String.valueOf((Object)ChatColor.GRAY) + "Uses 1 " + type.displayName + " Key") : this.btn(Material.RED_CONCRETE, String.valueOf((Object)ChatColor.RED) + String.valueOf((Object)ChatColor.BOLD) + "NO KEY", String.valueOf((Object)ChatColor.GRAY) + "Buy keys in /shardshop"));
        this.pendingSlot.put((Object)player.getUniqueId(), (Object)rewardSlot);
        this.openGui.put((Object)player.getUniqueId(), (Object)(CONFIRM_PREFIX + type.name()));
        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        boolean isOurs;
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)e.getWhoClicked();
        String title = e.getView().getTitle();
        boolean bl = isOurs = title.equals((Object)TITLE_HUB) || title.equals((Object)HUB_DISPLAY) || title.startsWith(TITLE_PICK) || title.startsWith(TITLE_CONFIRM);
        if (!isOurs) {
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
        if (title.equals((Object)TITLE_HUB) || title.equals((Object)HUB_DISPLAY)) {
            int[] crateSlots = new int[]{10, 13, 16};
            CrateType[] types = CrateType.values();
            for (int i = 0; i < crateSlots.length && i < types.length; ++i) {
                if (slot != crateSlots[i]) continue;
                this.openCrateGui(player, types[i]);
                return;
            }
        } else if (title.startsWith(TITLE_PICK)) {
            CrateType type = this.parseCrate(title.substring(TITLE_PICK.length()));
            if (type == null) {
                return;
            }
            if (slot == 45) {
                this.openHub(player);
            } else if (slot >= 0 && slot <= 8) {
                ItemStack item = e.getView().getTopInventory().getItem(slot);
                if (item == null || item.getType() == Material.GRAY_STAINED_GLASS_PANE) {
                    return;
                }
                this.openConfirmGui(player, type, slot);
            }
        } else if (title.startsWith(TITLE_CONFIRM)) {
            CrateType type = this.parseCrate(title.substring(TITLE_CONFIRM.length()));
            if (type == null) {
                return;
            }
            if (slot == 11) {
                this.openCrateGui(player, type);
            } else if (slot == 15) {
                if (this.keyManager.getKeys(player.getUniqueId(), type) <= 0) {
                    player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You don't have a " + type.displayName + " Key!");
                    return;
                }
                int rewardSlot = (Integer)this.pendingSlot.getOrDefault((Object)player.getUniqueId(), (Object)-1);
                if (rewardSlot < 0) {
                    this.openCrateGui(player, type);
                    return;
                }
                this.keyManager.removeKey(player.getUniqueId(), type, 1);
                this.giveReward(player, type, rewardSlot);
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player)) {
            return;
        }
        Player player = (Player)e.getPlayer();
        Bukkit.getScheduler().runTask((Plugin)EconomyPlugin.getInstance(), () -> {
            Inventory current = player.getOpenInventory().getTopInventory();
            if (current == null || current.getType() == InventoryType.CRAFTING) {
                this.openGui.remove((Object)player.getUniqueId());
                this.pendingSlot.remove((Object)player.getUniqueId());
            }
        });
    }

    private void giveReward(Player player, CrateType type, int slot) {
        List<ItemStack> rewards = CrateRewards.getRewards(type);
        if (slot >= rewards.size()) {
            return;
        }
        ItemStack reward = ((ItemStack)rewards.get(slot)).clone();
        this.openGui.remove((Object)player.getUniqueId());
        this.pendingSlot.remove((Object)player.getUniqueId());
        player.closeInventory();
        if (player.getInventory().firstEmpty() == -1) {
            player.getWorld().dropItemNaturally(player.getLocation(), reward);
            player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Inventory full \u2014 item dropped at your feet!");
        } else {
            player.getInventory().addItem(new ItemStack[]{reward});
        }
        String name = reward.getItemMeta() != null && reward.getItemMeta().hasDisplayName() ? reward.getItemMeta().getDisplayName() : reward.getType().name().replace((CharSequence)"_", (CharSequence)" ");
        player.sendMessage(String.valueOf((Object)type.color) + String.valueOf((Object)ChatColor.BOLD) + "\u2726 You received: " + String.valueOf((Object)ChatColor.WHITE) + name + String.valueOf((Object)ChatColor.GREEN) + " | Keys left: " + String.valueOf((Object)ChatColor.YELLOW) + this.keyManager.getKeys(player.getUniqueId(), type));
    }

    private ItemStack hintItem(ItemStack original, String hint) {
        ItemStack copy = original.clone();
        ItemMeta meta = copy.getItemMeta();
        if (meta == null) {
            return copy;
        }
        ArrayList lore = meta.getLore() == null ? new ArrayList() : new ArrayList((Collection)meta.getLore());
        lore.add((Object)"");
        lore.add((Object)hint);
        meta.setLore((List)lore);
        copy.setItemMeta(meta);
        return copy;
    }

    private ItemStack btn(Material mat, String name, String lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Collections.singletonList((Object)lore));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack pane(Material mat) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(" ");
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack keyBtn(CrateType type, int keys) {
        ItemStack btn = new ItemStack(Material.TRIPWIRE_HOOK);
        ItemMeta meta = btn.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)type.color) + String.valueOf((Object)ChatColor.BOLD) + "Keys: " + String.valueOf((Object)ChatColor.YELLOW) + keys);
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Buy more in /shardshop", "", String.valueOf((Object)ChatColor.GRAY) + "Click any item above to select it"}));
        btn.setItemMeta(meta);
        return btn;
    }

    private CrateType parseCrate(String name) {
        try {
            return CrateType.valueOf(name);
        }
        catch (Exception e) {
            return null;
        }
    }
}
