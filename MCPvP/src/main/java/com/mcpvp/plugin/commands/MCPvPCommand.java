package com.mcpvp.plugin.commands;

import com.mcpvp.plugin.MCPvPPlugin;
import com.mcpvp.plugin.utils.ColorUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MCPvPCommand implements CommandExecutor {

    private final MCPvPPlugin plugin;

    public MCPvPCommand(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mcpvp.admin")) {
            sender.sendMessage(ColorUtils.color("&cNo permission."));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ColorUtils.color("&cPlayers only."));
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "setlobbyspawn" -> {
                plugin.getWorldManager().setLobbySpawn(player.getLocation());
                player.sendMessage(ColorUtils.color("&aLobby spawn set!"));
            }
            case "setarenaspawn1" -> {
                plugin.getWorldManager().setArenaSpawn1(player.getLocation());
                player.sendMessage(ColorUtils.color("&aArena spawn 1 set!"));
            }
            case "setarenaspawn2" -> {
                plugin.getWorldManager().setArenaSpawn2(player.getLocation());
                player.sendMessage(ColorUtils.color("&aArena spawn 2 set!"));
            }
            case "reload" -> {
                plugin.reloadConfig();
                player.sendMessage(ColorUtils.color("&aConfig reloaded!"));
            }
            case "lobby" -> {
                plugin.getDuelManager().returnToLobby(player);
                player.sendMessage(ColorUtils.color("&aSent to lobby."));
            }
            default -> sendHelp(player);
        }
        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage(ColorUtils.color("&6&lMCPvP Admin Commands:"));
        player.sendMessage(ColorUtils.color("&e/mcpvp setlobbyspawn &7- Set lobby spawn"));
        player.sendMessage(ColorUtils.color("&e/mcpvp setarenaspawn1 &7- Set arena spawn 1"));
        player.sendMessage(ColorUtils.color("&e/mcpvp setarenaspawn2 &7- Set arena spawn 2"));
        player.sendMessage(ColorUtils.color("&e/mcpvp reload &7- Reload config"));
        player.sendMessage(ColorUtils.color("&e/mcpvp lobby &7- Force return to lobby"));
    }
}
