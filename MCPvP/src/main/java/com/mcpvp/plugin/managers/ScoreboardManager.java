package com.mcpvp.plugin.managers;

import com.mcpvp.plugin.MCPvPPlugin;
import com.mcpvp.plugin.models.Duel;
import com.mcpvp.plugin.models.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.UUID;

public class ScoreboardManager {

    private final MCPvPPlugin plugin;

    public ScoreboardManager(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    public void setLobbyScoreboard(Player player) {
        org.bukkit.scoreboard.ScoreboardManager sbm = Bukkit.getScoreboardManager();
        Scoreboard board = sbm.getNewScoreboard();

        Objective obj = board.registerNewObjective("lobby", Criteria.DUMMY, "§6§lMCPvP");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        PlayerStats stats = plugin.getStatsManager().getStats(player);
        int rank = 1; // placeholder, could integrate LuckPerms API

        setScore(obj, "§8§m          ", 15);
        setScore(obj, "§e§lYour Stats", 14);
        setScore(obj, "§7 Kills: §a" + stats.getKills(), 13);
        setScore(obj, "§7 Deaths: §c" + stats.getDeaths(), 12);
        setScore(obj, "§7 Wins: §b" + stats.getWins(), 11);
        setScore(obj, "§7 K/D: §f" + stats.getKDR(), 10);
        setScore(obj, "§7 Streak: §6" + stats.getCurrentKillStreak(), 9);
        setScore(obj, "§8§m         ", 8);
        setScore(obj, "§6 Coins: §e" + stats.getCoins(), 7);
        setScore(obj, "§8§m        ", 6);
        setScore(obj, "§7Queue a duel:", 5);
        setScore(obj, "§b Right-click sword", 4);
        setScore(obj, "§8§m       ", 3);
        setScore(obj, "§7mcpvp.com", 2);

        player.setScoreboard(board);
    }

    public void updateDuelScoreboard(Player player, Duel duel) {
        UUID opponentId = duel.getOpponent(player.getUniqueId());
        Player opponent = Bukkit.getPlayer(opponentId);

        PlayerStats myStats = plugin.getStatsManager().getStats(player);
        PlayerStats oppStats = opponent != null
            ? plugin.getStatsManager().getStats(opponent)
            : null;

        org.bukkit.scoreboard.ScoreboardManager sbm = Bukkit.getScoreboardManager();
        Scoreboard board = sbm.getNewScoreboard();

        Objective obj = board.registerNewObjective("duel", Criteria.DUMMY, "§6§l✦ Late Game");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        long elapsed = duel.getDurationSeconds();
        String timeStr = String.format("%d:%02d", elapsed / 60, elapsed % 60);

        setScore(obj, "§8§m          ", 15);
        setScore(obj, "§7 Mode: §5Crystal PvP", 14);
        setScore(obj, "§7 Time: §e" + timeStr, 13);
        setScore(obj, "§8§m         ", 12);
        setScore(obj, "§e§lYou", 11);
        setScore(obj, "§7 HP: §a" + (int) player.getHealth() + "§7/20", 10);
        setScore(obj, "§7 Kills: §a" + myStats.getKills(), 9);
        setScore(obj, "§7 Streak: §6" + myStats.getCurrentKillStreak(), 8);
        setScore(obj, "§8§m        ", 7);
        setScore(obj, "§c§lOpponent", 6);
        if (opponent != null && oppStats != null) {
            setScore(obj, "§7 HP: §c" + (int) opponent.getHealth() + "§7/20", 5);
            setScore(obj, "§7 Kills: §c" + oppStats.getKills(), 4);
        } else {
            setScore(obj, "§7 Disconnected", 5);
            setScore(obj, "§8—", 4);
        }
        setScore(obj, "§8§m       ", 3);
        setScore(obj, "§7mcpvp.com", 2);

        player.setScoreboard(board);
    }

    private void setScore(Objective obj, String text, int score) {
        Score s = obj.getScore(text);
        s.setScore(score);
    }
}
