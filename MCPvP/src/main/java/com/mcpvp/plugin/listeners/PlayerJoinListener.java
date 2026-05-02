package com.mcpvp.plugin.listeners;

import com.mcpvp.plugin.MCPvPPlugin;
import org.bukkit.GameMode;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final MCPvPPlugin plugin;

    public PlayerJoinListener(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();

        // Init stats
        plugin.getStatsManager().getStats(player);

        // Teleport to lobby spawn
        player.teleport(plugin.getWorldManager().getLobbySpawn());
        player.setGameMode(GameMode.SURVIVAL);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.getInventory().clear();
        player.getActivePotionEffects().forEach(e -> player.removePotionEffect(e.getType()));

        // Give lobby items
        plugin.getDuelManager().giveLobbyItems(player);

        // Set scoreboard
        plugin.getScoreboardManager().setLobbyScoreboard(player);

        event.setJoinMessage("§8[§a+§8] §7" + player.getName());
    }
}
