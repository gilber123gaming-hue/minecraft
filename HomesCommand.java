package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public class HomesCommand
implements CommandExecutor,
Listener {
    private static final String HOMES_TITLE = "homesmenu";
    private static final int DEFAULT_HOME_LIMIT = 2;
    private static final int TURBO_PLUS_HOME_LIMIT = 5;
    private static final int TOTAL_SLOTS = 5;
    private final Map<UUID, Map<String, Location>> homes = new HashMap();
    private final Set<UUID> turboPlusPlayers = new HashSet();
    private final Map<UUID, Map<Integer, String>> slotNames = new HashMap();
    private File dataFile = new File(EconomyPlugin.getInstance().getDataFolder(), "homes.yml");
    private FileConfiguration dataConfig;

    public HomesCommand() {
        if (!this.dataFile.exists()) {
            try {
                this.dataFile.createNewFile();
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }
        this.dataConfig = YamlConfiguration.loadConfiguration((File)this.dataFile);
        this.loadHomes();
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    private void loadHomes() {
        if (this.dataConfig.getConfigurationSection("homes") == null) {
            return;
        }
        for (String uuidStr : this.dataConfig.getConfigurationSection("homes").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString((String)uuidStr);
                HashMap playerHomes = new HashMap();
                if (this.dataConfig.getConfigurationSection("homes." + uuidStr) != null) {
                    for (String homeName : this.dataConfig.getConfigurationSection("homes." + uuidStr).getKeys(false)) {
                        String path = "homes." + uuidStr + "." + homeName;
                        String worldName = this.dataConfig.getString(path + ".world");
                        double x = this.dataConfig.getDouble(path + ".x");
                        double y = this.dataConfig.getDouble(path + ".y");
                        double z = this.dataConfig.getDouble(path + ".z");
                        float yaw = (float)this.dataConfig.getDouble(path + ".yaw");
                        float pitch = (float)this.dataConfig.getDouble(path + ".pitch");
                        if (Bukkit.getWorld((String)worldName) == null) continue;
                        playerHomes.put((Object)homeName, (Object)new Location(Bukkit.getWorld((String)worldName), x, y, z, yaw, pitch));
                    }
                }
                this.homes.put((Object)uuid, (Object)playerHomes);
            }
            catch (Exception exception) {}
        }
    }

    private void saveHomes() {
        for (Map.Entry entry : this.homes.entrySet()) {
            String uuidStr = ((UUID)entry.getKey()).toString();
            this.dataConfig.set("homes." + uuidStr, null);
            for (Map.Entry home : ((Map)entry.getValue()).entrySet()) {
                String path = "homes." + uuidStr + "." + (String)home.getKey();
                Location loc = (Location)home.getValue();
                this.dataConfig.set(path + ".world", (Object)loc.getWorld().getName());
                this.dataConfig.set(path + ".x", (Object)loc.getX());
                this.dataConfig.set(path + ".y", (Object)loc.getY());
                this.dataConfig.set(path + ".z", (Object)loc.getZ());
                this.dataConfig.set(path + ".yaw", (Object)Float.valueOf((float)loc.getYaw()));
                this.dataConfig.set(path + ".pitch", (Object)Float.valueOf((float)loc.getPitch()));
            }
        }
        try {
            this.dataConfig.save(this.dataFile);
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setTurboPlus(UUID uuid, boolean value) {
        if (value) {
            this.turboPlusPlayers.add((Object)uuid);
        } else {
            this.turboPlusPlayers.remove((Object)uuid);
        }
    }

    private int getHomeLimit(Player player) {
        if (this.turboPlusPlayers.contains((Object)player.getUniqueId())) {
            return 5;
        }
        return 2;
    }

    private Map<String, Location> getPlayerHomes(Player player) {
        return (Map)this.homes.computeIfAbsent((Object)player.getUniqueId(), k -> new HashMap());
    }

    private Map<Integer, String> getSlotNames(Player player) {
        Map slots = (Map)this.slotNames.computeIfAbsent((Object)player.getUniqueId(), k -> new LinkedHashMap());
        Map<String, Location> playerHomes = this.getPlayerHomes(player);
        block0: for (String name : playerHomes.keySet()) {
            if (slots.containsValue((Object)name)) continue;
            for (int i = 0; i < 5; ++i) {
                if (slots.containsKey((Object)i)) continue;
                slots.put((Object)i, (Object)name);
                continue block0;
            }
        }
        return slots;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        String cmd = label.toLowerCase();
        if (cmd.equals((Object)"sethome")) {
            String name = args.length > 0 ? args[0] : "home";
            Map<String, Location> playerHomes = this.getPlayerHomes(player);
            int limit = this.getHomeLimit(player);
            if (!playerHomes.containsKey((Object)name) && playerHomes.size() >= limit) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You have reached your home limit (" + limit + ")!");
                if (!this.turboPlusPlayers.contains((Object)player.getUniqueId())) {
                    player.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Upgrade to TURBO+ for up to 5 homes!");
                }
                return true;
            }
            playerHomes.put((Object)name, (Object)player.getLocation());
            this.homes.put((Object)player.getUniqueId(), playerHomes);
            Map<Integer, String> slots = this.getSlotNames(player);
            if (!slots.containsValue((Object)name)) {
                for (int i = 0; i < 5; ++i) {
                    if (slots.containsKey((Object)i)) continue;
                    slots.put((Object)i, (Object)name);
                    break;
                }
            }
            this.saveHomes();
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Home '" + name + "' set!");
            return true;
        }
        if (cmd.equals((Object)"delhome")) {
            String name = args.length > 0 ? args[0] : "home";
            Map<String, Location> playerHomes = this.getPlayerHomes(player);
            if (!playerHomes.containsKey((Object)name)) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Home '" + name + "' not found!");
                return true;
            }
            playerHomes.remove((Object)name);
            Map<Integer, String> slots = this.getSlotNames(player);
            slots.entrySet().removeIf(e -> ((String)e.getValue()).equals((Object)name));
            this.saveHomes();
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Home '" + name + "' deleted!");
            return true;
        }
        if (cmd.equals((Object)"home")) {
            if (args.length > 0) {
                String name = args[0];
                Map<String, Location> playerHomes = this.getPlayerHomes(player);
                if (!playerHomes.containsKey((Object)name)) {
                    player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Home '" + name + "' not found!");
                    return true;
                }
                ((Location)playerHomes.get((Object)name)).getChunk();
                player.teleport((Location)playerHomes.get((Object)name));
                player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Teleported to '" + name + "'!");
                return true;
            }
            this.openHomesMenu(player);
            return true;
        }
        this.openHomesMenu(player);
        return true;
    }

    private void openHomesMenu(Player player) {
        Map<String, Location> playerHomes = this.getPlayerHomes(player);
        int limit = this.getHomeLimit(player);
        Map<Integer, String> slots = this.getSlotNames(player);
        Inventory inv = Bukkit.createInventory(null, (int)27, (String)HOMES_TITLE);
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fm = filler.getItemMeta();
        fm.setDisplayName(" ");
        filler.setItemMeta(fm);
        for (int i = 0; i < 27; ++i) {
            inv.setItem(i, filler);
        }
        int[] bedSlots = new int[]{10, 11, 12, 13, 14};
        for (int i = 0; i < 5; ++i) {
            ArrayList bl;
            ItemMeta bm;
            ItemStack bed;
            boolean hasHome;
            int invSlot = bedSlots[i];
            boolean isUnlocked = i < limit;
            String homeName = (String)slots.get((Object)i);
            boolean bl2 = hasHome = homeName != null && playerHomes.containsKey((Object)homeName);
            if (!isUnlocked) {
                ItemStack locked = new ItemStack(Material.PURPLE_STAINED_GLASS_PANE);
                ItemMeta lm = locked.getItemMeta();
                lm.setDisplayName(String.valueOf((Object)ChatColor.DARK_PURPLE) + String.valueOf((Object)ChatColor.BOLD) + "TURBO+ Only");
                ArrayList ll = new ArrayList();
                ll.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Upgrade to TURBO+ to unlock"));
                ll.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "this home slot!"));
                ll.add((Object)"");
                ll.add((Object)(String.valueOf((Object)ChatColor.LIGHT_PURPLE) + "TURBO+ gets 5 homes"));
                lm.setLore((List)ll);
                locked.setItemMeta(lm);
                inv.setItem(invSlot, locked);
                continue;
            }
            if (hasHome) {
                bed = new ItemStack(Material.BLUE_BED);
                bm = bed.getItemMeta();
                bm.setDisplayName(String.valueOf((Object)ChatColor.AQUA) + String.valueOf((Object)ChatColor.BOLD) + homeName);
                bl = new ArrayList();
                bl.add((Object)(String.valueOf((Object)ChatColor.GREEN) + "Click to teleport home"));
                bl.add((Object)(String.valueOf((Object)ChatColor.RED) + "Shift-click to delete"));
                bm.setLore((List)bl);
                bed.setItemMeta(bm);
                inv.setItem(invSlot, bed);
                continue;
            }
            bed = new ItemStack(Material.RED_BED);
            bm = bed.getItemMeta();
            bm.setDisplayName(String.valueOf((Object)ChatColor.YELLOW) + "Empty Home Slot " + (i + 1));
            bl = new ArrayList();
            bl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Click to set this as your home"));
            bl.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "at your current location"));
            bm.setLore((List)bl);
            bed.setItemMeta(bm);
            inv.setItem(invSlot, bed);
        }
        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta im = info.getItemMeta();
        im.setDisplayName(String.valueOf((Object)ChatColor.GOLD) + "Your Homes (" + playerHomes.size() + "/" + limit + ")");
        ArrayList il = new ArrayList();
        il.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Click a red bed to set home here"));
        il.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Click a blue bed to teleport"));
        il.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Shift-click blue bed to delete"));
        if (!this.turboPlusPlayers.contains((Object)player.getUniqueId())) {
            il.add((Object)"");
            il.add((Object)(String.valueOf((Object)ChatColor.YELLOW) + "TURBO+ unlocks 5 homes!"));
        }
        im.setLore((List)il);
        info.setItemMeta(im);
        inv.setItem(22, info);
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.RED) + "X Close");
        close.setItemMeta(cm);
        inv.setItem(26, close);
        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getWhoClicked();
        if (!event.getView().getTitle().equals((Object)HOMES_TITLE)) {
            return;
        }
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }
        int slot = event.getSlot();
        int[] bedSlots = new int[]{10, 11, 12, 13, 14};
        if (slot == 26 && clicked.getType() == Material.BARRIER) {
            player.closeInventory();
            return;
        }
        int bedIndex = -1;
        for (int i = 0; i < bedSlots.length; ++i) {
            if (bedSlots[i] != slot) continue;
            bedIndex = i;
            break;
        }
        if (bedIndex == -1) {
            return;
        }
        int limit = this.getHomeLimit(player);
        if (bedIndex >= limit) {
            return;
        }
        Map<String, Location> playerHomes = this.getPlayerHomes(player);
        Map<Integer, String> slots = this.getSlotNames(player);
        if (clicked.getType() == Material.BLUE_BED) {
            String homeName = (String)slots.get((Object)bedIndex);
            if (homeName == null || !playerHomes.containsKey((Object)homeName)) {
                return;
            }
            if (event.isShiftClick()) {
                playerHomes.remove((Object)homeName);
                slots.remove((Object)bedIndex);
                this.saveHomes();
                player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Home '" + homeName + "' deleted!");
                this.openHomesMenu(player);
            } else {
                ((Location)playerHomes.get((Object)homeName)).getChunk();
                player.closeInventory();
                player.teleport((Location)playerHomes.get((Object)homeName));
                player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Teleported to '" + homeName + "'!");
            }
        } else if (clicked.getType() == Material.RED_BED) {
            String defaultName = "home" + (bedIndex + 1);
            playerHomes.put((Object)defaultName, (Object)player.getLocation());
            slots.put((Object)bedIndex, (Object)defaultName);
            this.homes.put((Object)player.getUniqueId(), playerHomes);
            this.saveHomes();
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Home set! Use /sethome <name> to set a named home.");
            this.openHomesMenu(player);
        }
    }
}
