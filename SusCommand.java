package com.economy.plugin;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;

public class SusCommand implements CommandExecutor, TabCompleter, Listener {

    private final RankManager rankManager;
    private final AntiCheatMonitor monitor;
    private final PunishmentManager punishments;

    private static final String TITLE = "sus_gui";
    private static final int PLAYERS_PER_PAGE = 28;
    private static final int PREV_SLOT = 45;
    private static final int INFO_SLOT = 49;
    private static final int NEXT_SLOT = 53;

    private final Map<UUID, Integer> viewerPage = new HashMap<>();
    private final Map<UUID, List<UUID>> viewerData = new HashMap<>();

    // Per-staff-member: which targets they've already teleported to investigate,
    // and how many flags that target had at the time. Once they've looked at
    // someone, that person drops off THAT staff member's list until new flags
    // come in (other staff still see them normally).
    private final Map<UUID, Map<UUID, Integer>> dismissedByViewer = new HashMap<>();

    public SusCommand(RankManager rankManager, AntiCheatMonitor monitor, PunishmentManager punishments) {
        this.rankManager = rankManager;
        this.monitor = monitor;
        this.punishments = punishments;
        Bukkit.getPluginManager().registerEvents(this, EconomyPlugin.getInstance());
    }

    private boolean hasPermission(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return true;
        }
        UUID uuid = ((Player) sender).getUniqueId();
        RankManager.Rank rank = this.rankManager.getRank(uuid);
        return rank == RankManager.Rank.OWNER || rank == RankManager.Rank.CO_OWNER
                || rank == RankManager.Rank.SR_MOD || rank == RankManager.Rank.MOD;
    }

    public List<String> onTabComplete(CommandSender s, Command c, String a, String[] args) {
        if (!this.hasPermission(s)) {
            return Collections.emptyList();
        }
        return null;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Players only.");
            return true;
        }
        if (!this.hasPermission(sender)) {
            sender.sendMessage(ChatColor.RED + "Unknown command.");
            return true;
        }
        Player staff = (Player) sender;
        if (args.length >= 2 && args[0].equalsIgnoreCase("flag")) {
            Player t = Bukkit.getPlayer(args[1]);
            if (t == null) {
                staff.sendMessage(ChatColor.RED + "Player not online.");
                return true;
            }
            String reason = args.length > 2 ? String.join(" ", Arrays.copyOfRange(args, 2, args.length)) : "Manual flag";
            this.monitor.addManualFlag(t.getName(), t.getUniqueId(), reason);
            staff.sendMessage(ChatColor.GREEN + "Flagged " + t.getName() + ".");
            return true;
        }
        if (args.length >= 2 && args[0].equalsIgnoreCase("clear")) {
            Player t = Bukkit.getPlayer(args[1]);
            if (t == null) {
                staff.sendMessage(ChatColor.RED + "Player not online.");
                return true;
            }
            this.monitor.clearFlags(t.getUniqueId());
            staff.sendMessage(ChatColor.GREEN + "Cleared flags for " + t.getName());
            return true;
        }
        this.openGui(staff, 0);
        return true;
    }

    /**
     * Suspects for this specific viewer: has active flags, isn't banned (already
     * dealt with), and hasn't been dismissed by this viewer since their last flag.
     */
    private List<UUID> getSorted(Player staff) {
        Map<UUID, Integer> dismissed = this.dismissedByViewer.getOrDefault(staff.getUniqueId(), Collections.emptyMap());
        return this.monitor.getAllFlags().entrySet().stream()
                .filter(e -> !e.getValue().isEmpty())
                .filter(e -> !this.punishments.isBanned(e.getKey()))
                .filter(e -> {
                    Integer dismissedAtCount = dismissed.get(e.getKey());
                    return dismissedAtCount == null || e.getValue().size() > dismissedAtCount;
                })
                .sorted((a, b) -> {
                    int vlDiff = this.monitor.getVl(b.getKey()) - this.monitor.getVl(a.getKey());
                    return vlDiff != 0 ? vlDiff : b.getValue().size() - a.getValue().size();
                })
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private void openGui(Player staff, int page) {
        List<UUID> sorted = this.getSorted(staff);
        int maxPage = sorted.isEmpty() ? 0 : (sorted.size() - 1) / PLAYERS_PER_PAGE;
        if (page < 0) page = 0;
        if (page > maxPage) page = maxPage;

        this.viewerPage.put(staff.getUniqueId(), page);
        this.viewerData.put(staff.getUniqueId(), sorted);

        Inventory inv = Bukkit.createInventory(null, 54, TITLE);
        ItemStack darkPane = this.pane(Material.BLACK_STAINED_GLASS_PANE);
        ItemStack grayPane = this.pane(Material.GRAY_STAINED_GLASS_PANE);
        for (int i = 0; i < 54; ++i) {
            inv.setItem(i, darkPane);
        }
        for (int row = 0; row < 4; ++row) {
            for (int col = 1; col <= 7; ++col) {
                inv.setItem(row * 9 + col, grayPane);
            }
        }

        if (sorted.isEmpty()) {
            ItemStack none = new ItemStack(Material.LIME_CONCRETE);
            ItemMeta m = none.getItemMeta();
            m.setDisplayName(ChatColor.GREEN + "\u2714 No suspicious players!");
            m.setLore(Collections.singletonList(ChatColor.GRAY + "The server looks clean."));
            none.setItemMeta(m);
            inv.setItem(22, none);
        } else {
            int start = page * PLAYERS_PER_PAGE;
            int idx = 0;
            for (int i = start; i < sorted.size() && idx < PLAYERS_PER_PAGE; ++i, ++idx) {
                int row = idx / 7;
                int col = idx % 7 + 1;
                inv.setItem(row * 9 + col, this.makeIcon(sorted.get(i)));
            }
        }

        if (page > 0) {
            inv.setItem(PREV_SLOT, this.navBtn(Material.ARROW, ChatColor.YELLOW + "\u25c0 Previous Page",
                    ChatColor.GRAY + "Page " + page + " of " + (maxPage + 1)));
        }

        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta im = info.getItemMeta();
        im.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + "Sus List");
        im.setLore(Arrays.asList(
                ChatColor.GRAY + "Page " + (page + 1) + " of " + (maxPage + 1),
                ChatColor.GRAY + "Flagged: " + sorted.size() + " player(s)",
                "",
                ChatColor.YELLOW + "Left-click: Teleport to player",
                ChatColor.RED + "Right-click: Ban for hacks (7d)",
                ChatColor.AQUA + "Shift+click: Clear all flags"
        ));
        info.setItemMeta(im);
        inv.setItem(INFO_SLOT, info);

        if (page < maxPage) {
            inv.setItem(NEXT_SLOT, this.navBtn(Material.ARROW, ChatColor.YELLOW + "Next Page \u25b6",
                    ChatColor.GRAY + "Page " + (page + 2) + " of " + (maxPage + 1)));
        }

        staff.openInventory(inv);
    }

    private ItemStack makeIcon(UUID uuid) {
        List<AntiCheatMonitor.SusFlag> flagList = this.monitor.getFlags(uuid);
        int vl = this.monitor.getVl(uuid);
        String name = flagList.isEmpty() ? "Unknown" : flagList.get(0).playerName;
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        Player online = Bukkit.getPlayer(uuid);
        if (online != null) {
            name = online.getName();
            meta.setOwningPlayer((OfflinePlayer) online);
        }
        String nameColor = vl >= 80 ? ChatColor.RED.toString() : (vl >= 40 ? ChatColor.GOLD.toString() : ChatColor.YELLOW.toString());
        meta.setDisplayName(nameColor + ChatColor.BOLD + name + ChatColor.RESET + ChatColor.GRAY
                + " [VL:" + vl + "]" + ChatColor.DARK_GRAY + " (" + flagList.size() + " flags)");

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Status: " + (online != null ? ChatColor.GREEN + "\u25cf Online" : ChatColor.RED + "\u25cf Offline"));
        lore.add(ChatColor.GRAY + "VL Score: " + ChatColor.YELLOW + vl);
        lore.add("");
        int start = Math.max(0, flagList.size() - 6);
        for (int i = start; i < flagList.size(); ++i) {
            AntiCheatMonitor.SusFlag f = flagList.get(i);
            String time = new SimpleDateFormat("HH:mm:ss").format(new Date(f.timestamp));
            String sevColor = f.severity == 3 ? ChatColor.RED.toString() : (f.severity == 2 ? ChatColor.YELLOW.toString() : ChatColor.GRAY.toString());
            lore.add(sevColor + "\u25b8 " + f.reason + ChatColor.DARK_GRAY + " [" + time + "]");
            lore.add(ChatColor.GRAY + "  " + f.detail);
        }
        if (flagList.size() > 6) {
            lore.add(ChatColor.DARK_GRAY + "  ... and " + (flagList.size() - 6) + " more");
        }
        lore.add("");
        if (online != null) {
            lore.add(ChatColor.YELLOW + "Left-click \u00bb Teleport");
            lore.add(ChatColor.RED + "Right-click \u00bb Ban (hacks 7d)");
            lore.add(ChatColor.AQUA + "Shift+click \u00bb Clear flags");
        } else {
            lore.add(ChatColor.RED + "Player is offline");
            lore.add(ChatColor.AQUA + "Shift+click \u00bb Clear flags");
        }
        meta.setLore(lore);
        head.setItemMeta(meta);
        return head;
    }

    private ItemStack navBtn(Material mat, String name, String lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Collections.singletonList(lore));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack pane(Material mat) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(" ");
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        if (!e.getView().getTitle().equals(TITLE)) {
            return;
        }
        e.setCancelled(true);
        if (e.getClickedInventory() == null) {
            return;
        }
        if (!e.getClickedInventory().equals(e.getView().getTopInventory())) {
            return;
        }

        Player staff = (Player) e.getWhoClicked();
        int slot = e.getSlot();
        int page = this.viewerPage.getOrDefault(staff.getUniqueId(), 0);
        List<UUID> data = this.viewerData.get(staff.getUniqueId());
        if (data == null) {
            return;
        }

        if (slot == PREV_SLOT && page > 0) {
            this.openGui(staff, page - 1);
            return;
        }
        if (slot == NEXT_SLOT) {
            this.openGui(staff, page + 1);
            return;
        }

        int row = slot / 9;
        int col = slot % 9;
        if (row < 0 || row > 3 || col < 1 || col > 7) {
            return;
        }
        int idx = page * PLAYERS_PER_PAGE + row * 7 + (col - 1);
        if (idx >= data.size()) {
            return;
        }

        UUID targetUUID = data.get(idx);
        Player target = Bukkit.getPlayer(targetUUID);

        if (e.isShiftClick()) {
            this.monitor.clearFlags(targetUUID);
            staff.sendMessage(ChatColor.GREEN + "Cleared flags for " + (target != null ? target.getName() : "player"));
            this.openGui(staff, page);
            return;
        }

        if (e.isRightClick()) {
            if (target == null) {
                staff.sendMessage(ChatColor.RED + "Player must be online to ban.");
                return;
            }
            List<AntiCheatMonitor.SusFlag> flagList = this.monitor.getFlags(targetUUID);
            String topFlag = flagList.isEmpty() ? "Cheating" : flagList.get(flagList.size() - 1).reason;
            this.punishments.ban(targetUUID, target.getName(), "Hacked client (" + topFlag + ")", staff.getName(), 604800000L);
            this.monitor.clearFlags(targetUUID);
            staff.closeInventory();
            staff.sendMessage(ChatColor.GREEN + "Banned " + target.getName() + " for 7 days.");
            return;
        }

        // Left-click: teleport to investigate, then drop them from THIS staff
        // member's list until they rack up new flags.
        if (target == null) {
            staff.sendMessage(ChatColor.RED + "That player is offline.");
            return;
        }
        staff.teleport(target.getLocation());
        staff.sendMessage(ChatColor.GREEN + "Teleported to " + target.getName() + ChatColor.GRAY
                + " (VL:" + this.monitor.getVl(targetUUID) + ")");

        int flagCountNow = this.monitor.getFlags(targetUUID).size();
        this.dismissedByViewer.computeIfAbsent(staff.getUniqueId(), k -> new HashMap<>()).put(targetUUID, flagCountNow);

        staff.closeInventory();
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!e.getView().getTitle().equals(TITLE)) {
            return;
        }
        this.viewerPage.remove(e.getPlayer().getUniqueId());
        this.viewerData.remove(e.getPlayer().getUniqueId());
    }
}
