package com.economy.plugin;

import com.economy.plugin.BountyManager;
import com.economy.plugin.EconomyManager;
import com.economy.plugin.EconomyPlugin;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;

public class BountyCommand
implements CommandExecutor,
TabCompleter,
Listener {
    private static final String BOUNTY_TITLE = "Bounties";
    private final EconomyManager economy;
    private final BountyManager bountyManager;

    public BountyCommand(EconomyManager economy, BountyManager bountyManager) {
        this.economy = economy;
        this.bountyManager = bountyManager;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)EconomyPlugin.getInstance());
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player player = (Player)sender;
        if (args.length >= 1 && args[0].equalsIgnoreCase("add")) {
            double amount;
            if (args.length < 3) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Usage: /bounty add <player> <amount>");
                return true;
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer((String)args[1]);
            if (!target.hasPlayedBefore() && !target.isOnline()) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "That player has never joined this server!");
                return true;
            }
            if (target.getUniqueId().equals((Object)player.getUniqueId())) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot put a bounty on yourself!");
                return true;
            }
            try {
                amount = Double.parseDouble((String)args[2]);
            }
            catch (NumberFormatException e) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Invalid amount!");
                return true;
            }
            if (amount <= 0.0) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Amount must be positive!");
                return true;
            }
            if (!this.economy.withdraw(player, amount)) {
                player.sendMessage(String.valueOf((Object)ChatColor.RED) + "You don't have enough money! Balance: " + this.economy.format(this.economy.getBalance(player)));
                return true;
            }
            String targetName = target.getName() != null ? target.getName() : args[1];
            double newTotal = this.bountyManager.addBounty(target.getUniqueId(), targetName, amount);
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\u2620 You placed a " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(amount) + String.valueOf((Object)ChatColor.GREEN) + " bounty on " + String.valueOf((Object)ChatColor.WHITE) + targetName + String.valueOf((Object)ChatColor.GREEN) + "! Total bounty: " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(newTotal));
            Bukkit.broadcastMessage((String)(String.valueOf((Object)ChatColor.GOLD) + "\u2620 " + String.valueOf((Object)ChatColor.YELLOW) + player.getName() + String.valueOf((Object)ChatColor.GOLD) + " placed a " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(amount) + String.valueOf((Object)ChatColor.GOLD) + " bounty on " + String.valueOf((Object)ChatColor.YELLOW) + targetName + String.valueOf((Object)ChatColor.GOLD) + "!"));
            Player onlineTarget = target.getPlayer();
            if (onlineTarget != null) {
                onlineTarget.sendMessage(String.valueOf((Object)ChatColor.RED) + "\u2620 A bounty of " + String.valueOf((Object)ChatColor.YELLOW) + this.economy.format(newTotal) + String.valueOf((Object)ChatColor.RED) + " is now on your head!");
            }
            return true;
        }
        this.openBountyMenu(player);
        return true;
    }

    private void openBountyMenu(Player player) {
        List<BountyManager.Bounty> bounties = this.bountyManager.getAllSortedDescending();
        int size = Math.max((int)9, (int)Math.min((int)54, (int)((bounties.size() / 9 + 1) * 9)));
        Inventory inv = Bukkit.createInventory(null, (int)size, (String)BOUNTY_TITLE);
        for (int i = 0; i < Math.min((int)bounties.size(), (int)(size - 9)); ++i) {
            BountyManager.Bounty bounty = (BountyManager.Bounty)bounties.get(i);
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta)head.getItemMeta();
            OfflinePlayer target = Bukkit.getOfflinePlayer((UUID)bounty.targetUUID);
            meta.setOwningPlayer(target);
            meta.setDisplayName(String.valueOf((Object)ChatColor.YELLOW) + bounty.targetName);
            ArrayList lore = new ArrayList();
            lore.add((Object)(String.valueOf((Object)ChatColor.GRAY) + "Bounty: " + String.valueOf((Object)ChatColor.GOLD) + this.economy.format(bounty.amount)));
            lore.add((Object)"");
            lore.add((Object)(String.valueOf((Object)ChatColor.GREEN) + "Kill this player to claim it!"));
            meta.setLore((List)lore);
            head.setItemMeta((ItemMeta)meta);
            inv.setItem(i, head);
        }
        if (bounties.isEmpty()) {
            ItemStack none = new ItemStack(Material.PAPER);
            ItemMeta nm = none.getItemMeta();
            nm.setDisplayName(String.valueOf((Object)ChatColor.GRAY) + "No active bounties");
            ArrayList nl = new ArrayList();
            nl.add((Object)(String.valueOf((Object)ChatColor.YELLOW) + "Use /bounty add <player> <amount>"));
            nm.setLore((List)nl);
            none.setItemMeta(nm);
            inv.setItem(size / 2, none);
        }
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fm = filler.getItemMeta();
        fm.setDisplayName(" ");
        filler.setItemMeta(fm);
        for (int i = size - 9; i < size; ++i) {
            inv.setItem(i, filler);
        }
        ItemStack info = new ItemStack(Material.PAPER);
        ItemMeta im = info.getItemMeta();
        im.setDisplayName(String.valueOf((Object)ChatColor.GOLD) + bounties.size() + " active bounties");
        ArrayList il = new ArrayList();
        il.add((Object)(String.valueOf((Object)ChatColor.YELLOW) + "/bounty add <player> <amount>"));
        im.setLore((List)il);
        info.setItemMeta(im);
        inv.setItem(size - 5, info);
        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta cm = close.getItemMeta();
        cm.setDisplayName(String.valueOf((Object)ChatColor.RED) + "X Close");
        close.setItemMeta(cm);
        inv.setItem(size - 1, close);
        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        if (!event.getView().getTitle().equals((Object)BOUNTY_TITLE)) {
            return;
        }
        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType() != Material.BARRIER) {
            return;
        }
        event.getWhoClicked().closeInventory();
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            ArrayList options = new ArrayList();
            options.add((Object)"add");
            for (Player p : Bukkit.getOnlinePlayers()) {
                options.add((Object)p.getName());
            }
            return this.filterStartsWith((List<String>)options, args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("add")) {
            ArrayList names = new ArrayList();
            for (Player p : Bukkit.getOnlinePlayers()) {
                names.add((Object)p.getName());
            }
            return this.filterStartsWith((List<String>)names, args[1]);
        }
        return Collections.emptyList();
    }

    private List<String> filterStartsWith(List<String> options, String prefix) {
        ArrayList result = new ArrayList();
        for (String o : options) {
            if (!o.toLowerCase().startsWith(prefix.toLowerCase())) continue;
            result.add((Object)o);
        }
        return result;
    }
}
