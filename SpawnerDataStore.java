package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.SpawnerManager;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class SpawnerDataStore {
    private static final Map<String, PlacedSpawner> placed = new HashMap();
    private static File dataFile;
    private static FileConfiguration dataConfig;
    private static boolean loaded;

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        dataFile = new File(EconomyPlugin.getInstance().getDataFolder(), "spawners.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
        if ((dataConfig = YamlConfiguration.loadConfiguration((File)dataFile)).getConfigurationSection("placed") != null) {
            for (String key : dataConfig.getConfigurationSection("placed").getKeys(false)) {
                try {
                    String typeName = dataConfig.getString("placed." + key + ".type");
                    String ownerStr = dataConfig.getString("placed." + key + ".owner");
                    int count = dataConfig.getInt("placed." + key + ".count", 1);
                    SpawnerManager.SpawnerType type = SpawnerManager.SpawnerType.valueOf(typeName);
                    UUID owner = ownerStr != null ? UUID.fromString((String)ownerStr) : null;
                    placed.put((Object)key, (Object)new PlacedSpawner(type, owner, count));
                }
                catch (Exception exception) {}
            }
        }
        loaded = true;
    }

    private static String key(Location loc) {
        return loc.getWorld().getName() + "_" + loc.getBlockX() + "_" + loc.getBlockY() + "_" + loc.getBlockZ();
    }

    public static void set(Location loc, SpawnerManager.SpawnerType type, UUID owner) {
        SpawnerDataStore.ensureLoaded();
        placed.put((Object)SpawnerDataStore.key(loc), (Object)new PlacedSpawner(type, owner, 1));
        SpawnerDataStore.save();
    }

    public static PlacedSpawner get(Location loc) {
        SpawnerDataStore.ensureLoaded();
        return (PlacedSpawner)placed.get((Object)SpawnerDataStore.key(loc));
    }

    public static Map<String, PlacedSpawner> getAll() {
        SpawnerDataStore.ensureLoaded();
        return placed;
    }

    public static void remove(Location loc) {
        SpawnerDataStore.ensureLoaded();
        placed.remove((Object)SpawnerDataStore.key(loc));
        SpawnerDataStore.save();
    }

    public static void save() {
        SpawnerDataStore.ensureLoaded();
        for (Map.Entry e : placed.entrySet()) {
            dataConfig.set("placed." + (String)e.getKey() + ".type", (Object)((PlacedSpawner)e.getValue()).type.name());
            dataConfig.set("placed." + (String)e.getKey() + ".count", (Object)((PlacedSpawner)e.getValue()).count);
            if (((PlacedSpawner)e.getValue()).owner == null) continue;
            dataConfig.set("placed." + (String)e.getKey() + ".owner", (Object)((PlacedSpawner)e.getValue()).owner.toString());
        }
        try {
            dataConfig.save(dataFile);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    static {
        loaded = false;
    }

    public static class PlacedSpawner {
        public final SpawnerManager.SpawnerType type;
        public final UUID owner;
        public int count;

        public PlacedSpawner(SpawnerManager.SpawnerType type, UUID owner, int count) {
            this.type = type;
            this.owner = owner;
            this.count = count;
        }
    }
}
