package com.economy.plugin;

import com.economy.plugin.RankManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatListener
implements Listener {
    private final RankManager rankManager;

    public ChatListener(RankManager rankManager) {
        this.rankManager = rankManager;
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String prefix = this.rankManager.getPrefix(player.getUniqueId());
        String name = prefix.isEmpty() ? String.valueOf((Object)ChatColor.WHITE) + player.getName() : prefix + " " + String.valueOf((Object)ChatColor.WHITE) + player.getName();
        event.setFormat(name + String.valueOf((Object)ChatColor.GRAY) + ": " + String.valueOf((Object)ChatColor.WHITE) + "%2$s");
    }
}
