package com.mcpvp.plugin.listeners;

import com.mcpvp.plugin.MCPvPPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {

    private final MCPvPPlugin plugin;

    public PlayerQuitListener(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        var player = event.getPlayer();
        var uuid = player.getUniqueId();

        // Remove from queue if queued
        if (plugin.getQueueManager().isQueued(uuid)) {
            plugin.getQueueManager().removeFromQueue(player);
        }

        // Handle duel forfeit if in duel
        if (plugin.getDuelManager().isInDuel(uuid)) {
            plugin.getDuelManager().handlePlayerQuit(player);
        }

        // Save stats
        plugin.getStatsManager().save(uuid);

        event.setQuitMessage("§8[§c-§8] §7" + player.getName());
    }
}
