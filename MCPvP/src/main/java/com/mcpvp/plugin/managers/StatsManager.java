package com.mcpvp.plugin.managers;

import com.mcpvp.plugin.MCPvPPlugin;
import com.mcpvp.plugin.models.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class StatsManager {

    private final MCPvPPlugin plugin;
    private final Map<UUID, PlayerStats> statsCache = new HashMap<>();
    private final File statsFile;
    private YamlConfiguration statsConfig;

    public StatsManager(MCPvPPlugin plugin) {
        this.plugin = plugin;
        statsFile = new File(plugin.getDataFolder(), "stats.yml");
        if (!statsFile.exists()) {
            try { statsFile.createNewFile(); } catch (IOException e) { e.printStackTrace(); }
        }
        statsConfig = YamlConfiguration.loadConfiguration(statsFile);
    }

    public PlayerStats getStats(Player player) {
        return statsCache.computeIfAbsent(player.getUniqueId(), uuid -> loadOrCreate(uuid, player.getName()));
    }

    public PlayerStats getStats(UUID uuid) {
        return statsCache.computeIfAbsent(uuid, u -> {
            Player p = Bukkit.getPlayer(u);
            return loadOrCreate(u, p != null ? p.getName() : "Unknown");
        });
    }

    private PlayerStats loadOrCreate(UUID uuid, String name) {
        String path = uuid.toString();
        if (!statsConfig.contains(path)) {
            return new PlayerStats(uuid, name);
        }
        PlayerStats stats = new PlayerStats(uuid, statsConfig.getString(path + ".name", name));
        stats.setKills(statsConfig.getInt(path + ".kills", 0));
        stats.setDeaths(statsConfig.getInt(path + ".deaths", 0));
        stats.setWins(statsConfig.getInt(path + ".wins", 0));
        stats.setLosses(statsConfig.getInt(path + ".losses", 0));
        stats.setBestKillStreak(statsConfig.getInt(path + ".best_streak", 0));
        stats.setCurrentKillStreak(0);
        stats.setCoins(statsConfig.getInt(path + ".coins", 0));
        return stats;
    }

    public void save(UUID uuid) {
        PlayerStats stats = statsCache.get(uuid);
        if (stats == null) return;
        String path = uuid.toString();
        statsConfig.set(path + ".name", stats.getName());
        statsConfig.set(path + ".kills", stats.getKills());
        statsConfig.set(path + ".deaths", stats.getDeaths());
        statsConfig.set(path + ".wins", stats.getWins());
        statsConfig.set(path + ".losses", stats.getLosses());
        statsConfig.set(path + ".best_streak", stats.getBestKillStreak());
        statsConfig.set(path + ".coins", stats.getCoins());
        try { statsConfig.save(statsFile); } catch (IOException e) { e.printStackTrace(); }
    }

    public void saveAll() {
        statsCache.keySet().forEach(this::save);
    }

    public void checkKillStreak(Player player, PlayerStats stats) {
        int streak = stats.getCurrentKillStreak();
        if (streak == 3) {
            broadcastStreak(player.getName(), streak, "§6");
        } else if (streak == 5) {
            broadcastStreak(player.getName(), streak, "§c");
        } else if (streak == 10) {
            broadcastStreak(player.getName(), streak, "§4");
        } else if (streak > 10 && streak % 5 == 0) {
            broadcastStreak(player.getName(), streak, "§5");
        }
    }

    private void broadcastStreak(String name, int streak, String color) {
        String emoji = streak >= 10 ? "💀" : "🔥";
        Bukkit.broadcastMessage(color + "§l" + name + " §r" + color + "is on a §l" + streak + " kill streak! " + emoji);
    }

    public List<PlayerStats> getTopByKills(int limit) {
        return statsCache.values().stream()
            .sorted(Comparator.comparingInt(PlayerStats::getKills).reversed())
            .limit(limit)
            .collect(Collectors.toList());
    }

    public List<PlayerStats> getTopByWins(int limit) {
        return statsCache.values().stream()
            .sorted(Comparator.comparingInt(PlayerStats::getWins).reversed())
            .limit(limit)
            .collect(Collectors.toList());
    }
}
