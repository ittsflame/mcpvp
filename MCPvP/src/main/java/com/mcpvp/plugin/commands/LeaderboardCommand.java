package com.mcpvp.plugin.commands;

import com.mcpvp.plugin.MCPvPPlugin;
import com.mcpvp.plugin.models.PlayerStats;
import com.mcpvp.plugin.utils.ColorUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;

public class LeaderboardCommand implements CommandExecutor {

    private final MCPvPPlugin plugin;

    public LeaderboardCommand(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        List<PlayerStats> topKills = plugin.getStatsManager().getTopByKills(10);
        List<PlayerStats> topWins = plugin.getStatsManager().getTopByWins(10);

        sender.sendMessage(ColorUtils.color("&8&m                        "));
        sender.sendMessage(ColorUtils.color("  &6&l✦ MCPvP Leaderboard"));
        sender.sendMessage(ColorUtils.color("&8&m                        "));
        sender.sendMessage(ColorUtils.color("  &e&lTop Kills:"));
        for (int i = 0; i < topKills.size(); i++) {
            PlayerStats s = topKills.get(i);
            String rank = getRankPrefix(i + 1);
            sender.sendMessage(ColorUtils.color("  " + rank + " &f" + s.getName() + " &8- &a" + s.getKills() + " kills"));
        }
        sender.sendMessage(ColorUtils.color(""));
        sender.sendMessage(ColorUtils.color("  &b&lTop Wins:"));
        for (int i = 0; i < topWins.size(); i++) {
            PlayerStats s = topWins.get(i);
            String rank = getRankPrefix(i + 1);
            sender.sendMessage(ColorUtils.color("  " + rank + " &f" + s.getName() + " &8- &b" + s.getWins() + " wins"));
        }
        sender.sendMessage(ColorUtils.color("&8&m                        "));
        return true;
    }

    private String getRankPrefix(int rank) {
        return switch (rank) {
            case 1 -> "&6#1";
            case 2 -> "&7#2";
            case 3 -> "&c#3";
            default -> "&8#" + rank;
        };
    }
}
