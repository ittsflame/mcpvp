package com.mcpvp.plugin.managers;

import com.mcpvp.plugin.MCPvPPlugin;
import com.mcpvp.plugin.models.Duel;
import com.mcpvp.plugin.models.DuelState;
import com.mcpvp.plugin.models.PlayerStats;
import com.mcpvp.plugin.utils.ColorUtils;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class DuelManager {

    private final MCPvPPlugin plugin;
    // active duels by duel ID
    private final Map<UUID, Duel> activeDuels = new HashMap<>();
    // player UUID -> duel ID
    private final Map<UUID, UUID> playerDuelMap = new HashMap<>();
    // spectators: duel ID -> set of spectator UUIDs
    private final Map<UUID, Set<UUID>> spectators = new HashMap<>();
    // players currently in rise animation (frozen)
    private final Set<UUID> inAnimation = new HashSet<>();
    // duel timer tasks
    private final Map<UUID, BukkitTask> timerTasks = new HashMap<>();

    public DuelManager(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    // ── START DUEL ──────────────────────────────────────────────────────────────

    public void startDuel(Player p1, Player p2, String kitName) {
        Duel duel = new Duel(p1.getUniqueId(), p2.getUniqueId(), kitName);
        activeDuels.put(duel.getId(), duel);
        playerDuelMap.put(p1.getUniqueId(), duel.getId());
        playerDuelMap.put(p2.getUniqueId(), duel.getId());
        spectators.put(duel.getId(), new HashSet<>());

        // Show DUEL FOUND title to both
        showDuelFoundTitle(p1);
        showDuelFoundTitle(p2);

        // Crystal burst on current location, then teleport + rise anim after 1.5s
        crystalBurst(p1.getLocation());
        crystalBurst(p2.getLocation());

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Clear & setup players
            setupPlayerForDuel(p1);
            setupPlayerForDuel(p2);

            Location spawn1 = plugin.getWorldManager().getArenaSpawn1();
            Location spawn2 = plugin.getWorldManager().getArenaSpawn2();

            // Teleport underground first, then do rise animation
            Location under1 = spawn1.clone().subtract(0, 5, 0);
            Location under2 = spawn2.clone().subtract(0, 5, 0);

            p1.teleport(under1);
            p2.teleport(under2);

            inAnimation.add(p1.getUniqueId());
            inAnimation.add(p2.getUniqueId());

            // Give kit AFTER teleport
            plugin.getKitManager().giveCrystalKit(p1);
            plugin.getKitManager().giveCrystalKit(p2);

            // Rise animation
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                doRiseAnimation(p1, spawn1, duel);
                doRiseAnimation(p2, spawn2, duel);
            }, 10L);

        }, 30L); // 1.5 seconds after duel found
    }

    private void showDuelFoundTitle(Player player) {
        player.sendTitle(
            "§a§lDuel Found!",
            "§6Late Game §8- §5Crystal PvP",
            5, 40, 15
        );
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1.5f);
    }

    private void setupPlayerForDuel(Player player) {
        player.setGameMode(GameMode.SURVIVAL);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20);
        player.getInventory().clear();
        player.getActivePotionEffects().forEach(e -> player.removePotionEffect(e.getType()));
        player.setExp(0);
        player.setLevel(0);
        player.setAllowFlight(false);
        player.setFlying(false);
    }

    // ── RISE ANIMATION ──────────────────────────────────────────────────────────

    private void doRiseAnimation(Player player, Location targetSurface, Duel duel) {
        int platformRadius = plugin.getConfig().getInt("rise-animation.platform-radius", 2);
        World world = targetSurface.getWorld();

        // Place bedrock platform at surface and seal above
        Location platformLoc = targetSurface.clone().subtract(0, 1, 0);
        List<Location> platformBlocks = new ArrayList<>();
        List<Location> sealBlocks = new ArrayList<>();

        // Platform floor
        for (int dx = -platformRadius; dx <= platformRadius; dx++) {
            for (int dz = -platformRadius; dz <= platformRadius; dz++) {
                Location bl = platformLoc.clone().add(dx, 0, dz);
                platformBlocks.add(bl);
                world.getBlockAt(bl).setType(Material.BEDROCK);
            }
        }

        // Seal the 1-block hole above where player rises from
        Location holeLoc = targetSurface.clone();
        sealBlocks.add(holeLoc);
        world.getBlockAt(holeLoc).setType(Material.BEDROCK);

        // Start the player underground
        Location currentLoc = targetSurface.clone().subtract(0, 5, 0);
        player.teleport(currentLoc);

        // Crystal burst at surface
        crystalBurst(targetSurface);

        new BukkitRunnable() {
            double currentY = currentLoc.getY();
            final double targetY = targetSurface.getY();

            @Override
            public void run() {
                if (!player.isOnline()) { cancel(); return; }

                currentY += 0.4;

                if (currentY >= targetY - 0.2) {
                    // Remove seal
                    world.getBlockAt(holeLoc).setType(Material.AIR);
                }

                if (currentY >= targetY + 0.1) {
                    // Arrived at surface
                    Location finalLoc = targetSurface.clone();
                    finalLoc.setYaw(player.getLocation().getYaw());
                    player.teleport(finalLoc);

                    // Remove the platform with delay (let player land)
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        for (Location bl : platformBlocks) {
                            world.getBlockAt(bl).setType(Material.AIR);
                        }
                    }, 10L);

                    inAnimation.remove(player.getUniqueId());
                    checkBothReady(duel);
                    cancel();
                    return;
                }

                // Move player upward smoothly
                Location moveLoc = player.getLocation().clone();
                moveLoc.setY(currentY);
                player.teleport(moveLoc);

                // Particles as player rises
                world.spawnParticle(Particle.CLOUD, player.getLocation().add(0, 0.5, 0), 5, 0.3, 0.1, 0.3, 0.02);
                world.spawnParticle(Particle.CRIT, player.getLocation(), 3, 0.2, 0.2, 0.2, 0.05);
            }
        }.runTaskTimer(plugin, 5L, 1L);
    }

    private void checkBothReady(Duel duel) {
        UUID p1id = duel.getPlayer1();
        UUID p2id = duel.getPlayer2();

        // Wait until both are out of animation
        if (inAnimation.contains(p1id) || inAnimation.contains(p2id)) return;

        // Both ready — start match!
        duel.setState(DuelState.ACTIVE);

        Player p1 = Bukkit.getPlayer(p1id);
        Player p2 = Bukkit.getPlayer(p2id);

        if (p1 != null) {
            p1.sendTitle("§a§lFight!", "", 5, 30, 10);
            p1.playSound(p1.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 1.2f);
            plugin.getScoreboardManager().updateDuelScoreboard(p1, duel);
        }
        if (p2 != null) {
            p2.sendTitle("§a§lFight!", "", 5, 30, 10);
            p2.playSound(p2.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 1.2f);
            plugin.getScoreboardManager().updateDuelScoreboard(p2, duel);
        }

        // Start duel timer task
        BukkitTask timerTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (duel.getState() != DuelState.ACTIVE) { cancel(); return; }
                Player pp1 = Bukkit.getPlayer(p1id);
                Player pp2 = Bukkit.getPlayer(p2id);
                if (pp1 != null) plugin.getScoreboardManager().updateDuelScoreboard(pp1, duel);
                if (pp2 != null) plugin.getScoreboardManager().updateDuelScoreboard(pp2, duel);
            }
        }.runTaskTimer(plugin, 20L, 20L);
        timerTasks.put(duel.getId(), timerTask);
    }

    // ── CRYSTAL BURST ANIMATION ─────────────────────────────────────────────────

    public void crystalBurst(Location loc) {
        World world = loc.getWorld();
        if (world == null) return;

        new BukkitRunnable() {
            int tick = 0;
            final int maxTicks = 25;

            @Override
            public void run() {
                if (tick >= maxTicks) { cancel(); return; }

                double angle = tick * (Math.PI * 2 / 8);
                double radius = 1.0 + tick * 0.08;

                for (int i = 0; i < 8; i++) {
                    double a = angle + i * (Math.PI / 4);
                    double px = loc.getX() + Math.cos(a) * radius;
                    double pz = loc.getZ() + Math.sin(a) * radius;
                    double py = loc.getY() + tick * 0.05;

                    world.spawnParticle(Particle.END_ROD, px, py, pz, 1, 0, 0, 0, 0);
                    world.spawnParticle(Particle.DRAGON_BREATH, px, py, pz, 2, 0.1, 0.1, 0.1, 0.02);
                }

                if (tick % 5 == 0) {
                    world.spawnParticle(Particle.EXPLOSION, loc, 1, 0.3, 0.3, 0.3, 0);
                    world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.2f, 2.0f);
                }

                tick++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    // ── HANDLE DEATH/QUIT ────────────────────────────────────────────────────────

    public void handlePlayerDeath(Player killed, Player killer) {
        UUID killedId = killed.getUniqueId();
        UUID duelId = playerDuelMap.get(killedId);
        if (duelId == null) return;

        Duel duel = activeDuels.get(duelId);
        if (duel == null || duel.getState() != DuelState.ACTIVE) return;
        duel.setState(DuelState.ENDING);

        UUID winnerId = killer != null ? killer.getUniqueId() : duel.getOpponent(killedId);
        duel.setWinner(winnerId);

        endDuel(duel, Bukkit.getPlayer(winnerId), killed);
    }

    public void handlePlayerQuit(Player player) {
        UUID uuid = player.getUniqueId();
        UUID duelId = playerDuelMap.get(uuid);
        if (duelId == null) return;

        Duel duel = activeDuels.get(duelId);
        if (duel == null) return;
        duel.setState(DuelState.ENDING);

        UUID winnerId = duel.getOpponent(uuid);
        duel.setWinner(winnerId);

        Player winner = Bukkit.getPlayer(winnerId);
        endDuel(duel, winner, player);
    }

    private void endDuel(Duel duel, Player winner, Player loser) {
        // Cancel timer
        BukkitTask timerTask = timerTasks.remove(duel.getId());
        if (timerTask != null) timerTask.cancel();

        // Update stats
        StatsManager stats = plugin.getStatsManager();
        if (winner != null) {
            PlayerStats ws = stats.getStats(winner);
            ws.addKill();
            ws.addWin();
            stats.checkKillStreak(winner, ws);
        }
        if (loser != null && loser.isOnline()) {
            PlayerStats ls = stats.getStats(loser);
            ls.addDeath();
            ls.addLoss();
        }

        // Show results
        if (winner != null && winner.isOnline()) {
            winner.sendTitle("§6§lYOU WIN!", "§7+" + 25 + " coins | Great fight!", 10, 60, 20);
            winner.playSound(winner.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
            crystalBurst(winner.getLocation());
        }
        if (loser != null && loser.isOnline()) {
            loser.sendTitle("§c§lYOU LOSE!", "§7Better luck next time.", 10, 60, 20);
            loser.playSound(loser.getLocation(), Sound.ENTITY_WITHER_DEATH, 0.5f, 0.8f);
        }

        // Send spectators back
        Set<UUID> specs = spectators.getOrDefault(duel.getId(), new HashSet<>());
        for (UUID specId : specs) {
            Player spec = Bukkit.getPlayer(specId);
            if (spec != null) returnToLobby(spec);
        }
        spectators.remove(duel.getId());

        // Return to lobby after 3 seconds
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (winner != null && winner.isOnline()) returnToLobby(winner);
            if (loser != null && loser.isOnline()) returnToLobby(loser);

            playerDuelMap.remove(duel.getPlayer1());
            playerDuelMap.remove(duel.getPlayer2());
            activeDuels.remove(duel.getId());
        }, 60L);
    }

    public void returnToLobby(Player player) {
        player.setGameMode(GameMode.SURVIVAL);
        player.getInventory().clear();
        player.getActivePotionEffects().forEach(e -> player.removePotionEffect(e.getType()));
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setAllowFlight(false);
        player.setFlying(false);
        player.teleport(plugin.getWorldManager().getLobbySpawn());
        plugin.getScoreboardManager().setLobbyScoreboard(player);
        giveLobbyItems(player);
        inAnimation.remove(player.getUniqueId());
    }

    public void giveLobbyItems(Player player) {
        player.getInventory().clear();
        player.getInventory().setItem(4, plugin.getKitManager().getQueueSword());
    }

    public void addSpectator(Player spectator, Duel duel) {
        spectators.computeIfAbsent(duel.getId(), k -> new HashSet<>()).add(spectator.getUniqueId());
        spectator.setGameMode(GameMode.SPECTATOR);
        // Teleport to the arena center
        Location arena = plugin.getWorldManager().getArenaSpawn1();
        spectator.teleport(arena);
        spectator.sendMessage(ColorUtils.color("&eYou are now spectating. Type &b/spectate leave &eto stop."));
    }

    public void endAllDuels() {
        for (Duel duel : new ArrayList<>(activeDuels.values())) {
            Player p1 = Bukkit.getPlayer(duel.getPlayer1());
            Player p2 = Bukkit.getPlayer(duel.getPlayer2());
            if (p1 != null) returnToLobby(p1);
            if (p2 != null) returnToLobby(p2);
        }
        activeDuels.clear();
        playerDuelMap.clear();
        timerTasks.values().forEach(BukkitTask::cancel);
        timerTasks.clear();
    }

    public boolean isInDuel(UUID uuid) { return playerDuelMap.containsKey(uuid); }
    public boolean isInAnimation(UUID uuid) { return inAnimation.contains(uuid); }
    public Duel getDuel(UUID duelId) { return activeDuels.get(duelId); }
    public Duel getDuelByPlayer(UUID playerUUID) {
        UUID duelId = playerDuelMap.get(playerUUID);
        return duelId != null ? activeDuels.get(duelId) : null;
    }
    public Collection<Duel> getActiveDuels() { return activeDuels.values(); }
    public boolean isSpectating(UUID uuid) {
        return spectators.values().stream().anyMatch(s -> s.contains(uuid));
    }
}
