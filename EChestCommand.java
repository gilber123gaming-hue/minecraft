package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.EnderChestManager;
import com.economy.plugin.RankManager;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;

public class EChestCommand
implements CommandExecutor,
TabCompleter,
Listener {
    private final RankManager rankManager;
    private final EnderChestManager chestManager;
    private final Map<UUID, UUID> openChests = new HashMap();

    public EChestCommand(RankManager rankManager, EnderChestManager chestManager) {
        this.rankManager = rankManager;
        this.chestManager = chestManager;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    private boolean isStaff(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return false;
        }
        UUID uuid = ((Player)sender).getUniqueId();
        RankManager.Rank rank = this.rankManager.getRank(uuid);
        return rank == RankManager.Rank.OWNER || rank == RankManager.Rank.CO_OWNER || rank == RankManager.Rank.SR_MOD || rank == RankManager.Rank.MOD;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!this.isStaff(sender)) {
            return Collections.emptyList();
        }
        return null;
    }

    @EventHandler
    public void onEnderChestOpen(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (e.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (e.getClickedBlock() == null) {
            return;
        }
        if (e.getClickedBlock().getType() != Material.ENDER_CHEST) {
            return;
        }
        e.setCancelled(true);
        Player player = e.getPlayer();
        this.openCustomChest(player);
    }

    private void openCustomChest(Player player) {
        Inventory inv = this.chestManager.loadChest(player);
        this.openChests.put((Object)player.getUniqueId(), (Object)player.getUniqueId());
        player.openInventory(inv);
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        if (args.length == 0) {
            this.openCustomChest(player);
            return true;
        }
        if (!this.isStaff(sender)) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Unknown command.");
            return true;
        }
        Player target = Bukkit.getPlayer((String)args[0]);
        if (target == null) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found or not online: " + args[0]);
            return true;
        }
        if (target.equals((Object)player)) {
            this.openCustomChest(player);
            return true;
        }
        Inventory view = this.chestManager.loadChestView(target);
        player.openInventory(view);
        player.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Viewing " + target.getName() + "'s ender chest (read-only).");
        return true;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getPlayer() instanceof Player)) {
            return;
        }
        Player player = (Player)e.getPlayer();
        UUID viewerUUID = player.getUniqueId();
        if (!this.openChests.containsKey((Object)viewerUUID)) {
            return;
        }
        UUID ownerUUID = (UUID)this.openChests.remove((Object)viewerUUID);
        if (ownerUUID.equals((Object)viewerUUID)) {
            this.chestManager.saveChest(ownerUUID, e.getInventory());
        }
    }
}
