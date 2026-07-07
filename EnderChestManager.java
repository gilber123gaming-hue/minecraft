package com.economy.plugin;

import com.economy.plugin.ChatColorHelper;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.RankManager;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class EnderChestManager {
    private final File dataFile = new File(EconomyPlugin.getInstance().getDataFolder(), "enderchests.yml");
    private final FileConfiguration dataConfig;

    public EnderChestManager() {
        if (!this.dataFile.exists()) {
            try {
                this.dataFile.createNewFile();
            }
            catch (IOException e) {
                EconomyPlugin.getInstance().getLogger().severe("Could not create enderchests.yml!");
            }
        }
        this.dataConfig = YamlConfiguration.loadConfiguration((File)this.dataFile);
    }

    public int getRows(RankManager.Rank rank) {
        return rank == RankManager.Rank.DEFAULT ? 5 : 6;
    }

    public int getSize(RankManager.Rank rank) {
        return this.getRows(rank) * 9;
    }

    private String getTitle(RankManager.Rank rank) {
        if (rank == RankManager.Rank.DEFAULT) {
            return ChatColorHelper.colored("&7&lNormal Ender Chest");
        }
        return ChatColorHelper.colored("&5&lBig Ender Chest");
    }

    private String getViewTitle(Player target, RankManager.Rank rank) {
        String type = rank == RankManager.Rank.DEFAULT ? "Normal" : "Big";
        return ChatColorHelper.colored("&8" + target.getName() + "'s " + type + " Chest");
    }

    public Inventory loadChest(Player player) {
        RankManager rankManager = EconomyPlugin.getInstance().getRankManager();
        RankManager.Rank rank = rankManager.getRank(player.getUniqueId());
        int size = this.getSize(rank);
        Inventory inv = Bukkit.createInventory(null, (int)size, (String)this.getTitle(rank));
        String path = "chests." + String.valueOf((Object)player.getUniqueId());
        if (this.dataConfig.getConfigurationSection(path) != null) {
            for (String key : this.dataConfig.getConfigurationSection(path).getKeys(false)) {
                try {
                    ItemStack item;
                    int slot = Integer.parseInt((String)key);
                    if (slot >= size || (item = this.dataConfig.getItemStack(path + "." + key)) == null) continue;
                    inv.setItem(slot, item);
                }
                catch (NumberFormatException numberFormatException) {}
            }
        }
        return inv;
    }

    public Inventory loadChestView(Player target) {
        RankManager rankManager = EconomyPlugin.getInstance().getRankManager();
        RankManager.Rank rank = rankManager.getRank(target.getUniqueId());
        int size = this.getSize(rank);
        Inventory inv = Bukkit.createInventory(null, (int)size, (String)this.getViewTitle(target, rank));
        String path = "chests." + String.valueOf((Object)target.getUniqueId());
        if (this.dataConfig.getConfigurationSection(path) != null) {
            for (String key : this.dataConfig.getConfigurationSection(path).getKeys(false)) {
                try {
                    ItemStack item;
                    int slot = Integer.parseInt((String)key);
                    if (slot >= size || (item = this.dataConfig.getItemStack(path + "." + key)) == null) continue;
                    inv.setItem(slot, item);
                }
                catch (NumberFormatException numberFormatException) {}
            }
        }
        return inv;
    }

    public void saveChest(UUID uuid, Inventory inv) {
        String path = "chests." + String.valueOf((Object)uuid);
        this.dataConfig.set(path, null);
        for (int i = 0; i < inv.getSize(); ++i) {
            ItemStack item = inv.getItem(i);
            if (item == null) continue;
            this.dataConfig.set(path + "." + i, (Object)item);
        }
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException e) {
            EconomyPlugin.getInstance().getLogger().severe("Could not save enderchests.yml!");
        }
    }

    public void clearChest(UUID uuid) {
        String path = "chests." + String.valueOf((Object)uuid);
        this.dataConfig.set(path, null);
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException e) {
            EconomyPlugin.getInstance().getLogger().severe("Could not save enderchests.yml!");
        }
    }
}
