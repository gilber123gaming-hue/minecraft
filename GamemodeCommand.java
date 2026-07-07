package com.economy.plugin;

import com.economy.plugin.RankManager;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class GamemodeCommand
implements CommandExecutor,
TabCompleter {
    private final RankManager rankManager;

    public GamemodeCommand(RankManager rankManager) {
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
        return null;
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
}
