package com.mcpvp.plugin.managers;

import com.mcpvp.plugin.MCPvPPlugin;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class WorldManager {

    private final MCPvPPlugin plugin;
    private World lobbyWorld;
    private World arenaWorld;
    private Location lobbySpawn;
    private Location arenaSpawn1;
    private Location arenaSpawn2;

    public WorldManager(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    public void setupWorlds() {
        setupLobbyWorld();
        setupArenaWorld();
        loadSpawns();
    }

    private void setupLobbyWorld() {
        FileConfiguration cfg = plugin.getConfig();
        String lobbyWorldName = cfg.getString("lobby.world", "world");
        lobbyWorld = Bukkit.getWorld(lobbyWorldName);
        if (lobbyWorld == null) {
            plugin.getLogger().warning("Lobby world '" + lobbyWorldName + "' not found! Using default world.");
            lobbyWorld = Bukkit.getWorlds().get(0);
        }
        lobbyWorld.setDifficulty(Difficulty.PEACEFUL);
        lobbyWorld.setGameRule(GameRule.DO_MOB_SPAWNING, false);
        lobbyWorld.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
        lobbyWorld.setTime(6000);
        plugin.getLogger().info("Lobby world loaded: " + lobbyWorld.getName());
    }

    private void setupArenaWorld() {
        String arenaWorldName = plugin.getConfig().getString("arena.world", "mcpvp_arena");
        arenaWorld = Bukkit.getWorld(arenaWorldName);

        if (arenaWorld == null) {
            plugin.getLogger().info("Creating arena world: " + arenaWorldName);
            WorldCreator creator = new WorldCreator(arenaWorldName);
            creator.environment(World.Environment.NORMAL);
            creator.generateStructures(false);
            creator.type(WorldType.FLAT);
            creator.generatorSettings("{\"layers\":[{\"block\":\"air\",\"height\":1}],\"biome\":\"the_void\"}");
            arenaWorld = creator.createWorld();
        }

        if (arenaWorld != null) {
            arenaWorld.setDifficulty(Difficulty.HARD);
            arenaWorld.setGameRule(GameRule.DO_MOB_SPAWNING, false);
            arenaWorld.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            arenaWorld.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
            arenaWorld.setGameRule(GameRule.NATURAL_REGENERATION, false);
            arenaWorld.setGameRule(GameRule.SHOW_DEATH_MESSAGES, false);
            arenaWorld.setTime(6000);
            plugin.getLogger().info("Arena world loaded: " + arenaWorld.getName());
        } else {
            plugin.getLogger().severe("Failed to create arena world!");
        }
    }

    private void loadSpawns() {
        FileConfiguration cfg = plugin.getConfig();

        // Lobby spawn
        double lx = cfg.getDouble("lobby.spawn.x", 0.5);
        double ly = cfg.getDouble("lobby.spawn.y", 64.0);
        double lz = cfg.getDouble("lobby.spawn.z", 0.5);
        float lyaw = (float) cfg.getDouble("lobby.spawn.yaw", 0.0);
        float lpitch = (float) cfg.getDouble("lobby.spawn.pitch", 0.0);
        lobbySpawn = new Location(lobbyWorld, lx, ly, lz, lyaw, lpitch);

        // Arena spawn 1
        double a1x = cfg.getDouble("arena.spawn1.x", 10.5);
        double a1y = cfg.getDouble("arena.spawn1.y", 70.0);
        double a1z = cfg.getDouble("arena.spawn1.z", 0.5);
        float a1yaw = (float) cfg.getDouble("arena.spawn1.yaw", 270.0);
        arenaSpawn1 = new Location(arenaWorld, a1x, a1y, a1z, a1yaw, 0);

        // Arena spawn 2
        double a2x = cfg.getDouble("arena.spawn2.x", -9.5);
        double a2y = cfg.getDouble("arena.spawn2.y", 70.0);
        double a2z = cfg.getDouble("arena.spawn2.z", 0.5);
        float a2yaw = (float) cfg.getDouble("arena.spawn2.yaw", 90.0);
        arenaSpawn2 = new Location(arenaWorld, a2x, a2y, a2z, a2yaw, 0);
    }

    public void setLobbySpawn(Location loc) {
        this.lobbySpawn = loc;
        plugin.getConfig().set("lobby.spawn.x", loc.getX());
        plugin.getConfig().set("lobby.spawn.y", loc.getY());
        plugin.getConfig().set("lobby.spawn.z", loc.getZ());
        plugin.getConfig().set("lobby.spawn.yaw", loc.getYaw());
        plugin.getConfig().set("lobby.spawn.pitch", loc.getPitch());
        plugin.getConfig().set("lobby.world", loc.getWorld().getName());
        plugin.saveConfig();
        this.lobbyWorld = loc.getWorld();
    }

    public void setArenaSpawn1(Location loc) {
        this.arenaSpawn1 = loc;
        plugin.getConfig().set("arena.spawn1.x", loc.getX());
        plugin.getConfig().set("arena.spawn1.y", loc.getY());
        plugin.getConfig().set("arena.spawn1.z", loc.getZ());
        plugin.getConfig().set("arena.spawn1.yaw", loc.getYaw());
        plugin.saveConfig();
    }

    public void setArenaSpawn2(Location loc) {
        this.arenaSpawn2 = loc;
        plugin.getConfig().set("arena.spawn2.x", loc.getX());
        plugin.getConfig().set("arena.spawn2.y", loc.getY());
        plugin.getConfig().set("arena.spawn2.z", loc.getZ());
        plugin.getConfig().set("arena.spawn2.yaw", loc.getYaw());
        plugin.saveConfig();
    }

    public World getLobbyWorld() { return lobbyWorld; }
    public World getArenaWorld() { return arenaWorld; }
    public Location getLobbySpawn() { return lobbySpawn.clone(); }
    public Location getArenaSpawn1() { return arenaSpawn1.clone(); }
    public Location getArenaSpawn2() { return arenaSpawn2.clone(); }
}
