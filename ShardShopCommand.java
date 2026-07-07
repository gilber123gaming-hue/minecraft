package com.economy.plugin;

import com.economy.plugin.CrateType;
import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.SpawnerManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

public class ShardShopCommand
implements CommandExecutor,
Listener {
    private final EconomyManager economy;
    private final SpawnerManager spawnerManager;
    private final String GUI_TITLE = String.valueOf((Object)ChatColor.DARK_PURPLE) + String.valueOf((Object)ChatColor.BOLD) + "Shard Shop";
    private final Map<Integer, SpawnerManager.SpawnerType> slotMap = new HashMap();
    private final Map<Integer, CrateType> keySlotMap = new HashMap();

    public ShardShopCommand(EconomyManager economy, SpawnerManager spawnerManager) {
        this.economy = economy;
        this.spawnerManager = spawnerManager;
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

    private void openShop(Player player) {
        ItemMeta meta;
        this.slotMap.clear();
        this.keySlotMap.clear();
        SpawnerManager.SpawnerType[] types = SpawnerManager.SpawnerType.values();
        CrateType[] crateTypes = CrateType.values();
        int totalRows = types.length / 9 + 1 + 1 + 1;
        int size = Math.min((int)54, (int)(totalRows * 9));
        Inventory inv = Bukkit.createInventory(null, (int)size, (String)this.GUI_TITLE);
        int slot = 0;
        for (SpawnerManager.SpawnerType spawnerType : types) {
            ItemStack icon = new ItemStack(Material.SPAWNER);
            meta = icon.getItemMeta();
            meta.setDisplayName(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + spawnerType.displayName + " Spawner");
            meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Cost: " + String.valueOf((Object)ChatColor.AQUA) + "\u2726 " + spawnerType.shardCost + " Shards", String.valueOf((Object)ChatColor.GRAY) + "Produces drops every minute", "", String.valueOf((Object)ChatColor.YELLOW) + "Click to purchase!"}));
            icon.setItemMeta(meta);
            inv.setItem(slot, icon);
            this.slotMap.put((Object)slot, (Object)spawnerType);
            ++slot;
        }
        slot = (slot / 9 + 1) * 9;
        for (Enum enum_ : crateTypes) {
            ItemStack key = ((CrateType)enum_).createKey();
            meta = key.getItemMeta();
            ArrayList lore = new ArrayList((Collection)(meta.getLore() == null ? new ArrayList() : meta.getLore()));
            lore.add(0, (Object)(String.valueOf((Object)ChatColor.GRAY) + "Cost: " + String.valueOf((Object)ChatColor.AQUA) + "\u2726 " + ((CrateType)enum_).keyCost + " Shards"));
            lore.add(1, (Object)"");
            lore.add((Object)(String.valueOf((Object)ChatColor.YELLOW) + "Click to purchase!"));
            meta.setLore((List)lore);
            key.setItemMeta(meta);
            inv.setItem(slot, key);
            this.keySlotMap.put((Object)slot, (Object)enum_);
            ++slot;
        }
        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!e.getView().getTitle().equals((Object)this.GUI_TITLE)) {
            return;
        }
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)e.getWhoClicked();
        int slot = e.getSlot();
        SpawnerManager.SpawnerType spawnerType = (SpawnerManager.SpawnerType)((Object)this.slotMap.get((Object)slot));
        if (spawnerType != null) {
            int shards = this.economy.getShards(player);
            if (shards < spawnerType.shardCost) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You don't have enough shards! Need " + spawnerType.shardCost + ", you have " + shards + ".");
                return;
            }
            if (player.getInventory().firstEmpty() == -1) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Your inventory is full!");
                return;
            }
            this.economy.withdrawShards(player, spawnerType.shardCost);
            player.getInventory().addItem(new ItemStack[]{this.spawnerManager.createSpawnerItem(spawnerType)});
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Purchased a " + String.valueOf((Object)ChatColor.LIGHT_PURPLE) + spawnerType.displayName + " Spawner" + String.valueOf((Object)ChatColor.GREEN) + " for " + String.valueOf((Object)ChatColor.AQUA) + "\u2726 " + spawnerType.shardCost + String.valueOf((Object)ChatColor.GREEN) + " shards!");
            return;
        }
        CrateType crateType = (CrateType)((Object)this.keySlotMap.get((Object)slot));
        if (crateType != null) {
            int shards = this.economy.getShards(player);
            if (shards < crateType.keyCost) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You don't have enough shards! Need " + crateType.keyCost + ", you have " + shards + ".");
                return;
            }
            if (player.getInventory().firstEmpty() == -1) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Your inventory is full!");
                return;
            }
            this.economy.withdrawShards(player, crateType.keyCost);
            EconomyPlugin.getInstance().getKeyManager().addKeys(player.getUniqueId(), crateType, 1);
            player.getInventory().addItem(new ItemStack[]{crateType.createKey()});
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2714 Purchased a " + String.valueOf((Object)crateType.color) + crateType.displayName + " Key" + String.valueOf((Object)ChatColor.GREEN) + " for " + String.valueOf((Object)ChatColor.AQUA) + "\u2726 " + crateType.keyCost + String.valueOf((Object)ChatColor.GREEN) + " shards!");
        }
    }
}
