package com.economy.plugin;

import com.economy.plugin.CrateType;
import com.economy.plugin.EconomyPlugin;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class KeyManager {
    private final Map<UUID, Map<CrateType, Integer>> keys = new HashMap();
    private final File dataFile = new File(EconomyPlugin.getInstance().getDataFolder(), "keys.yml");
    private final FileConfiguration dataConfig;

    public KeyManager() {
        if (!this.dataFile.exists()) {
            try {
                this.dataFile.createNewFile();
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
        this.dataConfig = YamlConfiguration.loadConfiguration((File)this.dataFile);
        this.load();
    }

    private void load() {
        if (this.dataConfig.getConfigurationSection("keys") == null) {
            return;
        }
        for (String uuidStr : this.dataConfig.getConfigurationSection("keys").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString((String)uuidStr);
                HashMap map = new HashMap();
                for (CrateType type : CrateType.values()) {
                    int amt = this.dataConfig.getInt("keys." + uuidStr + "." + type.name(), 0);
                    if (amt <= 0) continue;
                    map.put((Object)type, (Object)amt);
                }
                if (map.isEmpty()) continue;
                this.keys.put((Object)uuid, (Object)map);
            }
            catch (Exception exception) {}
        }
    }

    public void save() {
        for (Map.Entry entry : this.keys.entrySet()) {
            for (Map.Entry kv : ((Map)entry.getValue()).entrySet()) {
                this.dataConfig.set("keys." + String.valueOf((Object)entry.getKey()) + "." + ((CrateType)((Object)kv.getKey())).name(), kv.getValue());
            }
        }
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public int getKeys(UUID uuid, CrateType type) {
        return (Integer)((Map)this.keys.getOrDefault((Object)uuid, (Object)new HashMap())).getOrDefault((Object)type, (Object)0);
    }

    public void addKeys(UUID uuid, CrateType type, int amount) {
        ((Map)this.keys.computeIfAbsent((Object)uuid, k -> new HashMap())).merge((Object)type, (Object)amount, Integer::sum);
        this.save();
    }

    public void removeKey(UUID uuid, CrateType type, int amount) {
        Map map = (Map)this.keys.get((Object)uuid);
        if (map == null) {
            return;
        }
        int current = (Integer)map.getOrDefault((Object)type, (Object)0);
        int newVal = Math.max((int)0, (int)(current - amount));
        if (newVal == 0) {
            map.remove((Object)type);
        } else {
            map.put((Object)type, (Object)newVal);
        }
        this.save();
    }

    public void resetKeys(UUID uuid) {
        this.keys.remove((Object)uuid);
        this.dataConfig.set("keys." + String.valueOf((Object)uuid), null);
        this.save();
    }
}
