package com.economy.plugin;

import com.economy.plugin.AFKCommand;
import com.economy.plugin.AntiCheatMonitor;
import com.economy.plugin.AuctionHouse;
import com.economy.plugin.BalTopCommand;
import com.economy.plugin.BalanceCommand;
import com.economy.plugin.BanCommand;
import com.economy.plugin.BanLoginListener;
import com.economy.plugin.BountyCommand;
import com.economy.plugin.BountyManager;
import com.economy.plugin.ChatListener;
import com.economy.plugin.CombatManager;
import com.economy.plugin.CrateCommand;
import com.economy.plugin.CrateListener;
import com.economy.plugin.CrateManager;
import com.economy.plugin.EChestCommand;
import com.economy.plugin.EconomyManager;
import com.economy.plugin.EnderChestManager;
import com.economy.plugin.GamemodeCommand;
import com.economy.plugin.HomesCommand;
import com.economy.plugin.InvViewCommand;
import com.economy.plugin.ItemPriceManager;
import com.economy.plugin.KeyManager;
import com.economy.plugin.LeaderboardCommand;
import com.economy.plugin.LeaderboardPasteCommand;
import com.economy.plugin.PayCommand;
import com.economy.plugin.PlayerSettings;
import com.economy.plugin.PresetBanCommand;
import com.economy.plugin.PunishmentManager;
import com.economy.plugin.RTPCommand;
import com.economy.plugin.RankCommand;
import com.economy.plugin.RankInfoCommand;
import com.economy.plugin.RankManager;
import com.economy.plugin.ScoreboardManager;
import com.economy.plugin.SellCommand;
import com.economy.plugin.SettingsCommand;
import com.economy.plugin.ShardGiveCommand;
import com.economy.plugin.ShardShopCommand;
import com.economy.plugin.ShardTakeCommand;
import com.economy.plugin.ShopCommand;
import com.economy.plugin.SkyTextCommand;
import com.economy.plugin.SpawnCommand;
import com.economy.plugin.SpawnEditCommand;
import com.economy.plugin.SpawnProtectionListener;
import com.economy.plugin.SpawnProtectionManager;
import com.economy.plugin.SpawnStashCommand;
import com.economy.plugin.SpawnerListener;
import com.economy.plugin.SpawnerManager;
import com.economy.plugin.StatsCommand;
import com.economy.plugin.SusCommand;
import com.economy.plugin.TPACommand;
import com.economy.plugin.TakeCommand;
import com.economy.plugin.VisualEffectsManager;
import com.economy.plugin.WagerCommand;
import com.economy.plugin.WagerManager;
import com.economy.plugin.WipeCommand;
import com.economy.plugin.WorthCommand;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class EconomyPlugin
extends JavaPlugin
implements Listener {
    private static EconomyPlugin instance;
    private EconomyManager economyManager;
    private ItemPriceManager priceManager;
    private ScoreboardManager scoreboardManager;
    private HomesCommand homesCommand;
    private AFKCommand afkCommand;
    private RankManager rankManager;
    private EnderChestManager enderChestManager;
    private SpawnerManager spawnerManager;
    private KeyManager keyManager;
    private CrateManager crateManager;
    private CrateListener crateListener;
    private CombatManager combatManager;
    private BountyManager bountyManager;
    private WagerManager wagerManager;
    private PunishmentManager punishmentManager;
    private AntiCheatMonitor antiCheatMonitor;
    private PlayerSettings playerSettings;
    private SpawnProtectionManager spawnProtectionManager;

    public void onEnable() {
        instance = this;
        if (!this.getDataFolder().exists()) {
            this.getDataFolder().mkdirs();
        }
        this.economyManager = new EconomyManager(this);
        this.playerSettings = new PlayerSettings();
        this.getServer().getPluginManager().registerEvents((Listener)new VisualEffectsManager(this.playerSettings), (Plugin)this);
        this.priceManager = new ItemPriceManager();
        this.rankManager = new RankManager();
        this.enderChestManager = new EnderChestManager();
        this.spawnerManager = new SpawnerManager();
        this.keyManager = new KeyManager();
        this.punishmentManager = new PunishmentManager();
        this.bountyManager = new BountyManager();
        this.wagerManager = new WagerManager(this.economyManager);
        this.getServer().getPluginManager().registerEvents((Listener)this.wagerManager, (Plugin)this);
        this.antiCheatMonitor = new AntiCheatMonitor(this.rankManager);
        this.getServer().getPluginManager().registerEvents((Listener)this.antiCheatMonitor, (Plugin)this);
        this.spawnProtectionManager = new SpawnProtectionManager();
        this.getServer().getPluginManager().registerEvents((Listener)new SpawnProtectionListener(this.spawnProtectionManager), (Plugin)this);
        this.combatManager = new CombatManager(this.spawnProtectionManager);
        this.getServer().getPluginManager().registerEvents((Listener)this.combatManager, (Plugin)this);
        this.crateManager = new CrateManager(this.keyManager);
        this.crateListener = new CrateListener(this.crateManager, this.economyManager, this.combatManager);
        this.scoreboardManager = new ScoreboardManager(this.economyManager);
        this.homesCommand = new HomesCommand();
        this.afkCommand = new AFKCommand();
        StatsCommand statsCommand = new StatsCommand(this.economyManager);
        BalTopCommand balTopCommand = new BalTopCommand(this.economyManager, statsCommand);
        RankCommand rankCommand = new RankCommand(this.rankManager);
        this.getCommand("balance").setExecutor((CommandExecutor)new BalanceCommand(this.economyManager));
        this.getCommand("sell").setExecutor((CommandExecutor)new SellCommand(this.economyManager, this.priceManager));
        this.getCommand("worth").setExecutor((CommandExecutor)new WorthCommand(this.priceManager));
        this.getCommand("shop").setExecutor((CommandExecutor)new ShopCommand(this.economyManager, this.priceManager));
        this.getCommand("pay").setExecutor((CommandExecutor)new PayCommand(this.economyManager));
        this.getCommand("ah").setExecutor((CommandExecutor)new AuctionHouse(this.economyManager));
        BountyCommand bountyCmd = new BountyCommand(this.economyManager, this.bountyManager);
        this.getCommand("bounty").setExecutor((CommandExecutor)bountyCmd);
        this.getCommand("bounty").setTabCompleter((TabCompleter)bountyCmd);
        WipeCommand wipeCmd = new WipeCommand(this.economyManager, this.scoreboardManager, this.keyManager, this.enderChestManager, this.rankManager);
        this.getCommand("wipe").setExecutor((CommandExecutor)wipeCmd);
        this.getCommand("wipe").setTabCompleter((TabCompleter)wipeCmd);
        SkyTextCommand skyTextCmd = new SkyTextCommand(this.rankManager);
        this.getCommand("textadd").setExecutor((CommandExecutor)skyTextCmd);
        this.getCommand("textremove").setExecutor((CommandExecutor)skyTextCmd);
        WagerCommand wagerCmd = new WagerCommand(this.economyManager, this.wagerManager);
        this.getCommand("wager").setExecutor((CommandExecutor)wagerCmd);
        this.getCommand("wager").setTabCompleter((TabCompleter)wagerCmd);
        this.getCommand("wageraccept").setExecutor((CommandExecutor)wagerCmd);
        this.getCommand("wagerdeny").setExecutor((CommandExecutor)wagerCmd);
        TakeCommand takeCmd = new TakeCommand(this.economyManager, this.rankManager);
        this.getCommand("take").setExecutor((CommandExecutor)takeCmd);
        this.getCommand("take").setTabCompleter((TabCompleter)takeCmd);
        EChestCommand echestCmd = new EChestCommand(this.rankManager, this.enderChestManager);
        this.getCommand("echest").setExecutor((CommandExecutor)echestCmd);
        this.getCommand("echest").setTabCompleter((TabCompleter)echestCmd);
        InvViewCommand invCmd = new InvViewCommand(this.rankManager);
        this.getCommand("inventory").setExecutor((CommandExecutor)invCmd);
        this.getCommand("inventory").setTabCompleter((TabCompleter)invCmd);
        this.getCommand("shardshop").setExecutor((CommandExecutor)new ShardShopCommand(this.economyManager, this.spawnerManager));
        ShardGiveCommand shardGiveCmd = new ShardGiveCommand(this.economyManager, this.rankManager);
        this.getCommand("shardgive").setExecutor((CommandExecutor)shardGiveCmd);
        this.getCommand("shardgive").setTabCompleter((TabCompleter)shardGiveCmd);
        ShardTakeCommand shardTakeCmd = new ShardTakeCommand(this.economyManager, this.rankManager);
        this.getCommand("shardtake").setExecutor((CommandExecutor)shardTakeCmd);
        this.getCommand("shardtake").setTabCompleter((TabCompleter)shardTakeCmd);
        CrateCommand crateCommand = new CrateCommand(this.keyManager, this.rankManager);
        this.getCommand("keygive").setExecutor((CommandExecutor)crateCommand);
        this.getCommand("keyall").setExecutor((CommandExecutor)crateCommand);
        BanCommand banCmd = new BanCommand(this.punishmentManager, this.rankManager);
        this.getCommand("ban").setExecutor((CommandExecutor)banCmd);
        this.getCommand("ban").setTabCompleter((TabCompleter)banCmd);
        this.getCommand("unban").setExecutor((CommandExecutor)banCmd);
        this.getCommand("unban").setTabCompleter((TabCompleter)banCmd);
        this.getCommand("banlist").setExecutor((CommandExecutor)banCmd);
        this.getCommand("checkban").setExecutor((CommandExecutor)banCmd);
        PresetBanCommand presetBan = new PresetBanCommand(this.punishmentManager, this.rankManager);
        this.getCommand("banpreset").setExecutor((CommandExecutor)presetBan);
        this.getCommand("banpreset").setTabCompleter((TabCompleter)presetBan);
        SusCommand susCmd = new SusCommand(this.rankManager, this.antiCheatMonitor, this.punishmentManager);
        this.getCommand("sus").setExecutor((CommandExecutor)susCmd);
        this.getCommand("sus").setTabCompleter((TabCompleter)susCmd);
        GamemodeCommand gmCmd = new GamemodeCommand(this.rankManager);
        this.getCommand("gms").setExecutor((CommandExecutor)gmCmd);
        this.getCommand("gmc").setExecutor((CommandExecutor)gmCmd);
        this.getCommand("gmsp").setExecutor((CommandExecutor)gmCmd);
        this.getCommand("gma").setExecutor((CommandExecutor)gmCmd);
        this.getCommand("gmsi").setExecutor((CommandExecutor)gmCmd);
        SettingsCommand settingsCmd = new SettingsCommand(this.playerSettings);
        this.getCommand("settings").setExecutor((CommandExecutor)settingsCmd);
        RankInfoCommand rankInfoCmd = new RankInfoCommand();
        this.getCommand("media").setExecutor((CommandExecutor)rankInfoCmd);
        this.getCommand("turbo_plus").setExecutor((CommandExecutor)rankInfoCmd);
        this.getServer().getPluginManager().registerEvents((Listener)new BanLoginListener(this.punishmentManager), (Plugin)this);
        SpawnStashCommand spawnStash = new SpawnStashCommand(this.rankManager);
        this.getCommand("spawnstash").setExecutor((CommandExecutor)spawnStash);
        this.getCommand("spawnstash").setTabCompleter((TabCompleter)spawnStash);
        SpawnEditCommand spawnEditCmd = new SpawnEditCommand(this.spawnProtectionManager);
        this.getCommand("spawnedit").setExecutor((CommandExecutor)spawnEditCmd);
        this.getCommand("spawnscan").setExecutor((CommandExecutor)spawnEditCmd);
        this.getCommand("crate").setExecutor((sender, cmd, label, args) -> {
            if (!(sender instanceof Player)) {
                return true;
            }
            this.crateManager.openHub((Player)sender);
            return true;
        });
        this.getServer().getPluginManager().registerEvents((Listener)new SpawnerListener(this.spawnerManager, this.economyManager), (Plugin)this);
        this.getCommand("spawn").setExecutor((CommandExecutor)new SpawnCommand());
        this.getCommand("rtp").setExecutor((CommandExecutor)new RTPCommand());
        this.getCommand("home").setExecutor((CommandExecutor)this.homesCommand);
        this.getCommand("sethome").setExecutor((CommandExecutor)this.homesCommand);
        this.getCommand("delhome").setExecutor((CommandExecutor)this.homesCommand);
        this.getCommand("homes").setExecutor((CommandExecutor)this.homesCommand);
        this.getCommand("baltop").setExecutor((CommandExecutor)balTopCommand);
        LeaderboardCommand lbCmd = new LeaderboardCommand(this.economyManager, this.scoreboardManager);
        this.getCommand("leaderboard").setExecutor((CommandExecutor)lbCmd);
        LeaderboardPasteCommand lbPaste = new LeaderboardPasteCommand(lbCmd, this.rankManager);
        this.getCommand("leaderboardpaste").setExecutor((CommandExecutor)lbPaste);
        this.getCommand("leaderboardpaste").setTabCompleter((TabCompleter)lbPaste);
        this.getCommand("afk").setExecutor((CommandExecutor)this.afkCommand);
        this.getCommand("afk-end").setExecutor((CommandExecutor)this.afkCommand);
        this.getCommand("stats").setExecutor((CommandExecutor)statsCommand);
        this.getCommand("rank-give").setExecutor((CommandExecutor)rankCommand);
        this.getCommand("rank-remove").setExecutor((CommandExecutor)rankCommand);
        TPACommand tpaCommand = new TPACommand();
        this.getCommand("tpa").setExecutor((CommandExecutor)tpaCommand);
        this.getCommand("tpahere").setExecutor((CommandExecutor)tpaCommand);
        this.getCommand("tpaccept").setExecutor((CommandExecutor)tpaCommand);
        this.getCommand("tpdeny").setExecutor((CommandExecutor)tpaCommand);
        this.getServer().getPluginManager().registerEvents((Listener)this.crateListener, (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)this, (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new ChatListener(this.rankManager), (Plugin)this);
        this.getLogger().info("EconomyPlugin enabled!");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        this.scoreboardManager.onJoin(player);
        String joinMsg = e.getJoinMessage();
        if (joinMsg != null) {
            e.setJoinMessage(null);
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!this.playerSettings.get(p.getUniqueId(), PlayerSettings.Setting.JOIN_MESSAGES)) continue;
                p.sendMessage(joinMsg);
            }
        }
        if (!player.hasPlayedBefore()) {
            Bukkit.getScheduler().runTask((Plugin)this, () -> SpawnCommand.tpToSpawn(player));
        }
        this.rankManager.applyOnJoin(player);
        this.homesCommand.setTurboPlus(player.getUniqueId(), this.rankManager.hasTurboPlus(player.getUniqueId()));
        this.scoreboardManager.updateScoreboard(player);
        double pending = this.economyManager.getPendingPayment(player.getUniqueId());
        if (pending > 0.0) {
            this.economyManager.addBalanceByUUID(player.getUniqueId(), pending);
            this.economyManager.clearPendingPayment(player.getUniqueId());
            player.sendMessage(String.valueOf((Object)ChatColor.GREEN) + "\ud83d\udcb0 You received " + String.valueOf((Object)ChatColor.YELLOW) + this.economyManager.format(pending) + String.valueOf((Object)ChatColor.GREEN) + " in payments while you were offline!" + String.valueOf((Object)ChatColor.GREEN) + " | Balance: " + String.valueOf((Object)ChatColor.YELLOW) + this.economyManager.format(this.economyManager.getBalance(player)));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        this.scoreboardManager.onQuit(e.getPlayer());
        this.afkCommand.removeAFK(e.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player dead = e.getEntity();
        this.scoreboardManager.addDeath(dead);
        if (dead.getKiller() != null) {
            this.scoreboardManager.addKill(dead.getKiller());
            double bounty = this.bountyManager.claimBounty(dead.getUniqueId());
            if (bounty > 0.0) {
                Player killer = dead.getKiller();
                this.economyManager.addBalance(killer, bounty);
                killer.sendMessage(String.valueOf((Object)ChatColor.GOLD) + "\u2620 You claimed a bounty of " + String.valueOf((Object)ChatColor.YELLOW) + this.economyManager.format(bounty) + String.valueOf((Object)ChatColor.GOLD) + " for killing " + dead.getName() + "!");
                Bukkit.broadcastMessage((String)(String.valueOf((Object)ChatColor.GOLD) + "\u2620 " + killer.getName() + " claimed a " + String.valueOf((Object)ChatColor.YELLOW) + this.economyManager.format(bounty) + String.valueOf((Object)ChatColor.GOLD) + " bounty on " + dead.getName() + "!"));
                this.scoreboardManager.updateScoreboard(killer);
            }
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        World world = (World)Bukkit.getWorlds().get(0);
        Location spawn = new Location(world, 12.5, 65.0, -240.5, -90.0f, 0.0f);
        e.setRespawnLocation(spawn);
    }

    public void onDisable() {
        if (this.economyManager != null) {
            this.economyManager.saveAll();
        }
        if (this.rankManager != null) {
            this.rankManager.saveRanks();
        }
        if (this.keyManager != null) {
            this.keyManager.save();
        }
        if (this.playerSettings != null) {
            this.playerSettings.save();
        }
        if (this.punishmentManager != null) {
            this.punishmentManager.save();
        }
        if (this.scoreboardManager != null) {
            this.scoreboardManager.saveAll();
        }
        this.getLogger().info("EconomyPlugin disabled!");
    }

    public static EconomyPlugin getInstance() {
        return instance;
    }

    public EconomyManager getEconomyManager() {
        return this.economyManager;
    }

    public ItemPriceManager getPriceManager() {
        return this.priceManager;
    }

    public ScoreboardManager getScoreboardManager() {
        return this.scoreboardManager;
    }

    public HomesCommand getHomesCommand() {
        return this.homesCommand;
    }

    public AFKCommand getAFKCommand() {
        return this.afkCommand;
    }

    public RankManager getRankManager() {
        return this.rankManager;
    }

    public KeyManager getKeyManager() {
        return this.keyManager;
    }

    public CrateManager getCrateManager() {
        return this.crateManager;
    }

    public CrateListener getCrateListener() {
        return this.crateListener;
    }

    public PunishmentManager getPunishmentManager() {
        return this.punishmentManager;
    }

    public AntiCheatMonitor getAntiCheatMonitor() {
        return this.antiCheatMonitor;
    }

    public PlayerSettings getPlayerSettings() {
        return this.playerSettings;
    }

    public SpawnProtectionManager getSpawnProtectionManager() {
        return this.spawnProtectionManager;
    }

    public CombatManager getCombatManager() {
        return this.combatManager;
    }

    public BountyManager getBountyManager() {
        return this.bountyManager;
    }

    public WagerManager getWagerManager() {
        return this.wagerManager;
    }
}
