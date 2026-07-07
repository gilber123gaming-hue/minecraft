package com.economy.plugin;

import com.economy.plugin.RankManager;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class SpawnStashCommand
implements CommandExecutor,
TabCompleter {
    private final RankManager rankManager;
    private static final List<String> TYPES = Arrays.asList((Object[])new String[]{"spawnerbox", "stash", "farm", "xray"});
    private static final List<String> XRAY_TYPES = Arrays.asList((Object[])new String[]{"diamonds", "netherite", "emerald", "gold", "iron", "redstone", "lapis"});

    public SpawnStashCommand(RankManager rankManager) {
        this.rankManager = rankManager;
    }

    private boolean hasPermission(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return true;
        }
        UUID uuid = ((Player)sender).getUniqueId();
        RankManager.Rank rank = this.rankManager.getRank(uuid);
        return rank == RankManager.Rank.OWNER || rank == RankManager.Rank.CO_OWNER || rank == RankManager.Rank.SR_MOD || rank == RankManager.Rank.MOD;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!this.hasPermission(sender)) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return TYPES;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("xray")) {
            return XRAY_TYPES;
        }
        return Collections.emptyList();
    }

    /*
     * Exception decompiling
     */
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.SwitchStringRewriter$TooOptimisticMatchException
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:1580986)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4198595)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4200357)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3554934)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3555056)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:907620)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4176904)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:524672)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3959296)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    private void buildSpawnerBox(Location origin, Player player) {
        World world = origin.getWorld();
        int bx = origin.getBlockX();
        int by = origin.getBlockY();
        int bz = origin.getBlockZ();
        for (int x = -3; x <= 3; ++x) {
            for (int y = 0; y <= 4; ++y) {
                for (int z = -3; z <= 3; ++z) {
                    Block b = world.getBlockAt(bx + x, by + y, bz + z);
                    boolean wall = x == -3 || x == 3 || z == -3 || z == 3 || y == 0 || y == 4;
                    b.setType(wall ? Material.COBBLESTONE : Material.AIR);
                }
            }
        }
        world.getBlockAt(bx - 1, by + 1, bz - 1).setType(Material.SPAWNER);
        world.getBlockAt(bx + 1, by + 1, bz - 1).setType(Material.SPAWNER);
        world.getBlockAt(bx - 1, by + 1, bz + 1).setType(Material.SPAWNER);
        world.getBlockAt(bx + 1, by + 1, bz + 1).setType(Material.SPAWNER);
        world.getBlockAt(bx, by + 1, bz).setType(Material.CHEST);
        world.getBlockAt(bx, by + 3, bz).setType(Material.TORCH);
        world.getBlockAt(bx - 2, by + 3, bz).setType(Material.TORCH);
        world.getBlockAt(bx + 2, by + 3, bz).setType(Material.TORCH);
    }

    private void buildStash(Location origin, Player player) {
        int y;
        int z;
        int x;
        World world = origin.getWorld();
        int bx = origin.getBlockX();
        int by = origin.getBlockY();
        int bz = origin.getBlockZ();
        for (x = -4; x <= 4; ++x) {
            for (int y2 = 0; y2 <= 4; ++y2) {
                for (int z2 = -4; z2 <= 4; ++z2) {
                    boolean wall;
                    Block b = world.getBlockAt(bx + x, by + y2, bz + z2);
                    boolean bl = wall = x == -4 || x == 4 || z2 == -4 || z2 == 4 || y2 == 0 || y2 == 4;
                    if (wall) {
                        boolean mossy = (Math.abs((int)x) + Math.abs((int)z2) + y2) % 3 == 0;
                        b.setType(mossy ? Material.MOSSY_STONE_BRICKS : Material.STONE_BRICKS);
                        continue;
                    }
                    b.setType(Material.AIR);
                }
            }
        }
        for (x = -3; x <= 3; ++x) {
            for (int z3 = -3; z3 <= 3; ++z3) {
                world.getBlockAt(bx + x, by + 1, bz + z3).setType(Material.POLISHED_ANDESITE);
            }
        }
        world.getBlockAt(bx, by + 2, bz).setType(Material.RED_CARPET);
        world.getBlockAt(bx - 1, by + 2, bz).setType(Material.RED_CARPET);
        world.getBlockAt(bx + 1, by + 2, bz).setType(Material.RED_CARPET);
        world.getBlockAt(bx, by + 2, bz - 1).setType(Material.RED_CARPET);
        world.getBlockAt(bx, by + 2, bz + 1).setType(Material.RED_CARPET);
        for (x = -2; x <= 2; ++x) {
            world.getBlockAt(bx + x, by + 2, bz - 3).setType(Material.CHEST);
        }
        for (x = -2; x <= 2; ++x) {
            world.getBlockAt(bx + x, by + 2, bz + 3).setType(Material.CHEST);
        }
        for (z = -1; z <= 1; ++z) {
            world.getBlockAt(bx - 3, by + 2, bz + z).setType(Material.CHEST);
        }
        for (z = -1; z <= 1; ++z) {
            world.getBlockAt(bx + 3, by + 2, bz + z).setType(Material.CHEST);
        }
        world.getBlockAt(bx - 3, by + 2, bz - 3).setType(Material.BARREL);
        world.getBlockAt(bx + 3, by + 2, bz - 3).setType(Material.BARREL);
        world.getBlockAt(bx - 3, by + 2, bz + 3).setType(Material.BARREL);
        world.getBlockAt(bx + 3, by + 2, bz + 3).setType(Material.BARREL);
        world.getBlockAt(bx - 2, by + 3, bz - 3).setType(Material.WALL_TORCH);
        world.getBlockAt(bx + 2, by + 3, bz - 3).setType(Material.WALL_TORCH);
        world.getBlockAt(bx - 2, by + 3, bz + 3).setType(Material.WALL_TORCH);
        world.getBlockAt(bx + 2, by + 3, bz + 3).setType(Material.WALL_TORCH);
        world.getBlockAt(bx - 3, by + 3, bz).setType(Material.WALL_TORCH);
        world.getBlockAt(bx + 3, by + 3, bz).setType(Material.WALL_TORCH);
        world.getBlockAt(bx - 2, by + 2, bz - 2).setType(Material.CRAFTING_TABLE);
        world.getBlockAt(bx + 2, by + 2, bz - 2).setType(Material.FURNACE);
        world.getBlockAt(bx - 2, by + 2, bz + 2).setType(Material.FURNACE);
        world.getBlockAt(bx + 2, by + 2, bz + 2).setType(Material.RED_BED);
        for (y = by + 5; y <= by + 9; ++y) {
            world.getBlockAt(bx, y, bz).setType(Material.AIR);
            world.getBlockAt(bx, y, bz + 1).setType(Material.AIR);
        }
        for (y = by + 5; y <= by + 9; ++y) {
            Block ladder = world.getBlockAt(bx, y, bz + 1);
            ladder.setType(Material.LADDER);
        }
    }

    private void buildFarm(Location origin, Player player) {
        World world = origin.getWorld();
        int bx = origin.getBlockX();
        int by = origin.getBlockY();
        int bz = origin.getBlockZ();
        for (int x = -4; x <= 4; ++x) {
            for (int y = 0; y <= 4; ++y) {
                for (int z = -4; z <= 4; ++z) {
                    Block b = world.getBlockAt(bx + x, by + y, bz + z);
                    boolean wall = x == -4 || x == 4 || z == -4 || z == 4 || y == 0 || y == 4;
                    b.setType(wall ? Material.STONE_BRICKS : Material.AIR);
                }
            }
        }
        world.getBlockAt(bx, by + 1, bz - 3).setType(Material.WATER);
        world.getBlockAt(bx, by + 1, bz + 3).setType(Material.WATER);
        world.getBlockAt(bx - 3, by + 1, bz).setType(Material.WATER);
        world.getBlockAt(bx + 3, by + 1, bz).setType(Material.WATER);
        Random r = new Random();
        Material[] crops = new Material[]{Material.WHEAT, Material.CARROTS, Material.POTATOES};
        for (int x = -3; x <= 3; ++x) {
            for (int z = -3; z <= 3; ++z) {
                if (x == 0 || z == 0) continue;
                world.getBlockAt(bx + x, by + 1, bz + z).setType(Material.FARMLAND);
                world.getBlockAt(bx + x, by + 2, bz + z).setType(crops[r.nextInt(crops.length)]);
            }
        }
        world.getBlockAt(bx - 2, by + 3, bz - 2).setType(Material.TORCH);
        world.getBlockAt(bx + 2, by + 3, bz - 2).setType(Material.TORCH);
        world.getBlockAt(bx - 2, by + 3, bz + 2).setType(Material.TORCH);
        world.getBlockAt(bx + 2, by + 3, bz + 2).setType(Material.TORCH);
        world.getBlockAt(bx - 3, by + 2, bz - 3).setType(Material.CHEST);
        world.getBlockAt(bx + 3, by + 2, bz - 3).setType(Material.CHEST);
        world.getBlockAt(bx - 3, by + 2, bz + 3).setType(Material.CHEST);
        world.getBlockAt(bx + 3, by + 2, bz + 3).setType(Material.CHEST);
        world.getBlockAt(bx - 2, by + 2, bz - 3).setType(Material.CRAFTING_TABLE);
        world.getBlockAt(bx + 2, by + 2, bz - 3).setType(Material.FURNACE);
        world.getBlockAt(bx, by + 2, bz - 3).setType(Material.BARREL);
        world.getBlockAt(bx - 3, by + 2, bz).setType(Material.FURNACE);
        world.getBlockAt(bx, by + 2, bz + 3).setType(Material.RED_BED);
    }

    /*
     * Exception decompiling
     */
    private void buildXrayVein(Location origin, Player player, String type) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.SwitchStringRewriter$TooOptimisticMatchException
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:1580986)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4198595)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4200357)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3554934)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3555056)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:907620)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4176904)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:524672)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3959296)
         */
        throw new IllegalStateException("Decompilation failed");
    }
}
