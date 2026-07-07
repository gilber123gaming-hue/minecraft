package com.economy.plugin;

import com.economy.plugin.CrateType;
import com.economy.plugin.EconomyPlugin;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class CrateRewards {
    public static List<ItemStack> getRewards(CrateType type) {
        switch (type) {
            case COMMON: {
                return CrateRewards.commonRewards();
            }
            case TURBO: {
                return CrateRewards.turboRewards();
            }
            case AMETHYST: {
                return CrateRewards.amethystRewards();
            }
        }
        return new ArrayList();
    }

    private static List<ItemStack> commonRewards() {
        ArrayList r = new ArrayList();
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.DIAMOND_HELMET), Enchantment.PROTECTION, 1, Enchantment.UNBREAKING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.DIAMOND_CHESTPLATE), Enchantment.PROTECTION, 1, Enchantment.UNBREAKING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.DIAMOND_LEGGINGS), Enchantment.PROTECTION, 1, Enchantment.UNBREAKING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.DIAMOND_BOOTS), Enchantment.PROTECTION, 1, Enchantment.UNBREAKING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.DIAMOND_SWORD), Enchantment.SHARPNESS, 2));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.DIAMOND_PICKAXE), Enchantment.EFFICIENCY, 2, Enchantment.UNBREAKING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.DIAMOND_HOE), Enchantment.UNBREAKING, 2));
        return r;
    }

    private static List<ItemStack> turboRewards() {
        ArrayList r = new ArrayList();
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.NETHERITE_HELMET), Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.NETHERITE_CHESTPLATE), Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.NETHERITE_LEGGINGS), Enchantment.BLAST_PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.NETHERITE_BOOTS), Enchantment.BLAST_PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.NETHERITE_SWORD), Enchantment.SHARPNESS, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1, Enchantment.KNOCKBACK, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.NETHERITE_PICKAXE), Enchantment.SILK_TOUCH, 1, Enchantment.EFFICIENCY, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.MACE), Enchantment.DENSITY, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        r.add((Object)CrateRewards.enchant(new ItemStack(Material.NETHERITE_SPEAR), Enchantment.LUNGE, 3, Enchantment.SHARPNESS, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1));
        return r;
    }

    private static List<ItemStack> amethystRewards() {
        ArrayList r = new ArrayList();
        r.add((Object)CrateRewards.createShardBooster());
        r.add((Object)CrateRewards.createDrillPickaxe());
        r.add((Object)CrateRewards.createTreeChopper());
        r.add((Object)CrateRewards.createSellAxe());
        return r;
    }

    public static ItemStack createShardBooster() {
        ItemStack item = new ItemStack(Material.POTION);
        PotionMeta meta = (PotionMeta)item.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + String.valueOf((Object)ChatColor.BOLD) + "Shard Booster");
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Drink to get 2x Shards for 48 hours", String.valueOf((Object)ChatColor.RED) + "Expires 48 hours after drinking", "", String.valueOf((Object)ChatColor.DARK_GRAY) + "Amethyst Crate Item"}));
        meta.addCustomEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 1, 0, false, false, false), true);
        NamespacedKey nk = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "shard_booster");
        meta.getPersistentDataContainer().set(nk, PersistentDataType.INTEGER, (Object)1);
        item.setItemMeta((ItemMeta)meta);
        return item;
    }

    public static ItemStack createDrillPickaxe() {
        ItemStack item = CrateRewards.enchant(new ItemStack(Material.NETHERITE_PICKAXE), Enchantment.EFFICIENCY, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1, Enchantment.FORTUNE, 3);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)ChatColor.AQUA) + String.valueOf((Object)ChatColor.BOLD) + "Drill Pickaxe");
        long expiresAt = System.currentTimeMillis() + 172800000L;
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Mines a 3x3 area", String.valueOf((Object)ChatColor.RED) + "Expires 2 days after opening", String.valueOf((Object)ChatColor.DARK_GRAY) + "Amethyst Crate Item"}));
        NamespacedKey nk = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "drill_pickaxe");
        meta.getPersistentDataContainer().set(nk, PersistentDataType.LONG, (Object)expiresAt);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack createTreeChopper() {
        ItemStack item = CrateRewards.enchant(new ItemStack(Material.NETHERITE_AXE), Enchantment.EFFICIENCY, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1, Enchantment.FORTUNE, 3);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + String.valueOf((Object)ChatColor.BOLD) + "Tree Chopper");
        long treeExpires = System.currentTimeMillis() + 172800000L;
        NamespacedKey treeExpKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "tree_chopper_expires");
        meta.getPersistentDataContainer().set(treeExpKey, PersistentDataType.LONG, (Object)treeExpires);
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Chops an entire tree at once", String.valueOf((Object)ChatColor.RED) + "Expires 2 days after opening", "", String.valueOf((Object)ChatColor.DARK_GRAY) + "Amethyst Crate Item"}));
        NamespacedKey nk = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "tree_chopper");
        meta.getPersistentDataContainer().set(nk, PersistentDataType.INTEGER, (Object)1);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack createSellAxe() {
        ItemStack item = CrateRewards.enchant(new ItemStack(Material.NETHERITE_AXE), Enchantment.EFFICIENCY, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)ChatColor.GOLD) + String.valueOf((Object)ChatColor.BOLD) + "Sell Axe");
        long sellExpires = System.currentTimeMillis() + 172800000L;
        NamespacedKey sellExpKey = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "sell_axe_expires");
        meta.getPersistentDataContainer().set(sellExpKey, PersistentDataType.LONG, (Object)sellExpires);
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Break a chest to sell", String.valueOf((Object)ChatColor.GRAY) + "everything inside it", String.valueOf((Object)ChatColor.RED) + "Expires 2 days after opening", "", String.valueOf((Object)ChatColor.DARK_GRAY) + "Amethyst Crate Item"}));
        NamespacedKey nk = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "sell_axe");
        meta.getPersistentDataContainer().set(nk, PersistentDataType.INTEGER, (Object)1);
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack enchant(ItemStack item, Object ... pairs) {
        ItemMeta meta = item.getItemMeta();
        for (int i = 0; i < pairs.length - 1; i += 2) {
            Enchantment ench = (Enchantment)pairs[i];
            int level = (Integer)pairs[i + 1];
            meta.addEnchant(ench, level, true);
        }
        item.setItemMeta(meta);
        return item;
    }
}
