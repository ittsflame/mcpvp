package com.mcpvp.plugin.commands;

import com.mcpvp.plugin.MCPvPPlugin;
import com.mcpvp.plugin.models.Duel;
import com.mcpvp.plugin.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SpectateCommand implements CommandExecutor {

    private final MCPvPPlugin plugin;

    public SpectateCommand(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player spectator)) {
            sender.sendMessage("Players only.");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("leave")) {
            if (plugin.getDuelManager().isSpectating(spectator.getUniqueId())) {
                plugin.getDuelManager().returnToLobby(spectator);
                spectator.sendMessage(ColorUtils.color("&7You stopped spectating."));
            } else {
                spectator.sendMessage(ColorUtils.color("&cUsage: /spectate <player>"));
            }
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            spectator.sendMessage(ColorUtils.color("&cPlayer not found."));
            return true;
        }

        if (!plugin.getDuelManager().isInDuel(target.getUniqueId())) {
            spectator.sendMessage(ColorUtils.color("&cThat player is not in a duel."));
            return true;
        }

        if (plugin.getDuelManager().isInDuel(spectator.getUniqueId())) {
            spectator.sendMessage(ColorUtils.color("&cYou cannot spectate while in a duel."));
            return true;
        }

        Duel duel = plugin.getDuelManager().getDuelByPlayer(target.getUniqueId());
        plugin.getDuelManager().addSpectator(spectator, duel);
        spectator.sendMessage(ColorUtils.color("&eSpectating &6" + target.getName() + "&e's duel."));
        return true;
    }
}
