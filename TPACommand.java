package com.economy.plugin;

import com.economy.plugin.EconomyPlugin;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public class TPACommand
implements CommandExecutor {
    private final Map<UUID, UUID> pendingRequests = new HashMap();
    private final Map<UUID, BukkitTask> expireTasks = new HashMap();
    private final Map<UUID, BukkitTask> countdownTasks = new HashMap();
    private final Map<UUID, Boolean> requestType = new HashMap();

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Only players can use this command.");
            return true;
        }
        Player from = (Player)sender;
        if ((label.equalsIgnoreCase("tpa") || label.equalsIgnoreCase("tpahere") || label.equalsIgnoreCase("tpaccept")) && EconomyPlugin.getInstance().getCombatManager().isInCombat(from)) {
            from.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot use that while in combat!");
            return true;
        }
        if ((label.equalsIgnoreCase("tpa") || label.equalsIgnoreCase("tpahere") || label.equalsIgnoreCase("tpaccept")) && EconomyPlugin.getInstance().getWagerManager().isInDuel(from)) {
            from.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot use that while in a duel!");
            return true;
        }
        if (label.equalsIgnoreCase("tpaccept")) {
            this.handleAccept(from);
            return true;
        }
        if (label.equalsIgnoreCase("tpdeny")) {
            this.handleDeny(from);
            return true;
        }
        if (args.length == 0) {
            from.sendMessage(String.valueOf((Object)ChatColor.RED) + "Usage: /" + label + " <player>");
            return true;
        }
        Player target = Bukkit.getPlayer((String)args[0]);
        if (target == null || !target.isOnline()) {
            from.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found: " + args[0]);
            return true;
        }
        if (target.equals((Object)from)) {
            from.sendMessage(String.valueOf((Object)ChatColor.RED) + "You cannot send a TPA to yourself!");
            return true;
        }
        boolean isTPA = label.equalsIgnoreCase("tpa");
        this.cancelRequest(from.getUniqueId());
        this.pendingRequests.put((Object)from.getUniqueId(), (Object)target.getUniqueId());
        this.requestType.put((Object)from.getUniqueId(), (Object)isTPA);
        BukkitTask expireTask = Bukkit.getScheduler().runTaskLater((Plugin)EconomyPlugin.getInstance(), () -> {
            if (this.pendingRequests.containsKey((Object)from.getUniqueId())) {
                this.pendingRequests.remove((Object)from.getUniqueId());
                this.requestType.remove((Object)from.getUniqueId());
                this.expireTasks.remove((Object)from.getUniqueId());
                from.sendMessage(String.valueOf((Object)ChatColor.RED) + "Your TPA request to " + target.getName() + " expired.");
                if (target.isOnline()) {
                    target.sendMessage(String.valueOf((Object)ChatColor.RED) + "TPA request from " + from.getName() + " expired.");
                }
            }
        }, 600L);
        this.expireTasks.put((Object)from.getUniqueId(), (Object)expireTask);
        from.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Sent teleport request to " + String.valueOf((Object)ChatColor.WHITE) + target.getName());
        from.sendMessage(String.valueOf((Object)ChatColor.GRAY) + "Waiting for them to accept...");
        target.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
        if (isTPA) {
            target.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + from.getName() + " wants to teleport to you!");
        } else {
            target.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + from.getName() + " wants you to teleport to them!");
        }
        target.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Type /tpaccept to accept");
        target.sendMessage(String.valueOf((Object)ChatColor.RED) + "Type /tpdeny to deny");
        target.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
        return true;
    }

    private void handleAccept(Player target) {
        UUID requesterUUID = null;
        for (Map.Entry entry : this.pendingRequests.entrySet()) {
            if (!((UUID)entry.getValue()).equals((Object)target.getUniqueId())) continue;
            requesterUUID = (UUID)entry.getKey();
            break;
        }
        if (requesterUUID == null) {
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + "You have no pending TPA requests!");
            return;
        }
        Player requester = Bukkit.getPlayer(requesterUUID);
        if (requester == null || !requester.isOnline()) {
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + "That player is no longer online!");
            this.cancelRequest(requesterUUID);
            return;
        }
        boolean isTPA = (Boolean)this.requestType.getOrDefault((Object)requesterUUID, (Object)true);
        this.cancelRequest(requesterUUID);
        Player teleporting = isTPA ? requester : target;
        Player destination = isTPA ? target : requester;
        target.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Request accepted! Teleporting in 5 seconds...");
        requester.sendMessage(String.valueOf((Object)ChatColor.GREEN) + target.getName() + " accepted! Teleporting in 5 seconds...");
        this.startCountdown(teleporting, destination);
    }

    private void handleDeny(Player target) {
        UUID requesterUUID = null;
        for (Map.Entry entry : this.pendingRequests.entrySet()) {
            if (!((UUID)entry.getValue()).equals((Object)target.getUniqueId())) continue;
            requesterUUID = (UUID)entry.getKey();
            break;
        }
        if (requesterUUID == null) {
            target.sendMessage(String.valueOf((Object)ChatColor.RED) + "You have no pending TPA requests!");
            return;
        }
        Player requester = Bukkit.getPlayer(requesterUUID);
        this.cancelRequest(requesterUUID);
        target.sendMessage(String.valueOf((Object)ChatColor.RED) + "Request denied.");
        if (requester != null && requester.isOnline()) {
            requester.sendMessage(String.valueOf((Object)ChatColor.RED) + target.getName() + " denied your TPA request.");
        }
    }

    private void startCountdown(Player teleporting, Player destination) {
        if (this.countdownTasks.containsKey((Object)teleporting.getUniqueId())) {
            ((BukkitTask)this.countdownTasks.get((Object)teleporting.getUniqueId())).cancel();
        }
        int[] countdown = new int[]{5};
        BukkitTask task = Bukkit.getScheduler().runTaskTimer((Plugin)EconomyPlugin.getInstance(), () -> {
            if (!teleporting.isOnline() || !destination.isOnline()) {
                this.countdownTasks.remove((Object)teleporting.getUniqueId());
                if (teleporting.isOnline()) {
                    teleporting.sendMessage(String.valueOf((Object)ChatColor.RED) + "Teleport cancelled - player went offline.");
                }
                return;
            }
            countdown[0] = countdown[0] - 1;
            if (countdown[0] > 0) {
                teleporting.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Teleporting in " + String.valueOf((Object)ChatColor.GOLD) + countdown[0] + String.valueOf((Object)ChatColor.YELLOW) + "...");
            } else {
                ((BukkitTask)this.countdownTasks.get((Object)teleporting.getUniqueId())).cancel();
                this.countdownTasks.remove((Object)teleporting.getUniqueId());
                teleporting.teleport(destination.getLocation());
                teleporting.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Teleported to " + destination.getName() + "!");
                destination.sendMessage(String.valueOf((Object)ChatColor.GREEN) + teleporting.getName() + " teleported to you!");
            }
        }, 20L, 20L);
        this.countdownTasks.put((Object)teleporting.getUniqueId(), (Object)task);
    }

    private void cancelRequest(UUID requesterUUID) {
        this.pendingRequests.remove((Object)requesterUUID);
        this.requestType.remove((Object)requesterUUID);
        if (this.expireTasks.containsKey((Object)requesterUUID)) {
            ((BukkitTask)this.expireTasks.get((Object)requesterUUID)).cancel();
            this.expireTasks.remove((Object)requesterUUID);
        }
    }
}
