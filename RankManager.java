package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class RankManager {
    private final Map<UUID, PlayerRank> playerRanks = new HashMap();
    private File dataFile = new File(EconomyPlugin.getInstance().getDataFolder(), "ranks.yml");
    private FileConfiguration dataConfig;

    public RankManager() {
        if (!this.dataFile.exists()) {
            try {
                this.dataFile.createNewFile();
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
        this.dataConfig = YamlConfiguration.loadConfiguration((File)this.dataFile);
        this.loadRanks();
        this.startExpiryChecker();
    }

    private void loadRanks() {
        if (this.dataConfig.getConfigurationSection("ranks") == null) {
            return;
        }
        for (String uuidStr : this.dataConfig.getConfigurationSection("ranks").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString((String)uuidStr);
                String rankName = this.dataConfig.getString("ranks." + uuidStr + ".rank");
                long expires = this.dataConfig.getLong("ranks." + uuidStr + ".expires");
                Rank rank = Rank.valueOf(rankName);
                this.playerRanks.put((Object)uuid, (Object)new PlayerRank(rank, expires));
            }
            catch (Exception exception) {}
        }
    }

    public void saveRanks() {
        for (Map.Entry entry : this.playerRanks.entrySet()) {
            String path = "ranks." + ((UUID)entry.getKey()).toString();
            this.dataConfig.set(path + ".rank", (Object)((PlayerRank)entry.getValue()).rank.name());
            this.dataConfig.set(path + ".expires", (Object)((PlayerRank)entry.getValue()).expiresAt);
        }
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setRank(UUID uuid, Rank rank, long expiresAt) {
        this.playerRanks.put((Object)uuid, (Object)new PlayerRank(rank, expiresAt));
        this.saveRanks();
        this.applyRank(uuid);
    }

    public void removeRank(UUID uuid) {
        this.playerRanks.remove((Object)uuid);
        this.dataConfig.set("ranks." + uuid.toString(), null);
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        this.applyRank(uuid);
    }

    public Rank getRank(UUID uuid) {
        PlayerRank pr = (PlayerRank)this.playerRanks.get((Object)uuid);
        if (pr == null || pr.isExpired()) {
            return Rank.DEFAULT;
        }
        return pr.rank;
    }

    public PlayerRank getPlayerRank(UUID uuid) {
        return (PlayerRank)this.playerRanks.get((Object)uuid);
    }

    public String getPrefix(UUID uuid) {
        return this.getRank((UUID)uuid).prefix;
    }

    public boolean hasTurboPlus(UUID uuid) {
        return this.getRank((UUID)uuid).hasTurboPlus;
    }

    private void applyRank(UUID uuid) {
        Player player = Bukkit.getPlayer((UUID)uuid);
        if (player == null) {
            return;
        }
        Rank rank = this.getRank(uuid);
        if (rank.isOp) {
            player.setOp(true);
        } else {
            player.setOp(false);
        }
        EconomyPlugin.getInstance().getHomesCommand().setTurboPlus(uuid, rank.hasTurboPlus);
        EconomyPlugin.getInstance().getScoreboardManager().updateScoreboard(player);
    }

    public void applyOnJoin(Player player) {
        UUID uuid = player.getUniqueId();
        PlayerRank pr = (PlayerRank)this.playerRanks.get((Object)uuid);
        if (pr != null && pr.isExpired()) {
            this.removeRank(uuid);
            player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Your rank has expired.");
            return;
        }
        this.applyRank(uuid);
    }

    private void startExpiryChecker() {
        Bukkit.getScheduler().runTaskTimer((Plugin)EconomyPlugin.getInstance(), () -> {
            ArrayList toRemove = new ArrayList();
            for (Map.Entry entry : this.playerRanks.entrySet()) {
                if (!((PlayerRank)entry.getValue()).isExpired()) continue;
                toRemove.add((Object)((UUID)entry.getKey()));
            }
            for (UUID uuid : toRemove) {
                Player player = Bukkit.getPlayer((UUID)uuid);
                if (player != null) {
                    player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Your rank has expired.");
                }
                this.removeRank(uuid);
            }
        }, 1200L, 1200L);
    }

    public static long parseDuration(String input) {
        if (input.equalsIgnoreCase("lifetime") || input.equalsIgnoreCase("perm")) {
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
                case 'w': {
                    millis += n * 604800000L;
                    break;
                }
                case 'y': {
                    millis += n * 31536000000L;
                }
            }
            num = "";
        }
        if (millis == 0L) {
            return -1L;
        }
        return System.currentTimeMillis() + millis;
    }

    public static String formatExpiry(long expiresAt) {
        if (expiresAt == -1L) {
            return "Lifetime";
        }
        long diff = expiresAt - System.currentTimeMillis();
        if (diff <= 0L) {
            return "Expired";
        }
        long days = diff / 86400000L;
        long hours = diff % 86400000L / 3600000L;
        if (days > 0L) {
            return days + "d " + hours + "h";
        }
        long mins = diff % 3600000L / 60000L;
        return hours + "h " + mins + "m";
    }

    public static enum Rank {
        OWNER(String.valueOf((Object)ChatColor.DARK_RED) + "[Owner]", true, true),
        CO_OWNER(String.valueOf((Object)ChatColor.RED) + "[Co-Owner]", true, true),
        SR_MOD(String.valueOf((Object)ChatColor.GOLD) + "[Sr-Mod]", false, true),
        MOD(String.valueOf((Object)ChatColor.YELLOW) + "[Mod]", false, true),
        HELPER(String.valueOf((Object)ChatColor.GREEN) + "[Helper]", false, true),
        TURBO_PLUS(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "[TURBO+]", false, true),
        MEDIA(String.valueOf((Object)ChatColor.AQUA) + "[Media]", false, true),
        DEFAULT(String.valueOf((Object)ChatColor.GRAY), false, false);

        public final String prefix;
        public final boolean isOp;
        public final boolean hasTurboPlus;

        private Rank(String prefix, boolean isOp, boolean hasTurboPlus) {
            this.prefix = prefix;
            this.isOp = isOp;
            this.hasTurboPlus = hasTurboPlus;
        }
    }

    public static class PlayerRank {
        public final Rank rank;
        public final long expiresAt;

        public PlayerRank(Rank rank, long expiresAt) {
            this.rank = rank;
            this.expiresAt = expiresAt;
        }

        public boolean isExpired() {
            if (this.expiresAt == -1L) {
                return false;
            }
            return System.currentTimeMillis() > this.expiresAt;
        }
    }
}
