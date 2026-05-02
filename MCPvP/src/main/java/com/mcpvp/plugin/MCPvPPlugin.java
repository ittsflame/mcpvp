package com.mcpvp.plugin;

import com.mcpvp.plugin.commands.MCPvPCommand;
import com.mcpvp.plugin.commands.SpectateCommand;
import com.mcpvp.plugin.commands.StatsCommand;
import com.mcpvp.plugin.commands.LeaderboardCommand;
import com.mcpvp.plugin.listeners.*;
import com.mcpvp.plugin.managers.*;
import org.bukkit.plugin.java.JavaPlugin;

public class MCPvPPlugin extends JavaPlugin {

    private static MCPvPPlugin instance;

    private WorldManager worldManager;
    private QueueManager queueManager;
    private DuelManager duelManager;
    private StatsManager statsManager;
    private ScoreboardManager scoreboardManager;
    private KitManager kitManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // Init managers in order
        this.kitManager = new KitManager(this);
        this.statsManager = new StatsManager(this);
        this.worldManager = new WorldManager(this);
        this.queueManager = new QueueManager(this);
        this.duelManager = new DuelManager(this);
        this.scoreboardManager = new ScoreboardManager(this);

        // Load/create worlds
        worldManager.setupWorlds();

        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerQuitListener(this), this);
        getServer().getPluginManager().registerEvents(new QueueGUIListener(this), this);
        getServer().getPluginManager().registerEvents(new DuelListener(this), this);
        getServer().getPluginManager().registerEvents(new LobbyProtectListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);

        // Register commands
        getCommand("mcpvp").setExecutor(new MCPvPCommand(this));
        getCommand("stats").setExecutor(new StatsCommand(this));
        getCommand("leaderboard").setExecutor(new LeaderboardCommand(this));
        getCommand("spectate").setExecutor(new SpectateCommand(this));

        getLogger().info("MCPvP plugin enabled! Crystal PvP ready.");
    }

    @Override
    public void onDisable() {
        if (queueManager != null) queueManager.clearAllQueues();
        if (duelManager != null) duelManager.endAllDuels();
        if (statsManager != null) statsManager.saveAll();
        getLogger().info("MCPvP plugin disabled.");
    }

    public static MCPvPPlugin getInstance() { return instance; }
    public WorldManager getWorldManager() { return worldManager; }
    public QueueManager getQueueManager() { return queueManager; }
    public DuelManager getDuelManager() { return duelManager; }
    public StatsManager getStatsManager() { return statsManager; }
    public ScoreboardManager getScoreboardManager() { return scoreboardManager; }
    public KitManager getKitManager() { return kitManager; }
}
