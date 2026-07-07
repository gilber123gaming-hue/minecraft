package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class SpawnerManager {
    private static final NamespacedKey SPAWNER_KEY = new NamespacedKey((Plugin)EconomyPlugin.getInstance(), "spawner_type");
    private static final Map<Material, Double> SELL_PRICES = new HashMap();

    public double getSellPrice(Material material) {
        return (Double)SELL_PRICES.getOrDefault((Object)material, (Object)0.0);
    }

    public ItemStack createSpawnerItem(SpawnerType type) {
        ItemStack item = new ItemStack(Material.SPAWNER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + String.valueOf((Object)ChatColor.BOLD) + type.displayName + " Spawner");
        meta.setLore(Arrays.asList((Object[])new String[]{String.valueOf((Object)ChatColor.GRAY) + "Place this and it will", String.valueOf((Object)ChatColor.GRAY) + "produce drops every minute", String.valueOf((Object)ChatColor.GRAY) + "Stack more on the same block", String.valueOf((Object)ChatColor.GRAY) + "to increase production speed!", "", String.valueOf((Object)ChatColor.DARK_GRAY) + "Shard Shop Item"}));
        meta.getPersistentDataContainer().set(SPAWNER_KEY, PersistentDataType.STRING, (Object)type.name());
        item.setItemMeta(meta);
        return item;
    }

    public SpawnerType getSpawnerType(ItemStack item) {
        if (item == null || item.getType() != Material.SPAWNER) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        String value = (String)meta.getPersistentDataContainer().get(SPAWNER_KEY, PersistentDataType.STRING);
        if (value == null) {
            return null;
        }
        try {
            return SpawnerType.valueOf(value);
        }
        catch (IllegalArgumentException e) {
            return null;
        }
    }

    public List<ItemStack> getDrops(SpawnerType type, int count) {
        Random r = new Random();
        ArrayList drops = new ArrayList();
        switch (type.ordinal()) {
            case 0: {
                drops.add((Object)new ItemStack(Material.PORKCHOP, (2 + r.nextInt(3)) * count));
                break;
            }
            case 1: {
                drops.add((Object)new ItemStack(Material.BEEF, (2 + r.nextInt(3)) * count));
                break;
            }
            case 2: {
                drops.add((Object)new ItemStack(Material.ROTTEN_FLESH, (3 + r.nextInt(4)) * count));
                break;
            }
            case 3: {
                drops.add((Object)new ItemStack(Material.STRING, (2 + r.nextInt(3)) * count));
                if (r.nextInt(10) != 0) break;
                drops.add((Object)new ItemStack(Material.SPIDER_EYE, count));
                break;
            }
            case 4: {
                drops.add((Object)new ItemStack(Material.BONE, (2 + r.nextInt(3)) * count));
                drops.add((Object)new ItemStack(Material.ARROW, (2 + r.nextInt(4)) * count));
                break;
            }
            case 5: {
                drops.add((Object)new ItemStack(Material.GOLD_NUGGET, (2 + r.nextInt(4)) * count));
                drops.add((Object)new ItemStack(Material.ROTTEN_FLESH, (1 + r.nextInt(2)) * count));
                break;
            }
            case 6: {
                drops.add((Object)new ItemStack(Material.BLAZE_ROD, (1 + r.nextInt(2)) * count));
                break;
            }
            case 7: {
                drops.add((Object)new ItemStack(Material.IRON_INGOT, (2 + r.nextInt(3)) * count));
            }
        }
        return drops;
    }

    static {
        SELL_PRICES.put((Object)Material.PORKCHOP, (Object)4.0);
        SELL_PRICES.put((Object)Material.BEEF, (Object)5.0);
        SELL_PRICES.put((Object)Material.ROTTEN_FLESH, (Object)1.0);
        SELL_PRICES.put((Object)Material.STRING, (Object)3.0);
        SELL_PRICES.put((Object)Material.SPIDER_EYE, (Object)8.0);
        SELL_PRICES.put((Object)Material.BONE, (Object)3.0);
        SELL_PRICES.put((Object)Material.ARROW, (Object)2.0);
        SELL_PRICES.put((Object)Material.GOLD_NUGGET, (Object)4.0);
        SELL_PRICES.put((Object)Material.BLAZE_ROD, (Object)40.0);
        SELL_PRICES.put((Object)Material.IRON_INGOT, (Object)25.0);
    }

    public static enum SpawnerType {
        PIG("Pig", 100),
        COW("Cow", 150),
        ZOMBIE("Zombie", 250),
        SPIDER("Spider", 500),
        SKELETON("Skeleton", 500),
        PIGLIN("Piglin", 600),
        BLAZE("Blaze", 750),
        IRON_GOLEM("Iron Golem", 1000);

        public final String displayName;
        public final int shardCost;

        private SpawnerType(String displayName, int shardCost) {
            this.displayName = displayName;
            this.shardCost = shardCost;
        }
    }
}
