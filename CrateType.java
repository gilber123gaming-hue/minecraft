package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.util.Arrays;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public enum CrateType {
    COMMON("Common Crate", Material.LIME_SHULKER_BOX, ChatColor.GREEN, 200),
    TURBO("TURBO Crate", Material.GREEN_SHULKER_BOX, ChatColor.DARK_GREEN, 1000),
    AMETHYST("Amethyst Crate", Material.PURPLE_SHULKER_BOX, ChatColor.LIGHT_PURPLE, 1000);

    public final String displayName;
    public final Material crateBlock;
    public final ChatColor color;
    public final int keyCost;

    private CrateType(String displayName, Material crateBlock, ChatColor color, int keyCost) {
        this.displayName = displayName;
        this.crateBlock = crateBlock;
        this.color = color;
        this.keyCost = keyCost;
    }

    public ItemStack createKey() {
        ItemStack key = new ItemStack(Material.TRIPWIRE_HOOK);
        ItemMeta meta = key.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)this.color) + String.valueOf((Object)ChatColor.BOLD) + this.displayName + " Key");
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Right-click a " + this.displayName + " to open it", "", String.valueOf((Object)ChatColor.DARK_GRAY) + "Crate Key"}));
        NamespacedKey nk = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "crate_key");
        meta.getPersistentDataContainer().set(nk, PersistentDataType.STRING, (Object)this.name());
        key.setItemMeta(meta);
        return key;
    }

    public static CrateType getKeyType(ItemStack item) {
        if (item == null) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        NamespacedKey nk = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "crate_key");
        String val = (String)meta.getPersistentDataContainer().get(nk, PersistentDataType.STRING);
        if (val == null) {
            return null;
        }
        try {
            return CrateType.valueOf(val);
        }
        catch (Exception e) {
            return null;
        }
    }
}
