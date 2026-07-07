package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.NumberFormatUtil;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public class EconomyManager {
    private final EconomyPlugin plugin;
    private final Map<UUID, Double> balances = new HashMap();
    private final Map<UUID, Integer> shards = new HashMap();
    private final Map<UUID, Double> pendingPayments = new HashMap();
    private File dataFile;
    private FileConfiguration dataConfig;

    public EconomyManager(EconomyPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "balances.yml");
        if (!this.dataFile.exists()) {
            try {
                this.dataFile.createNewFile();
            }
            catch (IOException e) {
                plugin.getLogger().severe("Could not create balances.yml!");
            }
        }
        this.dataConfig = YamlConfiguration.loadConfiguration((File)this.dataFile);
        this.loadAll();
    }

    private void loadAll() {
        UUID uuid2;
        if (this.dataConfig.getConfigurationSection("balances") != null) {
            for (String key : this.dataConfig.getConfigurationSection("balances").getKeys(false)) {
                try {
                    uuid2 = UUID.fromString((String)key);
                    double balance = this.dataConfig.getDouble("balances." + key);
                    this.balances.put((Object)uuid2, (Object)balance);
                }
                catch (IllegalArgumentException uuid2) {}
            }
        }
        if (this.dataConfig.getConfigurationSection("shards") != null) {
            for (String key : this.dataConfig.getConfigurationSection("shards").getKeys(false)) {
                try {
                    uuid2 = UUID.fromString((String)key);
                    int shard = this.dataConfig.getInt("shards." + key);
                    this.shards.put((Object)uuid2, (Object)shard);
                }
                catch (IllegalArgumentException uuid3) {}
            }
        }
        if (this.dataConfig.getConfigurationSection("pending") != null) {
            for (String key : this.dataConfig.getConfigurationSection("pending").getKeys(false)) {
                try {
                    uuid2 = UUID.fromString((String)key);
                    double amount = this.dataConfig.getDouble("pending." + key);
                    this.pendingPayments.put((Object)uuid2, (Object)amount);
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
        }
    }

    public void saveAll() {
        for (Map.Entry entry : this.balances.entrySet()) {
            this.dataConfig.set("balances." + ((UUID)entry.getKey()).toString(), entry.getValue());
        }
        for (Map.Entry entry : this.shards.entrySet()) {
            this.dataConfig.set("shards." + ((UUID)entry.getKey()).toString(), entry.getValue());
        }
        for (Map.Entry entry : this.pendingPayments.entrySet()) {
            this.dataConfig.set("pending." + ((UUID)entry.getKey()).toString(), entry.getValue());
        }
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException e) {
            this.plugin.getLogger().severe("Could not save balances.yml!");
        }
    }

    public double getBalance(Player player) {
        return (Double)this.balances.getOrDefault((Object)player.getUniqueId(), (Object)0.0);
    }

    public double getBalanceByUUID(UUID uuid) {
        return (Double)this.balances.getOrDefault((Object)uuid, (Object)0.0);
    }

    public void setBalance(Player player, double amount) {
        this.balances.put((Object)player.getUniqueId(), (Object)Math.max((double)0.0, (double)amount));
        this.saveAll();
    }

    public void setBalanceByUUID(UUID uuid, double amount) {
        this.balances.put((Object)uuid, (Object)Math.max((double)0.0, (double)amount));
        this.saveAll();
    }

    public void addBalance(Player player, double amount) {
        this.setBalance(player, this.getBalance(player) + amount);
    }

    public void addBalanceByUUID(UUID uuid, double amount) {
        this.balances.merge((Object)uuid, (Object)amount, Double::sum);
        this.saveAll();
    }

    public boolean withdraw(Player player, double amount) {
        double current = this.getBalance(player);
        if (current < amount) {
            return false;
        }
        this.setBalance(player, current - amount);
        return true;
    }

    public boolean withdrawByUUID(UUID uuid, double amount) {
        double current = this.getBalanceByUUID(uuid);
        if (current < amount) {
            return false;
        }
        this.balances.put((Object)uuid, (Object)(current - amount));
        this.saveAll();
        return true;
    }

    public void addPendingPayment(UUID uuid, double amount) {
        this.pendingPayments.merge((Object)uuid, (Object)amount, Double::sum);
        this.saveAll();
    }

    public double getPendingPayment(UUID uuid) {
        return (Double)this.pendingPayments.getOrDefault((Object)uuid, (Object)0.0);
    }

    public void clearPendingPayment(UUID uuid) {
        this.pendingPayments.remove((Object)uuid);
        this.dataConfig.set("pending." + uuid.toString(), null);
        this.saveAll();
    }

    public int getShardsByUUID(UUID uuid) {
        return (Integer)this.shards.getOrDefault((Object)uuid, (Object)0);
    }

    public Map<UUID, Double> getAllBalances() {
        return Collections.unmodifiableMap(this.balances);
    }

    public int getShards(Player player) {
        return (Integer)this.shards.getOrDefault((Object)player.getUniqueId(), (Object)0);
    }

    public void addShards(Player player, int amount) {
        this.shards.merge((Object)player.getUniqueId(), (Object)amount, Integer::sum);
        this.saveAll();
    }

    public void setShards(Player player, int amount) {
        this.shards.put((Object)player.getUniqueId(), (Object)Math.max((int)0, (int)amount));
        this.saveAll();
    }

    public boolean withdrawShards(Player player, int amount) {
        int current = this.getShards(player);
        if (current < amount) {
            return false;
        }
        this.setShards(player, current - amount);
        return true;
    }

    public void resetPlayer(UUID uuid) {
        this.balances.put((Object)uuid, (Object)0.0);
        this.shards.put((Object)uuid, (Object)0);
        this.pendingPayments.remove((Object)uuid);
        this.dataConfig.set("pending." + String.valueOf((Object)uuid), null);
        this.saveAll();
    }

    public String format(double amount) {
        return "$" + NumberFormatUtil.format(amount);
    }
}
