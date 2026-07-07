package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public class PunishmentManager {
    private final Map<UUID, Map<String, Integer>> offenceCounts = new HashMap();
    private final Map<UUID, Ban> bans = new HashMap();
    private final File dataFile = new File(EconomyPlugin.getInstance().getDataFolder(), "punishments.yml");
    private final FileConfiguration dataConfig;

    public PunishmentManager() {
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
        UUID uuid2;
        if (this.dataConfig.getConfigurationSection("bans") != null) {
            for (String uuidStr : this.dataConfig.getConfigurationSection("bans").getKeys(false)) {
                try {
                    uuid2 = UUID.fromString((String)uuidStr);
                    String path = "bans." + uuidStr;
                    String name = this.dataConfig.getString(path + ".name");
                    String reason = this.dataConfig.getString(path + ".reason");
                    String by = this.dataConfig.getString(path + ".by");
                    long expires = this.dataConfig.getLong(path + ".expires");
                    long at = this.dataConfig.getLong(path + ".at");
                    int count = this.dataConfig.getInt(path + ".count", 1);
                    this.bans.put((Object)uuid2, (Object)new Ban(uuid2, name, reason, by, expires, at, count));
                }
                catch (Exception uuid2) {}
            }
        }
        if (this.dataConfig.getConfigurationSection("offences") != null) {
            for (String uuidStr : this.dataConfig.getConfigurationSection("offences").getKeys(false)) {
                try {
                    uuid2 = UUID.fromString((String)uuidStr);
                    HashMap counts = new HashMap();
                    for (String reason : this.dataConfig.getConfigurationSection("offences." + uuidStr).getKeys(false)) {
                        counts.put((Object)reason, (Object)this.dataConfig.getInt("offences." + uuidStr + "." + reason));
                    }
                    this.offenceCounts.put((Object)uuid2, (Object)counts);
                }
                catch (Exception exception) {}
            }
        }
    }

    public void save() {
        for (Map.Entry entry : this.bans.entrySet()) {
            String path = "bans." + String.valueOf((Object)entry.getKey());
            Ban b = (Ban)entry.getValue();
            this.dataConfig.set(path + ".name", (Object)b.playerName);
            this.dataConfig.set(path + ".reason", (Object)b.reason);
            this.dataConfig.set(path + ".by", (Object)b.bannedBy);
            this.dataConfig.set(path + ".expires", (Object)b.expiresAt);
            this.dataConfig.set(path + ".at", (Object)b.bannedAt);
            this.dataConfig.set(path + ".count", (Object)b.offenceCount);
        }
        for (Map.Entry entry : this.offenceCounts.entrySet()) {
            for (Map.Entry kv : ((Map)entry.getValue()).entrySet()) {
                this.dataConfig.set("offences." + String.valueOf((Object)entry.getKey()) + "." + (String)kv.getKey(), kv.getValue());
            }
        }
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public int getOffenceCount(UUID uuid, String reason) {
        return (Integer)((Map)this.offenceCounts.getOrDefault((Object)uuid, (Object)new HashMap())).getOrDefault((Object)reason, (Object)0);
    }

    private void incrementOffence(UUID uuid, String reason) {
        ((Map)this.offenceCounts.computeIfAbsent((Object)uuid, k -> new HashMap())).merge((Object)reason, (Object)1, Integer::sum);
    }

    public Ban getBan(UUID uuid) {
        Ban b = (Ban)this.bans.get((Object)uuid);
        if (b != null && b.isExpired()) {
            this.bans.remove((Object)uuid);
            this.dataConfig.set("bans." + String.valueOf((Object)uuid), null);
            this.save();
            return null;
        }
        return b;
    }

    public boolean isBanned(UUID uuid) {
        return this.getBan(uuid) != null;
    }

    public Ban ban(UUID uuid, String playerName, String reason, String bannedBy, long durationMs) {
        this.incrementOffence(uuid, reason);
        int count = this.getOffenceCount(uuid, reason);
        long expiresAt = durationMs == -1L ? -1L : System.currentTimeMillis() + durationMs;
        Ban ban = new Ban(uuid, playerName, reason, bannedBy, expiresAt, System.currentTimeMillis(), count);
        this.bans.put((Object)uuid, (Object)ban);
        this.save();
        Player p = Bukkit.getPlayer((UUID)uuid);
        if (p != null) {
            p.kickPlayer(this.formatBanMessage(ban));
        }
        return ban;
    }

    public void unban(UUID uuid) {
        this.bans.remove((Object)uuid);
        this.dataConfig.set("bans." + String.valueOf((Object)uuid), null);
        this.save();
    }

    public String formatBanMessage(Ban ban) {
        StringBuilder sb = new StringBuilder();
        sb.append("\u00a7cYou are banned from TurboSMP\n\n");
        sb.append("\u00a7fReason: \u00a7e").append(ban.reason).append("\n");
        sb.append("\u00a7fBanned by: \u00a7e").append(ban.bannedBy).append("\n");
        if (ban.expiresAt == -1L) {
            sb.append("\u00a7fExpires: \u00a7cPermanent");
        } else {
            sb.append("\u00a7fExpires: \u00a7e").append(this.formatExpiry(ban.expiresAt));
        }
        return sb.toString();
    }

    public String formatExpiry(long expiresAt) {
        if (expiresAt == -1L) {
            return "Permanent";
        }
        long diff = expiresAt - System.currentTimeMillis();
        if (diff <= 0L) {
            return "Expired";
        }
        long days = diff / 86400000L;
        long hours = diff % 86400000L / 3600000L;
        long mins = diff % 3600000L / 60000L;
        if (days > 0L) {
            return days + "d " + hours + "h";
        }
        if (hours > 0L) {
            return hours + "h " + mins + "m";
        }
        return mins + "m";
    }

    public static long parseDuration(String input) {
        if (input == null) {
            return -1L;
        }
        long millis = 0L;
        String num = "";
        for (char c : input.toCharArray()) {
            if (Character.isDigit((char)c)) {
                num = num + c;
                continue;
            }
            if (num.isEmpty()) continue;
            long n = Long.parseLong((String)num);
            switch (Character.toLowerCase((char)c)) {
                case 'y': {
                    millis += n * 31536000000L;
                    break;
                }
                case 'd': {
                    millis += n * 86400000L;
                    break;
                }
                case 'h': {
                    millis += n * 3600000L;
                    break;
                }
                case 'm': {
                    millis += n * 60000L;
                    break;
                }
                case 's': {
                    millis += n * 1000L;
                }
            }
            num = "";
        }
        return millis == 0L ? -1L : millis;
    }

    public Collection<Ban> getAllBans() {
        return this.bans.values();
    }

    public static class Ban {
        public final UUID uuid;
        public final String playerName;
        public final String reason;
        public final String bannedBy;
        public final long expiresAt;
        public final long bannedAt;
        public int offenceCount;

        public Ban(UUID uuid, String playerName, String reason, String bannedBy, long expiresAt, long bannedAt, int offenceCount) {
            this.uuid = uuid;
            this.playerName = playerName;
            this.reason = reason;
            this.bannedBy = bannedBy;
            this.expiresAt = expiresAt;
            this.bannedAt = bannedAt;
            this.offenceCount = offenceCount;
        }

        public boolean isExpired() {
            return this.expiresAt != -1L && System.currentTimeMillis() > this.expiresAt;
        }

        public boolean isActive() {
            return !this.isExpired();
        }
    }
}
