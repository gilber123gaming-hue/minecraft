package com.economy.plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;

public class ItemPriceManager {
    private final List<ItemEntry> allItems = new ArrayList();
    private final Map<Material, ItemEntry> byMaterial = new HashMap();
    private final List<ItemEntry> shopItems = new ArrayList();

    public ItemPriceManager() {
        this.register(Material.TOTEM_OF_UNDYING, "Totem of Undying", 500.0, 750.0);
        this.register(Material.END_CRYSTAL, "End Crystal", 200.0, 500.0);
        this.register(Material.OBSIDIAN, "Obsidian", 80.0, 105.0);
        this.register(Material.RESPAWN_ANCHOR, "Respawn Anchor", 500.0, 750.0);
        this.register(Material.GLOWSTONE, "Glowstone", 200.0, 250.0);
        this.register(Material.ENDER_PEARL, "Ender Pearl", 50.0, 80.0);
        this.register(Material.GOLDEN_APPLE, "Golden Apple", 100.0, 250.0);
        this.register(Material.EXPERIENCE_BOTTLE, "Bottle o' Enchanting", 100.0, 250.0);
        this.register(Material.ENDER_CHEST, "Ender Chest", 50.0, 200.0);
        this.register(Material.SHULKER_SHELL, "Shulker Shell", 200.0, 500.0);
        this.register(Material.WHITE_SHULKER_BOX, "Shulker Box", 400.0, 900.0);
        this.price(Material.NETHERITE_INGOT, "Netherite Ingot", 6700.0);
        this.price(Material.NETHERITE_SCRAP, "Netherite Scrap", 6000.0);
        this.price(Material.ANCIENT_DEBRIS, "Ancient Debris", 900.0);
        this.price(Material.DIAMOND, "Diamond", 360.0);
        this.price(Material.DIAMOND_ORE, "Diamond Ore", 361.0);
        this.price(Material.DEEPSLATE_DIAMOND_ORE, "Deepslate Diamond Ore", 500.0);
        this.price(Material.EMERALD, "Emerald", 50.0);
        this.price(Material.EMERALD_ORE, "Emerald Ore", 200.0);
        this.price(Material.DEEPSLATE_EMERALD_ORE, "Deepslate Emerald Ore", 2000.0);
        this.price(Material.GOLD_INGOT, "Gold Ingot", 150.0);
        this.price(Material.GOLD_NUGGET, "Gold Nugget", 15.0);
        this.price(Material.GOLD_ORE, "Gold Ore", 120.0);
        this.price(Material.DEEPSLATE_GOLD_ORE, "Deepslate Gold Ore", 130.0);
        this.price(Material.NETHER_GOLD_ORE, "Nether Gold Ore", 80.0);
        this.price(Material.RAW_GOLD, "Raw Gold", 100.0);
        this.price(Material.IRON_INGOT, "Iron Ingot", 75.0);
        this.price(Material.IRON_NUGGET, "Iron Nugget", 10.0);
        this.price(Material.IRON_ORE, "Iron Ore", 40.0);
        this.price(Material.DEEPSLATE_IRON_ORE, "Deepslate Iron Ore", 45.0);
        this.price(Material.RAW_IRON, "Raw Iron", 40.0);
        this.price(Material.COPPER_INGOT, "Copper Ingot", 10.0);
        this.price(Material.RAW_COPPER, "Raw Copper", 8.0);
        this.price(Material.COPPER_ORE, "Copper Ore", 8.0);
        this.price(Material.DEEPSLATE_COPPER_ORE, "Deepslate Copper Ore", 10.0);
        this.price(Material.COAL, "Coal", 10.0);
        this.price(Material.COAL_ORE, "Coal Ore", 8.0);
        this.price(Material.DEEPSLATE_COAL_ORE, "Deepslate Coal Ore", 10.0);
        this.price(Material.REDSTONE, "Redstone", 15.0);
        this.price(Material.REDSTONE_ORE, "Redstone Ore", 12.0);
        this.price(Material.DEEPSLATE_REDSTONE_ORE, "Deepslate Redstone Ore", 15.0);
        this.price(Material.LAPIS_LAZULI, "Lapis Lazuli", 20.0);
        this.price(Material.LAPIS_ORE, "Lapis Ore", 15.0);
        this.price(Material.DEEPSLATE_LAPIS_ORE, "Deepslate Lapis Ore", 18.0);
        this.price(Material.QUARTZ, "Quartz", 10.0);
        this.price(Material.NETHER_QUARTZ_ORE, "Nether Quartz Ore", 8.0);
        this.price(Material.AMETHYST_SHARD, "Amethyst Shard", 20.0);
        this.price(Material.ECHO_SHARD, "Echo Shard", 500.0);
        this.price(Material.BLAZE_ROD, "Blaze Rod", 10.0);
        this.price(Material.BLAZE_POWDER, "Blaze Powder", 5.0);
        this.price(Material.GHAST_TEAR, "Ghast Tear", 90.0);
        this.price(Material.MAGMA_CREAM, "Magma Cream", 48.0);
        this.price(Material.NETHER_WART, "Nether Wart", 48.0);
        this.price(Material.WITHER_SKELETON_SKULL, "Wither Skull", 1000.0);
        this.price(Material.NETHER_STAR, "Nether Star", 5000.0);
        this.price(Material.MAGMA_BLOCK, "Magma Block", 30.0);
        this.price(Material.SOUL_SAND, "Soul Sand", 10.0);
        this.price(Material.SOUL_SOIL, "Soul Soil", 10.0);
        this.price(Material.CRYING_OBSIDIAN, "Crying Obsidian", 50.0);
        this.price(Material.GILDED_BLACKSTONE, "Gilded Blackstone", 250.0);
        this.price(Material.SHROOMLIGHT, "Shroomlight", 25.0);
        this.price(Material.BASALT, "Basalt", 6.0);
        this.price(Material.BLACKSTONE, "Blackstone", 5.0);
        this.price(Material.CRIMSON_STEM, "Crimson Stem", 5.0);
        this.price(Material.WARPED_STEM, "Warped Stem", 5.0);
        this.price(Material.SHULKER_SHELL, "Shulker Shell", 150.0);
        this.price(Material.ELYTRA, "Elytra", 50000.0);
        this.price(Material.DRAGON_BREATH, "Dragon Breath", 100.0);
        this.price(Material.DRAGON_EGG, "Dragon Egg", 1.0E7);
        this.price(Material.END_STONE, "End Stone", 3.0);
        this.price(Material.CHORUS_FRUIT, "Chorus Fruit", 10.0);
        this.price(Material.PURPUR_BLOCK, "Purpur Block", 5.0);
        this.price(Material.PRISMARINE_SHARD, "Prismarine Shard", 20.0);
        this.price(Material.PRISMARINE_CRYSTALS, "Prismarine Crystals", 30.0);
        this.price(Material.SEA_LANTERN, "Sea Lantern", 40.0);
        this.price(Material.SPONGE, "Sponge", 50.0);
        this.price(Material.HEART_OF_THE_SEA, "Heart of the Sea", 500.0);
        this.price(Material.NAUTILUS_SHELL, "Nautilus Shell", 100.0);
        this.price(Material.INK_SAC, "Ink Sac", 10.0);
        this.price(Material.GLOW_INK_SAC, "Glow Ink Sac", 30.0);
        this.price(Material.LEATHER, "Leather", 20.0);
        this.price(Material.FEATHER, "Feather", 5.0);
        this.price(Material.STRING, "String", 10.0);
        this.price(Material.SPIDER_EYE, "Spider Eye", 15.0);
        this.price(Material.FERMENTED_SPIDER_EYE, "Fermented Spider Eye", 30.0);
        this.price(Material.BONE, "Bone", 5.0);
        this.price(Material.BONE_MEAL, "Bone Meal", 3.0);
        this.price(Material.GUNPOWDER, "Gunpowder", 30.0);
        this.price(Material.SLIME_BALL, "Slime Ball", 25.0);
        this.price(Material.ROTTEN_FLESH, "Rotten Flesh", 2.0);
        this.price(Material.ARROW, "Arrow", 2.0);
        this.price(Material.RABBIT_FOOT, "Rabbit Foot", 200.0);
        this.price(Material.RABBIT_HIDE, "Rabbit Hide", 10.0);
        this.price(Material.PHANTOM_MEMBRANE, "Phantom Membrane", 150.0);
        this.price(Material.ENDER_EYE, "Eye of Ender", 200.0);
        this.price(Material.ENCHANTED_BOOK, "Enchanted Book", 500.0);
        this.price(Material.NAME_TAG, "Name Tag", 200.0);
        this.price(Material.SADDLE, "Saddle", 200.0);
        this.price(Material.LEAD, "Lead", 50.0);
        this.price(Material.BEEF, "Raw Beef", 5.0);
        this.price(Material.COOKED_BEEF, "Steak", 8.0);
        this.price(Material.PORKCHOP, "Raw Porkchop", 5.0);
        this.price(Material.COOKED_PORKCHOP, "Cooked Porkchop", 6.0);
        this.price(Material.CHICKEN, "Raw Chicken", 4.0);
        this.price(Material.COOKED_CHICKEN, "Cooked Chicken", 4.0);
        this.price(Material.COD, "Cod", 4.0);
        this.price(Material.SALMON, "Salmon", 4.0);
        this.price(Material.BREAD, "Bread", 5.0);
        this.price(Material.APPLE, "Apple", 3.0);
        this.price(Material.CARROT, "Carrot", 3.0);
        this.price(Material.POTATO, "Potato", 3.0);
        this.price(Material.BAKED_POTATO, "Baked Potato", 3.0);
        this.price(Material.HONEY_BOTTLE, "Honey Bottle", 20.0);
        this.price(Material.HONEYCOMB, "Honeycomb", 15.0);
        this.price(Material.WHEAT, "Wheat", 5.0);
        this.price(Material.SUGAR_CANE, "Sugar Cane", 5.0);
        this.price(Material.CACTUS, "Cactus", 3.0);
        this.price(Material.BAMBOO, "Bamboo", 2.0);
        this.price(Material.NETHER_WART_BLOCK, "Nether Wart Block", 20.0);
        this.price(Material.SWEET_BERRIES, "Sweet Berries", 5.0);
        this.price(Material.GLOW_BERRIES, "Glow Berries", 8.0);
        this.price(Material.MELON_SLICE, "Melon Slice", 3.0);
        this.price(Material.PUMPKIN, "Pumpkin", 5.0);
        this.price(Material.OAK_LOG, "Oak Log", 10.0);
        this.price(Material.SPRUCE_LOG, "Spruce Log", 10.0);
        this.price(Material.BIRCH_LOG, "Birch Log", 10.0);
        this.price(Material.JUNGLE_LOG, "Jungle Log", 10.0);
        this.price(Material.ACACIA_LOG, "Acacia Log", 10.0);
        this.price(Material.DARK_OAK_LOG, "Dark Oak Log", 10.0);
        this.price(Material.MANGROVE_LOG, "Mangrove Log", 10.0);
        this.price(Material.CHERRY_LOG, "Cherry Log", 10.0);
        this.price(Material.OAK_PLANKS, "Oak Planks", 10.0);
        this.price(Material.SPRUCE_PLANKS, "Spruce Planks", 10.0);
        this.price(Material.BIRCH_PLANKS, "Birch Planks", 10.0);
        this.price(Material.JUNGLE_PLANKS, "Jungle Planks", 10.0);
        this.price(Material.ACACIA_PLANKS, "Acacia Planks", 10.0);
        this.price(Material.DARK_OAK_PLANKS, "Dark Oak Planks", 10.0);
        this.price(Material.COBBLESTONE, "Cobblestone", 5.0);
        this.price(Material.STONE, "Stone", 7.0);
        this.price(Material.GRANITE, "Granite", 3.0);
        this.price(Material.DIORITE, "Diorite", 2.0);
        this.price(Material.ANDESITE, "Andesite", 2.0);
        this.price(Material.DEEPSLATE, "Deepslate", 5.0);
        this.price(Material.COBBLED_DEEPSLATE, "Cobbled Deepslate", 3.0);
        this.price(Material.SAND, "Sand", 6.0);
        this.price(Material.RED_SAND, "Red Sand", 7.0);
        this.price(Material.GRAVEL, "Gravel", 5.0);
        this.price(Material.FLINT, "Flint", 10.0);
        this.price(Material.CLAY_BALL, "Clay Ball", 3.0);
        this.price(Material.BRICK, "Brick", 5.0);
        this.price(Material.ICE, "Ice", 10.0);
        this.price(Material.PACKED_ICE, "Packed Ice", 10.0);
        this.price(Material.BLUE_ICE, "Blue Ice", 20.0);
        this.price(Material.MOSS_BLOCK, "Moss Block", 5.0);
        this.price(Material.POINTED_DRIPSTONE, "Pointed Dripstone", 5.0);
        this.price(Material.PAPER, "Paper", 2.0);
        this.price(Material.BOOK, "Book", 5.0);
        this.price(Material.GLASS_BOTTLE, "Glass Bottle", 2.0);
        this.price(Material.STICK, "Stick", 1.0);
        this.price(Material.WHITE_WOOL, "White Wool", 5.0);
        this.price(Material.SPYGLASS, "Spyglass", 50.0);
        this.price(Material.LIGHTNING_ROD, "Lightning Rod", 30.0);
        this.price(Material.LANTERN, "Lantern", 10.0);
        this.price(Material.CLOCK, "Clock", 30.0);
        this.price(Material.COMPASS, "Compass", 20.0);
        for (Material mat : Material.values()) {
            if (this.byMaterial.containsKey((Object)mat) || !mat.isItem() || mat.isAir()) continue;
            String name = this.formatName(mat.name());
            double autoPrice = this.getAutoPrice(mat);
            ItemEntry entry = new ItemEntry(mat, name, autoPrice, -1.0);
            this.allItems.add((Object)entry);
            this.byMaterial.put((Object)mat, (Object)entry);
        }
    }

    private String formatName(String materialName) {
        String[] words = materialName.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            sb.append(Character.toUpperCase((char)word.charAt(0)));
            sb.append(word.substring(1)).append(" ");
        }
        return sb.toString().trim();
    }

    private double getAutoPrice(Material mat) {
        String name = mat.name().toUpperCase();
        if (name.contains((CharSequence)"NETHERITE")) {
            return 5000.0;
        }
        if (name.contains((CharSequence)"DIAMOND")) {
            return 500.0;
        }
        if (name.contains((CharSequence)"GOLD")) {
            return 80.0;
        }
        if (name.contains((CharSequence)"IRON")) {
            return 30.0;
        }
        if (name.contains((CharSequence)"ENCHANTED")) {
            return 500.0;
        }
        if (name.contains((CharSequence)"SPAWN_EGG")) {
            return 200.0;
        }
        if (name.contains((CharSequence)"POTION")) {
            return 50.0;
        }
        if (name.contains((CharSequence)"SKULL") || name.contains((CharSequence)"HEAD")) {
            return 300.0;
        }
        if (name.contains((CharSequence)"MUSIC_DISC")) {
            return 500.0;
        }
        if (name.contains((CharSequence)"BANNER")) {
            return 10.0;
        }
        if (name.contains((CharSequence)"DYE")) {
            return 5.0;
        }
        if (name.contains((CharSequence)"WOOL")) {
            return 5.0;
        }
        if (name.contains((CharSequence)"CONCRETE")) {
            return 3.0;
        }
        if (name.contains((CharSequence)"TERRACOTTA")) {
            return 3.0;
        }
        if (name.contains((CharSequence)"GLASS")) {
            return 3.0;
        }
        if (name.contains((CharSequence)"STAIRS") || name.contains((CharSequence)"SLAB") || name.contains((CharSequence)"WALL")) {
            return 1.0;
        }
        if (name.contains((CharSequence)"DOOR") || name.contains((CharSequence)"TRAPDOOR") || name.contains((CharSequence)"GATE")) {
            return 3.0;
        }
        if (name.contains((CharSequence)"LEAVES")) {
            return 1.0;
        }
        if (name.contains((CharSequence)"SAPLING")) {
            return 5.0;
        }
        if (name.contains((CharSequence)"CORAL")) {
            return 5.0;
        }
        return 2.0;
    }

    private void register(Material mat, String name, double sell, double buy) {
        ItemEntry entry = new ItemEntry(mat, name, sell, buy);
        this.allItems.add((Object)entry);
        this.byMaterial.put((Object)mat, (Object)entry);
        this.shopItems.add((Object)entry);
    }

    private void price(Material mat, String name, double sell) {
        ItemEntry entry = new ItemEntry(mat, name, sell, -1.0);
        this.allItems.add((Object)entry);
        this.byMaterial.put((Object)mat, (Object)entry);
    }

    public ItemEntry getEntry(Material mat) {
        return (ItemEntry)this.byMaterial.get((Object)mat);
    }

    public List<ItemEntry> getAllItems() {
        return Collections.unmodifiableList(this.allItems);
    }

    public List<ItemEntry> getShopItems() {
        return Collections.unmodifiableList(this.shopItems);
    }

    public ItemEntry getByMaterial(Material mat) {
        return (ItemEntry)this.byMaterial.get((Object)mat);
    }

    public static class ItemEntry {
        public final Material material;
        public final String displayName;
        public final double sellPrice;
        public final double buyPrice;

        public ItemEntry(Material material, String displayName, double sellPrice, double buyPrice) {
            this.material = material;
            this.displayName = displayName;
            this.sellPrice = sellPrice;
            this.buyPrice = buyPrice;
        }
    }
}
