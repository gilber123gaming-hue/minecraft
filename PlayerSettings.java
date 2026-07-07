package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class PlayerSettings {
    private final Map<UUID, Map<Setting, Boolean>> settings = new HashMap();
    private final File dataFile = new File(EconomyPlugin.getInstance().getDataFolder(), "settings.yml");
    private final FileConfiguration dataConfig;

    public PlayerSettings() {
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
        if (this.dataConfig.getConfigurationSection("players") == null) {
            return;
        }
        for (String uuidStr : this.dataConfig.getConfigurationSection("players").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString((String)uuidStr);
                EnumMap map = new EnumMap(Setting.class);
                for (Setting s : Setting.values()) {
                    map.put((Object)s, (Object)this.dataConfig.getBoolean("players." + uuidStr + "." + s.name(), s.defaultValue));
                }
                this.settings.put((Object)uuid, (Object)map);
            }
            catch (Exception exception) {}
        }
    }

    public void save() {
        for (Map.Entry entry : this.settings.entrySet()) {
            for (Map.Entry kv : ((Map)entry.getValue()).entrySet()) {
                this.dataConfig.set("players." + String.valueOf((Object)entry.getKey()) + "." + ((Setting)((Object)kv.getKey())).name(), kv.getValue());
            }
        }
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public boolean get(UUID uuid, Setting setting) {
        return (Boolean)((Map)this.settings.getOrDefault((Object)uuid, (Object)Collections.emptyMap())).getOrDefault((Object)setting, (Object)setting.defaultValue);
    }

    public void set(UUID uuid, Setting setting, boolean value) {
        ((Map)this.settings.computeIfAbsent((Object)uuid, k -> new EnumMap(Setting.class))).put((Object)setting, (Object)value);
        this.save();
    }

    public void toggle(UUID uuid, Setting setting) {
        this.set(uuid, setting, !this.get(uuid, setting));
    }

    public boolean isTurboPlus(UUID uuid) {
        return EconomyPlugin.getInstance().getRankManager().hasTurboPlus(uuid);
    }

    public static enum Setting {
        SCOREBOARD("Scoreboard", "Show the sidebar scoreboard", true),
        SCOREBOARD_RANK("Rank", "Show your rank on the scoreboard", true),
        SCOREBOARD_MONEY("Money", "Show your money on the scoreboard", true),
        SCOREBOARD_SHARDS("Shards", "Show your shards on the scoreboard", true),
        SCOREBOARD_KILLS("Kills", "Show your kills on the scoreboard", true),
        SCOREBOARD_DEATHS("Deaths", "Show your deaths on the scoreboard", true),
        SCOREBOARD_PING("Ping", "Show your ping on the scoreboard", true),
        SCOREBOARD_TIME("Playtime", "Show your playtime on the scoreboard", true),
        SCOREBOARD_ONLINE("Online Count", "Show online players count", true),
        SCOREBOARD_KEY("Key Countdown", "Show key giveaway timer", true),
        PUBLIC_CHAT("Public Chat", "Receive messages in public chat", true),
        PRIVATE_MESSAGES("Private Messages", "Receive /msg private messages", true),
        TPA_REQUESTS("TPA Requests", "Receive /tpa teleport requests", true),
        TPA_HERE("TPA Here Requests", "Receive /tpahere requests", true),
        PAYMENT_ALERTS("Payment Alerts", "Receive payment notifications", true),
        JOIN_MESSAGES("Join Messages", "See player join/leave messages", true),
        DEATH_MESSAGES("Death Messages", "See player death messages", true),
        SHARD_ALERTS("Shard Alerts", "Receive shard reward notifications", true),
        MOB_SPAWNS("Mob Spawns", "See mob spawner notifications", true),
        BOUNTY("Bounty Alerts", "Receive bounty notifications", true),
        TELEPORT_CONFIRM("Teleport Confirm", "Show confirm screen before teleporting", true),
        TOTEM_PARTICLES("Totem Particles", "Show particles/sound when a totem saves you", true),
        EXPLOSION_PARTICLES("Explosion Particles", "Show particles from crystal explosions", true),
        EXPLOSION_SOUNDS("Explosion Sounds", "Play sound from crystal explosions", true),
        QUICK_BUY("Quick Buy", "Buy from /ah with no confirm screen", false),
        QUICK_SELL("Quick Sell", "Sell to /ah with no confirm screen", false),
        NIGHT_VISION("Night Vision", "Permanent night vision effect", false);

        public final String displayName;
        public final String description;
        public final boolean defaultValue;
        public final boolean turboOnly;

        private Setting(String displayName, String description, boolean defaultValue) {
            this.displayName = displayName;
            this.description = description;
            this.defaultValue = defaultValue;
            this.turboOnly = false;
        }
    }
}
