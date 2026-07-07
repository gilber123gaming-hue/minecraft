package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class BountyManager {
    private final Map<UUID, Bounty> bounties = new HashMap();
    private final File dataFile = new File(EconomyPlugin.getInstance().getDataFolder(), "bounties.yml");
    private final FileConfiguration dataConfig;

    public BountyManager() {
        if (!this.dataFile.exists()) {
            try {
                this.dataFile.createNewFile();
            }
            catch (IOException e) {
                EconomyPlugin.getInstance().getLogger().severe("Could not create bounties.yml!");
            }
        }
        this.dataConfig = YamlConfiguration.loadConfiguration((File)this.dataFile);
        this.load();
    }

    private void load() {
        this.bounties.clear();
        if (this.dataConfig.getConfigurationSection("bounties") == null) {
            return;
        }
        for (String key : this.dataConfig.getConfigurationSection("bounties").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString((String)key);
                String name = this.dataConfig.getString("bounties." + key + ".name", "Unknown");
                double amount = this.dataConfig.getDouble("bounties." + key + ".amount", 0.0);
                if (!(amount > 0.0)) continue;
                this.bounties.put((Object)uuid, (Object)new Bounty(uuid, name, amount));
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
    }

    public void save() {
        this.dataConfig.set("bounties", null);
        for (Bounty b : this.bounties.values()) {
            this.dataConfig.set("bounties." + String.valueOf((Object)b.targetUUID) + ".name", (Object)b.targetName);
            this.dataConfig.set("bounties." + String.valueOf((Object)b.targetUUID) + ".amount", (Object)b.amount);
        }
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException e) {
            EconomyPlugin.getInstance().getLogger().severe("Could not save bounties.yml!");
        }
    }

    public double addBounty(UUID targetUUID, String targetName, double amount) {
        Bounty existing = (Bounty)this.bounties.get((Object)targetUUID);
        if (existing != null) {
            existing.amount += amount;
        } else {
            this.bounties.put((Object)targetUUID, (Object)new Bounty(targetUUID, targetName, amount));
        }
        this.save();
        return ((Bounty)this.bounties.get((Object)targetUUID)).amount;
    }

    public double getBounty(UUID targetUUID) {
        Bounty b = (Bounty)this.bounties.get((Object)targetUUID);
        return b != null ? b.amount : 0.0;
    }

    public double claimBounty(UUID targetUUID) {
        Bounty b = (Bounty)this.bounties.remove((Object)targetUUID);
        this.save();
        return b != null ? b.amount : 0.0;
    }

    public List<Bounty> getAllSortedDescending() {
        ArrayList list = new ArrayList(this.bounties.values());
        list.sort((a, b) -> Double.compare((double)b.amount, (double)a.amount));
        return list;
    }

    public static class Bounty {
        public final UUID targetUUID;
        public final String targetName;
        public double amount;

        public Bounty(UUID targetUUID, String targetName, double amount) {
            this.targetUUID = targetUUID;
            this.targetName = targetName;
            this.amount = amount;
        }
    }
}
