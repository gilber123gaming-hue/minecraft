package com.economy.plugin;

import com.economy.plugin.AFKCommand;
import com.economy.plugin.CrateListener;
import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.NumberFormatUtil;
import com.economy.plugin.PlayerSettings;
import com.economy.plugin.RankManager;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class ScoreboardManager {
    private final EconomyManager economy;
    private final Map<UUID, Long> joinTimes = new HashMap();
    private final Map<UUID, Long> playtimeMinutes = new HashMap();
    private final Map<UUID, Integer> kills = new HashMap();
    private final Map<UUID, Integer> deaths = new HashMap();
    private long nextKeyMillis = System.currentTimeMillis() + 3600000L;
    private final File dataFile;
    private final FileConfiguration dataConfig;

    public ScoreboardManager(EconomyManager economy) {
        this.economy = economy;
        this.dataFile = new File(EconomyPlugin.getInstance().getDataFolder(), "stats.yml");
        if (!this.dataFile.exists()) {
            try {
                this.dataFile.createNewFile();
            }
            catch (IOException e) {
                EconomyPlugin.getInstance().getLogger().severe("Could not create stats.yml!");
            }
        }
        this.dataConfig = YamlConfiguration.loadConfiguration((File)this.dataFile);
        this.loadAll();
        this.startScoreboardUpdater();
        this.startShardReward();
        this.startAutoSave();
        this.startHourlyKeyGiveaway();
    }

    private void loadAll() {
        if (this.dataConfig.getConfigurationSection("kills") != null) {
            for (String key : this.dataConfig.getConfigurationSection("kills").getKeys(false)) {
                try {
                    this.kills.put((Object)UUID.fromString((String)key), (Object)this.dataConfig.getInt("kills." + key));
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
        }
        if (this.dataConfig.getConfigurationSection("deaths") != null) {
            for (String key : this.dataConfig.getConfigurationSection("deaths").getKeys(false)) {
                try {
                    this.deaths.put((Object)UUID.fromString((String)key), (Object)this.dataConfig.getInt("deaths." + key));
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
        }
        if (this.dataConfig.getConfigurationSection("playtime") != null) {
            for (String key : this.dataConfig.getConfigurationSection("playtime").getKeys(false)) {
                try {
                    this.playtimeMinutes.put((Object)UUID.fromString((String)key), (Object)this.dataConfig.getLong("playtime." + key));
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
        }
    }

    public void saveAll() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            UUID uuid = p.getUniqueId();
            if (this.joinTimes.containsKey((Object)uuid)) {
                long sessionMinutes = (System.currentTimeMillis() - (Long)this.joinTimes.get((Object)uuid)) / 60000L;
                long stored = (Long)this.playtimeMinutes.getOrDefault((Object)uuid, (Object)0L);
                this.dataConfig.set("playtime." + String.valueOf((Object)uuid), (Object)(stored + sessionMinutes));
                continue;
            }
            this.dataConfig.set("playtime." + String.valueOf((Object)uuid), this.playtimeMinutes.getOrDefault((Object)uuid, (Object)0L));
        }
        for (Map.Entry e : this.playtimeMinutes.entrySet()) {
            if (this.joinTimes.containsKey(e.getKey())) continue;
            this.dataConfig.set("playtime." + String.valueOf((Object)e.getKey()), e.getValue());
        }
        for (Map.Entry e : this.kills.entrySet()) {
            this.dataConfig.set("kills." + String.valueOf((Object)e.getKey()), e.getValue());
        }
        for (Map.Entry e : this.deaths.entrySet()) {
            this.dataConfig.set("deaths." + String.valueOf((Object)e.getKey()), e.getValue());
        }
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException e) {
            EconomyPlugin.getInstance().getLogger().severe("Could not save stats.yml!");
        }
    }

    private void startAutoSave() {
        Bukkit.getScheduler().runTaskTimerAsynchronously((Plugin)EconomyPlugin.getInstance(), this::saveAll, 6000L, 6000L);
    }

    public void onJoin(Player player) {
        this.joinTimes.put((Object)player.getUniqueId(), (Object)System.currentTimeMillis());
    }

    public void onQuit(Player player) {
        UUID uuid = player.getUniqueId();
        if (this.joinTimes.containsKey((Object)uuid)) {
            long sessionMinutes = (System.currentTimeMillis() - (Long)this.joinTimes.get((Object)uuid)) / 60000L;
            this.playtimeMinutes.merge((Object)uuid, (Object)sessionMinutes, Long::sum);
            this.joinTimes.remove((Object)uuid);
        }
        this.saveAll();
    }

    public void addKill(Player player) {
        this.kills.merge((Object)player.getUniqueId(), (Object)1, Integer::sum);
        this.updateScoreboard(player);
        this.saveAll();
    }

    public void addDeath(Player player) {
        this.deaths.merge((Object)player.getUniqueId(), (Object)1, Integer::sum);
        this.updateScoreboard(player);
        this.saveAll();
    }

    public int getKills(Player player) {
        return (Integer)this.kills.getOrDefault((Object)player.getUniqueId(), (Object)0);
    }

    public int getDeaths(Player player) {
        return (Integer)this.deaths.getOrDefault((Object)player.getUniqueId(), (Object)0);
    }

    public int getKillsByUUID(UUID uuid) {
        return (Integer)this.kills.getOrDefault((Object)uuid, (Object)0);
    }

    public int getDeathsByUUID(UUID uuid) {
        return (Integer)this.deaths.getOrDefault((Object)uuid, (Object)0);
    }

    public String getPlaytime(Player player) {
        return this.getPlaytimeByUUID(player.getUniqueId());
    }

    public String getPlaytimeByUUID(UUID uuid) {
        long total = (Long)this.playtimeMinutes.getOrDefault((Object)uuid, (Object)0L);
        if (this.joinTimes.containsKey((Object)uuid)) {
            total += (System.currentTimeMillis() - (Long)this.joinTimes.get((Object)uuid)) / 60000L;
        }
        long hours = total / 60L;
        long mins = total % 60L;
        return hours + "h " + mins + "m";
    }

    public void resetStats(UUID uuid) {
        this.kills.remove((Object)uuid);
        this.deaths.remove((Object)uuid);
        this.playtimeMinutes.remove((Object)uuid);
        if (this.joinTimes.containsKey((Object)uuid)) {
            this.joinTimes.put((Object)uuid, (Object)System.currentTimeMillis());
        }
        this.dataConfig.set("kills." + String.valueOf((Object)uuid), null);
        this.dataConfig.set("deaths." + String.valueOf((Object)uuid), null);
        this.dataConfig.set("playtime." + String.valueOf((Object)uuid), null);
        this.saveAll();
    }

    private void startScoreboardUpdater() {
        Bukkit.getScheduler().runTaskTimer((Plugin)EconomyPlugin.getInstance(), () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                this.updateScoreboard(player);
                this.updateTabName(player);
            }
        }, 0L, 20L);
    }

    private void startShardReward() {
        Bukkit.getScheduler().runTaskTimer((Plugin)EconomyPlugin.getInstance(), () -> {
            AFKCommand afkCommand = EconomyPlugin.getInstance().getAFKCommand();
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!afkCommand.isAFK(player)) continue;
                CrateListener cl = EconomyPlugin.getInstance().getCrateListener();
                int shardAmount = cl != null && cl.hasShardBooster(player.getUniqueId()) ? 2 : 1;
                this.economy.addShards(player, shardAmount);
                PlayerSettings ps = EconomyPlugin.getInstance().getPlayerSettings();
                if (ps.get(player.getUniqueId(), PlayerSettings.Setting.SHARD_ALERTS)) {
                    String boostTag = shardAmount == 2 ? String.valueOf((Object)ChatColor.GOLD) + " (2x Boosted!)" : "";
                    player.sendMessage(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "\u2726 +" + shardAmount + " Shard! Total: " + String.valueOf((Object)ChatColor.AQUA) + this.economy.getShards(player) + boostTag);
                }
                this.updateScoreboard(player);
            }
        }, 1200L, 1200L);
    }

    public void updateTabName(Player player) {
        RankManager rankManager = EconomyPlugin.getInstance().getRankManager();
        String prefix = rankManager.getPrefix(player.getUniqueId());
        if (prefix.isEmpty()) {
            player.setPlayerListName(String.valueOf((Object)ChatColor.WHITE) + player.getName());
            player.setDisplayName(String.valueOf((Object)ChatColor.WHITE) + player.getName());
        } else {
            player.setPlayerListName(prefix + " " + String.valueOf((Object)ChatColor.WHITE) + player.getName());
            player.setDisplayName(prefix + " " + String.valueOf((Object)ChatColor.WHITE) + player.getName());
        }
    }

    public void updateScoreboard(Player player) {
        PlayerSettings ps = EconomyPlugin.getInstance().getPlayerSettings();
        UUID uuid = player.getUniqueId();
        org.bukkit.scoreboard.ScoreboardManager sm = Bukkit.getScoreboardManager();
        if (!ps.get(uuid, PlayerSettings.Setting.SCOREBOARD)) {
            player.setScoreboard(sm.getNewScoreboard());
            return;
        }
        RankManager rankManager = EconomyPlugin.getInstance().getRankManager();
        RankManager.Rank rank = rankManager.getRank(uuid);
        String prefix = rank.prefix;
        String title = String.valueOf((Object)ChatColor.GOLD) + String.valueOf((Object)ChatColor.BOLD) + "TURBO SMP";
        Scoreboard board = sm.getNewScoreboard();
        Objective obj = board.registerNewObjective("economy", Criteria.DUMMY, title);
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        this.setupTabTeams(board, player);
        int line = 20;
        this.score(obj, String.valueOf((Object)ChatColor.DARK_GRAY) + "\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac\u25ac", line--);
        if (rank != RankManager.Rank.DEFAULT && ps.get(uuid, PlayerSettings.Setting.SCOREBOARD_RANK)) {
            this.score(obj, String.valueOf((Object)ChatColor.WHITE) + "Rank: " + prefix, line--);
        }
        if (ps.get(uuid, PlayerSettings.Setting.SCOREBOARD_MONEY)) {
            this.score(obj, String.valueOf((Object)ChatColor.YELLOW) + "Money: " + String.valueOf((Object)ChatColor.GREEN) + this.economy.format(this.economy.getBalance(player)), line--);
        }
        if (ps.get(uuid, PlayerSettings.Setting.SCOREBOARD_SHARDS)) {
            this.score(obj, String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "Shards: " + String.valueOf((Object)ChatColor.AQUA) + "\u2726 " + NumberFormatUtil.format(this.economy.getShards(player)), line--);
        }
        if (ps.get(uuid, PlayerSettings.Setting.SCOREBOARD_KILLS)) {
            this.score(obj, String.valueOf((Object)ChatColor.RED) + "Kills: " + String.valueOf((Object)ChatColor.WHITE) + this.getKills(player), line--);
        }
        if (ps.get(uuid, PlayerSettings.Setting.SCOREBOARD_DEATHS)) {
            this.score(obj, String.valueOf((Object)ChatColor.DARK_RED) + "Deaths: " + String.valueOf((Object)ChatColor.WHITE) + this.getDeaths(player), line--);
        }
        if (ps.get(uuid, PlayerSettings.Setting.SCOREBOARD_PING)) {
            this.score(obj, String.valueOf((Object)ChatColor.GOLD) + "Ping: " + String.valueOf((Object)ChatColor.WHITE) + this.getPing(player) + "ms", line--);
        }
        if (ps.get(uuid, PlayerSettings.Setting.SCOREBOARD_KEY)) {
            this.score(obj, String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "Keyall: " + String.valueOf((Object)ChatColor.WHITE) + this.getKeyCountdown(), line--);
        }
        if (ps.get(uuid, PlayerSettings.Setting.SCOREBOARD_TIME)) {
            this.score(obj, String.valueOf((Object)ChatColor.AQUA) + "Playtime: " + String.valueOf((Object)ChatColor.WHITE) + this.getPlaytime(player), line--);
        }
        if (ps.get(uuid, PlayerSettings.Setting.SCOREBOARD_ONLINE)) {
            this.score(obj, String.valueOf((Object)ChatColor.GREEN) + this.getOnlineStatusText(), line--);
        }
        this.score(obj, String.valueOf((Object)ChatColor.YELLOW) + "IP: " + String.valueOf((Object)ChatColor.WHITE) + "turbosmp.mnt.li", line--);
        player.setScoreboard(board);
    }

    private void startHourlyKeyGiveaway() {
        Bukkit.getScheduler().runTaskTimer((Plugin)EconomyPlugin.getInstance(), () -> {
            this.nextKeyMillis = System.currentTimeMillis() + 3600000L;
        }, 72000L, 72000L);
    }

    public String getKeyCountdown() {
        long msLeft = this.nextKeyMillis - System.currentTimeMillis();
        if (msLeft < 0L) {
            msLeft = 0L;
        }
        long totalSeconds = msLeft / 1000L;
        long hours = totalSeconds / 3600L;
        long minutes = totalSeconds % 3600L / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0L) {
            return hours + "h " + minutes + "m " + seconds + "s";
        }
        return minutes + "m " + seconds + "s";
    }

    public String getOnlineStatusText() {
        int online;
        return online + ((online = Bukkit.getOnlinePlayers().size()) == 1 ? " Player Online" : " Players Online");
    }

    public int getPing(Player player) {
        try {
            return player.getPing();
        }
        catch (Throwable t) {
            return 0;
        }
    }

    private void setupTabTeams(Scoreboard board, Player viewer) {
        RankManager.Rank r;
        LinkedHashMap teamPrefix = new LinkedHashMap();
        teamPrefix.put((Object)RankManager.Rank.OWNER, (Object)"A_");
        teamPrefix.put((Object)RankManager.Rank.CO_OWNER, (Object)"B_");
        teamPrefix.put((Object)RankManager.Rank.SR_MOD, (Object)"C_");
        teamPrefix.put((Object)RankManager.Rank.MOD, (Object)"D_");
        teamPrefix.put((Object)RankManager.Rank.HELPER, (Object)"E_");
        teamPrefix.put((Object)RankManager.Rank.MEDIA, (Object)"F_");
        teamPrefix.put((Object)RankManager.Rank.TURBO_PLUS, (Object)"G_");
        teamPrefix.put((Object)RankManager.Rank.DEFAULT, (Object)"H_");
        HashMap teams = new HashMap();
        for (Map.Entry entry : teamPrefix.entrySet()) {
            Team team = board.registerNewTeam((String)entry.getValue() + ((RankManager.Rank)((Object)entry.getKey())).name());
            r = (RankManager.Rank)((Object)entry.getKey());
            if (r != RankManager.Rank.DEFAULT) {
                team.setPrefix(r.prefix + " ");
            }
            team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
            teams.put((Object)r, (Object)team);
        }
        RankManager rankManager = EconomyPlugin.getInstance().getRankManager();
        for (Player p : Bukkit.getOnlinePlayers()) {
            r = rankManager.getRank(p.getUniqueId());
            Team team = (Team)teams.get((Object)r);
            if (team == null) continue;
            team.addEntry(p.getName());
        }
    }

    private void score(Objective obj, String text, int value) {
        obj.getScore(text).setScore(value);
    }
}
