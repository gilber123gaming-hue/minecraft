package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public class RTPCommand
implements CommandExecutor,
Listener {
    private static final String RTP_TITLE = "rtpmenu";
    private final Map<UUID, BukkitTask> countdownTasks = new HashMap();
    private final Map<UUID, Location> foundLocations = new HashMap();
    private static final Set<Material> UNSAFE = new HashSet((Collection)Arrays.asList((Object[])new Material[]{Material.WATER, Material.LAVA, Material.AIR, Material.VOID_AIR, Material.CAVE_AIR, Material.FIRE, Material.SOUL_FIRE, Material.MAGMA_BLOCK, Material.CACTUS, Material.SWEET_BERRY_BUSH}));

    public RTPCommand() {
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        if (EconomyPlugin.getInstance().getCombatManager().isInCombat(player)) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot RTP while in combat!");
            return true;
        }
        if (EconomyPlugin.getInstance().getWagerManager().isInDuel(player)) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot RTP while in a duel!");
            return true;
        }
        this.openRTPMenu(player);
        return true;
    }

    private void openRTPMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, (int)27, (String)RTP_TITLE);
        ItemStack overworld = new ItemStack(Material.GRASS_BLOCK);
        ItemMeta om = overworld.getItemMeta();
        om.setDisplayName(String.valueOf((Object)ChatColor.GREEN) + String.valueOf((Object)ChatColor.BOLD) + "Overworld RTP");
        ArrayList ol = new ArrayList();
        ol.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Teleport to a random land"));
        ol.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "location in the Overworld"));
        ol.add((Object)"");
        ol.add((Object)(String.valueOf((Object)ChatColor.YELLOW) + "5 second countdown"));
        om.setLore((List)ol);
        overworld.setItemMeta(om);
        inv.setItem(11, overworld);
        ItemStack nether = new ItemStack(Material.NETHERRACK);
        ItemMeta nm = nether.getItemMeta();
        nm.setDisplayName(String.valueOf((Object)ChatColor.RED) + String.valueOf((Object)ChatColor.BOLD) + "Nether RTP");
        ArrayList nl = new ArrayList();
        nl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Teleport to a random land"));
        nl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "location in the Nether"));
        nl.add((Object)"");
        nl.add((Object)(String.valueOf((Object)ChatColor.YELLOW) + "5 second countdown"));
        nm.setLore((List)nl);
        nether.setItemMeta(nm);
        inv.setItem(13, nether);
        ItemStack end = new ItemStack(Material.END_STONE);
        ItemMeta em = end.getItemMeta();
        em.setDisplayName(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + String.valueOf((Object)ChatColor.BOLD) + "End RTP");
        ArrayList el = new ArrayList();
        el.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Teleport to a random land"));
        el.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "location in the End"));
        el.add((Object)"");
        el.add((Object)(String.valueOf((Object)ChatColor.YELLOW) + "5 second countdown"));
        em.setLore((List)el);
        end.setItemMeta(em);
        inv.setItem(15, end);
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fm = filler.getItemMeta();
        fm.setDisplayName(" ");
        filler.setItemMeta(fm);
        for (int i = 0; i < 27; ++i) {
            if (inv.getItem(i) != null) continue;
            inv.setItem(i, filler);
        }
        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getWhoClicked();
        if (!event.getView().getTitle().equals((Object)RTP_TITLE)) {
            return;
        }
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }
        String worldName = null;
        if (clicked.getType() == Material.GRASS_BLOCK) {
            worldName = "world";
        } else if (clicked.getType() == Material.NETHERRACK) {
            worldName = "world_nether";
        } else if (clicked.getType() == Material.END_STONE) {
            worldName = "world_the_end";
        }
        if (worldName == null) {
            return;
        }
        player.closeInventory();
        this.startCountdownWithSearch(player, worldName);
    }

    private void startCountdownWithSearch(Player player, String worldName) {
        if (this.countdownTasks.containsKey((Object)player.getUniqueId())) {
            ((BukkitTask)this.countdownTasks.get((Object)player.getUniqueId())).cancel();
        }
        this.foundLocations.remove((Object)player.getUniqueId());
        World world = Bukkit.getWorld((String)worldName);
        if (world == null) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "That world isn't available right now.");
            return;
        }
        boolean turboPlus = EconomyPlugin.getInstance().getRankManager().hasTurboPlus(player.getUniqueId());
        int startSeconds = turboPlus ? 3 : 5;
        Location destination = this.findGuaranteedSafeLocation(world, worldName);
        this.foundLocations.put((Object)player.getUniqueId(), (Object)destination);
        player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Teleporting in " + String.valueOf((Object)ChatColor.GOLD) + startSeconds + String.valueOf((Object)ChatColor.YELLOW) + " seconds..." + (String)(turboPlus ? String.valueOf((Object)ChatColor.LIGHT_PURPLE) + " (TURBO+ fast RTP)" : ""));
        int[] countdown = new int[]{startSeconds};
        BukkitTask task = Bukkit.getScheduler().runTaskTimer((Plugin)EconomyPlugin.getInstance(), () -> {
            if (!player.isOnline()) {
                this.countdownTasks.remove((Object)player.getUniqueId());
                this.foundLocations.remove((Object)player.getUniqueId());
                return;
            }
            countdown[0] = countdown[0] - 1;
            if (countdown[0] > 0) {
                player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + countdown[0] + "...");
            } else {
                ((BukkitTask)this.countdownTasks.get((Object)player.getUniqueId())).cancel();
                this.countdownTasks.remove((Object)player.getUniqueId());
                Location loc = (Location)this.foundLocations.remove((Object)player.getUniqueId());
                player.teleport(loc);
                player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Teleported to a random location!");
                Bukkit.getScheduler().runTaskLater((Plugin)EconomyPlugin.getInstance(), () -> {
                    if (player.isOnline()) {
                        this.verifyAndFixLanding(player, 0);
                    }
                }, 10L);
            }
        }, 20L, 20L);
        this.countdownTasks.put((Object)player.getUniqueId(), (Object)task);
    }

    private Location findGuaranteedSafeLocation(World world, String worldName) {
        int z;
        int x;
        int attempt;
        Random rand = new Random();
        int range = 10000;
        int minRange = 1000;
        for (attempt = 0; attempt < 300; ++attempt) {
            x = (rand.nextInt(range - minRange) + minRange) * (rand.nextBoolean() ? 1 : -1);
            z = (rand.nextInt(range - minRange) + minRange) * (rand.nextBoolean() ? 1 : -1);
            Location found = null;
            if (worldName.equals((Object)"world")) {
                found = RTPCommand.findOverworldSafe(world, x, z);
            } else if (worldName.equals((Object)"world_nether")) {
                found = RTPCommand.findNetherSafe(world, x, z);
            } else if (worldName.equals((Object)"world_the_end")) {
                found = RTPCommand.findEndSafe(world, x, z);
            }
            if (found == null) continue;
            return found;
        }
        for (attempt = 0; attempt < 50; ++attempt) {
            int y;
            x = (rand.nextInt(range - minRange) + minRange) * (rand.nextBoolean() ? 1 : -1);
            Material ground = world.getBlockAt(x, y = world.getHighestBlockYAt(x, z = (rand.nextInt(range - minRange) + minRange) * (rand.nextBoolean() ? 1 : -1)), z).getType();
            if (!ground.isSolid() || UNSAFE.contains((Object)ground)) continue;
            return new Location(world, (double)x + 0.5, (double)(y + 1), (double)z + 0.5);
        }
        return world.getSpawnLocation();
    }

    private void verifyAndFixLanding(Player player, int retryCount) {
        boolean stuck;
        if (retryCount >= 3) {
            return;
        }
        Location loc = player.getLocation();
        Material feet = loc.getBlock().getType();
        Material below = loc.clone().subtract(0.0, 1.0, 0.0).getBlock().getType();
        boolean bl = stuck = feet.isSolid() || feet == Material.WATER || feet == Material.LAVA || below == Material.WATER || below == Material.LAVA;
        if (!stuck) {
            return;
        }
        World world = loc.getWorld();
        String worldName = world.getName();
        Location fixed = this.findGuaranteedSafeLocation(world, worldName);
        player.teleport(fixed);
        player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Adjusting your landing spot...");
        Bukkit.getScheduler().runTaskLater((Plugin)EconomyPlugin.getInstance(), () -> {
            if (player.isOnline()) {
                this.verifyAndFixLanding(player, retryCount + 1);
            }
        }, 10L);
    }

    public static Location findOverworldSafe(World world, int x, int z) {
        int y = world.getHighestBlockYAt(x, z);
        Block ground = world.getBlockAt(x, y, z);
        Block above = world.getBlockAt(x, y + 1, z);
        Block above2 = world.getBlockAt(x, y + 2, z);
        Block above3 = world.getBlockAt(x, y + 3, z);
        if (UNSAFE.contains((Object)ground.getType())) {
            return null;
        }
        if (!ground.getType().isSolid()) {
            return null;
        }
        if (!above.getType().isAir() && above.getType() != Material.CAVE_AIR) {
            return null;
        }
        if (!above2.getType().isAir() && above2.getType() != Material.CAVE_AIR) {
            return null;
        }
        if (!above3.getType().isAir() && above3.getType() != Material.CAVE_AIR) {
            return null;
        }
        int waterCount = 0;
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dz = -3; dz <= 3; ++dz) {
                int ny = world.getHighestBlockYAt(x + dx, z + dz);
                Material m = world.getBlockAt(x + dx, ny, z + dz).getType();
                if (m != Material.WATER) continue;
                ++waterCount;
            }
        }
        if (waterCount > 24) {
            return null;
        }
        return new Location(world, (double)x + 0.5, (double)(y + 1), (double)z + 0.5);
    }

    public static Location findNetherSafe(World world, int x, int z) {
        for (int y = 100; y > 10; --y) {
            Block block = world.getBlockAt(x, y, z);
            Block above = world.getBlockAt(x, y + 1, z);
            Block above2 = world.getBlockAt(x, y + 2, z);
            if (!block.getType().isSolid() || UNSAFE.contains((Object)block.getType()) || !above.getType().isAir() && above.getType() != Material.CAVE_AIR || !above2.getType().isAir() && above2.getType() != Material.CAVE_AIR) continue;
            return new Location(world, (double)x + 0.5, (double)(y + 1), (double)z + 0.5);
        }
        return null;
    }

    public static Location findEndSafe(World world, int x, int z) {
        for (int y = 120; y > 0; --y) {
            Block block = world.getBlockAt(x, y, z);
            Block above = world.getBlockAt(x, y + 1, z);
            Block above2 = world.getBlockAt(x, y + 2, z);
            if (!block.getType().isSolid() || UNSAFE.contains((Object)block.getType()) || !above.getType().isAir() && above.getType() != Material.CAVE_AIR || !above2.getType().isAir() && above2.getType() != Material.CAVE_AIR) continue;
            return new Location(world, (double)x + 0.5, (double)(y + 1), (double)z + 0.5);
        }
        return null;
    }
}
