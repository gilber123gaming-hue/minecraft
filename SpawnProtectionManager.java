package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public class SpawnProtectionManager {
    private final Set<Long> footprint = new HashSet();
    private final Set<UUID> bypassPlayers = new HashSet();
    private int bottomY = 50;
    private int topY = 320;
    private World world;
    private final File dataFile = new File(EconomyPlugin.getInstance().getDataFolder(), "spawn_protection.yml");
    private final FileConfiguration dataConfig;

    public SpawnProtectionManager() {
        if (!this.dataFile.exists()) {
            try {
                this.dataFile.createNewFile();
            }
            catch (IOException e) {
                EconomyPlugin.getInstance().getLogger().severe("Could not create spawn_protection.yml!");
            }
        }
        this.dataConfig = YamlConfiguration.loadConfiguration((File)this.dataFile);
        this.load();
    }

    private void load() {
        this.footprint.clear();
        for (String s : this.dataConfig.getStringList("footprint")) {
            String[] parts = s.split(",");
            if (parts.length != 2) continue;
            try {
                this.footprint.add((Object)this.key(Integer.parseInt((String)parts[0]), Integer.parseInt((String)parts[1])));
            }
            catch (NumberFormatException numberFormatException) {}
        }
        this.bottomY = this.dataConfig.getInt("bottomY", 50);
        this.topY = this.dataConfig.getInt("topY", 320);
        String worldName = this.dataConfig.getString("world", null);
        if (worldName != null) {
            this.world = Bukkit.getWorld((String)worldName);
        }
    }

    public void save() {
        ArrayList list = new ArrayList();
        for (Long k : this.footprint) {
            int[] xz = this.unkey(k);
            list.add((Object)(xz[0] + "," + xz[1]));
        }
        this.dataConfig.set("footprint", (Object)list);
        this.dataConfig.set("bottomY", (Object)this.bottomY);
        this.dataConfig.set("topY", (Object)this.topY);
        if (this.world != null) {
            this.dataConfig.set("world", (Object)this.world.getName());
        }
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException e) {
            EconomyPlugin.getInstance().getLogger().severe("Could not save spawn_protection.yml!");
        }
    }

    private long key(int x, int z) {
        return (long)x << 32 ^ (long)z & 0xFFFFFFFFL;
    }

    private int[] unkey(long k) {
        return new int[]{(int)(k >> 32), (int)k};
    }

    public int scan(World world, int startX, int wallY, int startZ, int bottomY, int topY) {
        this.world = world;
        this.bottomY = bottomY;
        this.topY = topY;
        HashSet visited = new HashSet();
        ArrayDeque queue = new ArrayDeque();
        queue.add((Object)new int[]{startX, startZ});
        visited.add((Object)this.key(startX, startZ));
        int maxCells = 500000;
        int[][] dirs = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty() && visited.size() < maxCells) {
            int[] cur = (int[])queue.poll();
            for (int[] d : dirs) {
                int nx = cur[0] + d[0];
                int nz = cur[1] + d[1];
                long k = this.key(nx, nz);
                if (visited.contains((Object)k)) continue;
                visited.add((Object)k);
                Block b = world.getBlockAt(nx, wallY, nz);
                if (b.getType() == Material.RED_CONCRETE) continue;
                queue.add((Object)new int[]{nx, nz});
            }
        }
        this.footprint.clear();
        this.footprint.addAll((Collection)visited);
        this.save();
        return visited.size();
    }

    public boolean isProtected(Location loc) {
        if (this.world == null || loc.getWorld() == null || !loc.getWorld().equals((Object)this.world)) {
            return false;
        }
        if (loc.getBlockY() < this.bottomY || loc.getBlockY() > this.topY) {
            return false;
        }
        return this.footprint.contains((Object)this.key(loc.getBlockX(), loc.getBlockZ()));
    }

    public boolean isBypassing(Player player) {
        return this.bypassPlayers.contains((Object)player.getUniqueId());
    }

    public boolean toggleBypass(Player player) {
        UUID uuid = player.getUniqueId();
        if (this.bypassPlayers.contains((Object)uuid)) {
            this.bypassPlayers.remove((Object)uuid);
            return false;
        }
        this.bypassPlayers.add((Object)uuid);
        return true;
    }

    public int getFootprintSize() {
        return this.footprint.size();
    }
}
