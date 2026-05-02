package com.mcpvp.plugin.commands;

import com.mcpvp.plugin.MCPvPPlugin;
import com.mcpvp.plugin.models.PlayerStats;
import com.mcpvp.plugin.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class StatsCommand implements CommandExecutor {

    private final MCPvPPlugin plugin;

    public StatsCommand(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player target;

        if (args.length > 0) {
            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(ColorUtils.color("&cPlayer not found."));
                return true;
            }
        } else {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Usage: /stats <player>");
                return true;
            }
            target = player;
        }

        PlayerStats stats = plugin.getStatsManager().getStats(target);

        sender.sendMessage(ColorUtils.color("&8&m                    "));
        sender.sendMessage(ColorUtils.color("  &6&l" + target.getName() + "'s Stats"));
        sender.sendMessage(ColorUtils.color("&8&m                    "));
        sender.sendMessage(ColorUtils.color("  &7Kills:    &a" + stats.getKills()));
        sender.sendMessage(ColorUtils.color("  &7Deaths:   &c" + stats.getDeaths()));
        sender.sendMessage(ColorUtils.color("  &7K/D:      &e" + stats.getKDR()));
        sender.sendMessage(ColorUtils.color("  &7Wins:     &b" + stats.getWins()));
        sender.sendMessage(ColorUtils.color("  &7Losses:   &7" + stats.getLosses()));
        sender.sendMessage(ColorUtils.color("  &7Win Rate: &d" + stats.getWinRate() + "%"));
        sender.sendMessage(ColorUtils.color("  &7Streak:   &6" + stats.getCurrentKillStreak()));
        sender.sendMessage(ColorUtils.color("  &7Best:     &6" + stats.getBestKillStreak()));
        sender.sendMessage(ColorUtils.color("  &7Coins:    &e" + stats.getCoins()));
        sender.sendMessage(ColorUtils.color("&8&m                    "));
        return true;
    }
}
