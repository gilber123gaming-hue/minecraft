package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import com.economy.plugin.LeaderboardCommand;
import com.economy.plugin.RankManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class LeaderboardPasteCommand
implements CommandExecutor,
TabCompleter {
    private final LeaderboardCommand lb;
    private final RankManager rankManager;
    private final Map<String, List<UUID>> pastedStands = new HashMap();

    public LeaderboardPasteCommand(LeaderboardCommand lb, RankManager rankManager) {
        this.lb = lb;
        this.rankManager = rankManager;
        this.startUpdateLoop();
    }

    private boolean isOwner(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return true;
        }
        return this.rankManager.getRank(((Player)sender).getUniqueId()) == RankManager.Rank.OWNER;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!this.isOwner(sender)) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            ArrayList opts = new ArrayList();
            for (LeaderboardCommand.Category c : LeaderboardCommand.Category.values()) {
                opts.add((Object)c.name().toLowerCase());
            }
            opts.add((Object)"remove");
            return opts;
        }
        return Collections.emptyList();
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!this.isOwner(sender)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Unknown command.");
            return true;
        }
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this.");
            return true;
        }
        Player player = (Player)sender;
        if (args.length == 0) {
            player.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "Usage: /leaderboardpaste <category|remove>");
            player.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Categories: " + String.join((CharSequence)", ", (CharSequence[])((CharSequence[])Arrays.stream((Object[])LeaderboardCommand.Category.values()).map(c -> c.name().toLowerCase()).toArray(String[]::new))));
            return true;
        }
        if (args[0].equalsIgnoreCase("remove")) {
            int removed = 0;
            for (List stands : this.pastedStands.values()) {
                for (UUID uuid : stands) {
                    Entity e = Bukkit.getEntity((UUID)uuid);
                    if (e == null) continue;
                    e.remove();
                    ++removed;
                }
            }
            this.pastedStands.clear();
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Removed " + removed + " leaderboard stands.");
            return true;
        }
        LeaderboardCommand.Category cat = null;
        for (LeaderboardCommand.Category c2 : LeaderboardCommand.Category.values()) {
            if (!c2.name().equalsIgnoreCase(args[0])) continue;
            cat = c2;
            break;
        }
        if (cat == null) {
            player.sendMessage(String.valueOf((Object)ChatColor.RED) + "Unknown category: " + args[0]);
            return true;
        }
        this.spawnStands(player.getLocation(), cat);
        player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Pasted " + cat.display + " leaderboard at your location.");
        player.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "It will update every minute automatically.");
        return true;
    }

    private void spawnStands(Location base, LeaderboardCommand.Category cat) {
        List old = (List)this.pastedStands.getOrDefault((Object)cat.name(), (Object)new ArrayList());
        for (UUID uuid : old) {
            Entity e = Bukkit.getEntity((UUID)uuid);
            if (e == null) continue;
            e.remove();
        }
        List<String> lines = this.lb.getLeaderboardText(cat);
        ArrayList newStands = new ArrayList();
        for (int i = 0; i < lines.size(); ++i) {
            Location loc = base.clone().add(0.0, (double)(lines.size() - i) * 0.3, 0.0);
            ArmorStand stand = (ArmorStand)base.getWorld().spawnEntity(loc, EntityType.ARMOR_STAND);
            stand.setVisible(false);
            stand.setGravity(false);
            stand.setCustomNameVisible(true);
            stand.setCustomName(ChatColor.translateAlternateColorCodes((char)'&', (String)((String)lines.get(i))));
            stand.setSmall(true);
            stand.setInvulnerable(true);
            stand.setCollidable(false);
            newStands.add((Object)stand.getUniqueId());
        }
        this.pastedStands.put((Object)cat.name(), (Object)newStands);
    }

    private void startUpdateLoop() {
        Bukkit.getScheduler().runTaskTimer((Plugin)EconomyPlugin.getInstance(), () -> {
            for (Map.Entry entry : this.pastedStands.entrySet()) {
                LeaderboardCommand.Category cat = null;
                for (LeaderboardCommand.Category c : LeaderboardCommand.Category.values()) {
                    if (!c.name().equals(entry.getKey())) continue;
                    cat = c;
                    break;
                }
                if (cat == null) continue;
                List<String> lines = this.lb.getLeaderboardText(cat);
                List stands = (List)entry.getValue();
                for (int i = 0; i < Math.min((int)lines.size(), (int)stands.size()); ++i) {
                    Entity e = Bukkit.getEntity((UUID)((UUID)stands.get(i)));
                    if (!(e instanceof ArmorStand)) continue;
                    ((ArmorStand)e).setCustomName(ChatColor.translateAlternateColorCodes((char)'&', (String)((String)lines.get(i))));
                }
            }
        }, 1200L, 1200L);
    }
}
