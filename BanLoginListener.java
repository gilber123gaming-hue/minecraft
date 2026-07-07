package com.economy.plugin;

import com.economy.plugin.PunishmentManager;
import java.util.UUID;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

public class BanLoginListener
implements Listener {
    private final PunishmentManager punishments;

    public BanLoginListener(PunishmentManager punishments) {
        this.punishments = punishments;
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onPreLogin(AsyncPlayerPreLoginEvent e) {
        UUID uuid = e.getUniqueId();
        PunishmentManager.Ban ban = this.punishments.getBan(uuid);
        if (ban != null) {
            e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED, this.punishments.formatBanMessage(ban));
        }
    }
}
