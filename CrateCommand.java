package com.economy.plugin;

import com.economy.plugin.CrateType;
import com.economy.plugin.KeyManager;
import com.economy.plugin.RankManager;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CrateCommand
implements CommandExecutor {
    private final KeyManager keyManager;
    private final RankManager rankManager;

    public CrateCommand(KeyManager keyManager, RankManager rankManager) {
        this.keyManager = keyManager;
        this.rankManager = rankManager;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = command.getName().toLowerCase();
        if (name.equals((Object)"keygive")) {
            return this.handleKeyGive(sender, args);
        }
        if (name.equals((Object)"keyall")) {
            return this.handleKeyAll(sender, args);
        }
        return true;
    }

    private boolean isOwnerOrCoOwner(CommandSender sender) {
        if (!(sender instanceof Player)) {
            return true;
        }
        UUID uuid = ((Player)sender).getUniqueId();
        RankManager.Rank rank = this.rankManager.getRank(uuid);
        return rank == RankManager.Rank.OWNER || rank == RankManager.Rank.CO_OWNER;
    }

    private boolean handleKeyGive(CommandSender sender, String[] args) {
        int amount;
        if (!this.isOwnerOrCoOwner(sender)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "No permission.");
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /keygive <player> <common|turbo|amethyst> <amount>");
            return true;
        }
        Player target = Bukkit.getPlayer((String)args[0]);
        if (target == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Player not found: " + args[0]);
            return true;
        }
        CrateType type = CrateCommand.parseCrateType(args[1]);
        if (type == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Unknown crate type. Use: common, turbo, amethyst");
            return true;
        }
        try {
            amount = Integer.parseInt((String)args[2]);
        }
        catch (NumberFormatException e) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Invalid amount!");
            return true;
        }
        this.keyManager.addKeys(target.getUniqueId(), type, amount);
        sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Gave " + amount + "x " + String.valueOf((Object)type.color) + type.displayName + " Key" + String.valueOf((Object)ChatColor.GREEN) + " to " + target.getName());
        target.sendMessage(String.valueOf((Object)type.color) + "\u2726 You received " + amount + "x " + type.displayName + " Key!");
        return true;
    }

    private boolean handleKeyAll(CommandSender sender, String[] args) {
        int amount;
        if (!this.isOwnerOrCoOwner(sender)) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "No permission.");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(String.valueOf((Object)ChatColor.YELLOW) + "Usage: /keyall <common|turbo|amethyst> <amount>");
            return true;
        }
        CrateType type = CrateCommand.parseCrateType(args[0]);
        if (type == null) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Unknown crate type. Use: common, turbo, amethyst");
            return true;
        }
        try {
            amount = Integer.parseInt((String)args[1]);
        }
        catch (NumberFormatException e) {
            sender.sendMessage(String.valueOf((Object)ChatColor.RED) + "Invalid amount!");
            return true;
        }
        for (Player p : Bukkit.getOnlinePlayers()) {
            this.keyManager.addKeys(p.getUniqueId(), type, amount);
            p.sendMessage(String.valueOf((Object)type.color) + "\u2726 You received " + amount + "x " + type.displayName + " Key" + String.valueOf((Object)type.color) + " from an admin!");
        }
        sender.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "Gave " + amount + "x " + String.valueOf((Object)type.color) + type.displayName + " Key" + String.valueOf((Object)ChatColor.GREEN) + " to all " + Bukkit.getOnlinePlayers().size() + " online players.");
        return true;
    }

    /*
     * Exception decompiling
     */
    public static CrateType parseCrateType(String input) {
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
