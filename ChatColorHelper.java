package com.economy.plugin;

import org.bukkit.ChatColor;

public class ChatColorHelper {
    public static String colored(String s) {
        return ChatColor.translateAlternateColorCodes((char)'&', (String)s);
    }
}
