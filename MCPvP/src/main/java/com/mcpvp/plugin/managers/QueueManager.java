package com.mcpvp.plugin.managers;

import com.mcpvp.plugin.MCPvPPlugin;
import com.mcpvp.plugin.utils.ColorUtils;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class QueueManager {

    private final MCPvPPlugin plugin;

    // kit name -> ordered list of queued player UUIDs
    private final Map<String, LinkedList<UUID>> queues = new HashMap<>();
    // player UUID -> kit they're queued for
    private final Map<UUID, String> playerKitQueue = new HashMap<>();
    // player UUID -> actionbar update task
    private final Map<UUID, BukkitTask> actionbarTasks = new HashMap<>();
    // player UUID -> seconds waiting
    private final Map<UUID, Integer> waitSeconds = new HashMap<>();

    public QueueManager(MCPvPPlugin plugin) {
        this.plugin = plugin;
        // Register the Late Game queue
        queues.put("LATE_GAME", new LinkedList<>());
    }

    public void addToQueue(Player player, String kitName) {
        UUID uuid = player.getUniqueId();

        // Already in queue
        if (playerKitQueue.containsKey(uuid)) {
            removeFromQueue(player);
            return;
        }

        // In a duel already
        if (plugin.getDuelManager().isInDuel(uuid)) {
            player.sendMessage(ColorUtils.color("&cYou are already in a duel!"));
            return;
        }

        queues.computeIfAbsent(kitName, k -> new LinkedList<>()).add(uuid);
        playerKitQueue.put(uuid, kitName);
        waitSeconds.put(uuid, 0);

        // Actionbar timer
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            int secs = waitSeconds.getOrDefault(uuid, 0);
            waitSeconds.put(uuid, secs + 1);
            String kitDisplay = getKitDisplayName(kitName);
            String msg = "§eWaiting on a §6✦ " + kitDisplay + "§e duel. §7(" + secs + "s)";
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(msg));
        }, 0L, 20L);

        actionbarTasks.put(uuid, task);

        // Try matchmaking
        tryMatch(kitName);
    }

    public void removeFromQueue(Player player) {
        UUID uuid = player.getUniqueId();
        String kit = playerKitQueue.remove(uuid);
        if (kit != null) {
            queues.getOrDefault(kit, new LinkedList<>()).remove(uuid);
        }
        waitSeconds.remove(uuid);
        cancelActionbar(uuid);
        // Clear actionbar
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(""));
    }

    private void tryMatch(String kitName) {
        LinkedList<UUID> queue = queues.get(kitName);
        if (queue == null || queue.size() < 2) return;

        UUID p1id = queue.poll();
        UUID p2id = queue.poll();
        playerKitQueue.remove(p1id);
        playerKitQueue.remove(p2id);
        waitSeconds.remove(p1id);
        waitSeconds.remove(p2id);
        cancelActionbar(p1id);
        cancelActionbar(p2id);

        Player p1 = Bukkit.getPlayer(p1id);
        Player p2 = Bukkit.getPlayer(p2id);

        if (p1 == null || !p1.isOnline()) { if (p2 != null) addToQueue(p2, kitName); return; }
        if (p2 == null || !p2.isOnline()) { addToQueue(p1, kitName); return; }

        plugin.getDuelManager().startDuel(p1, p2, kitName);
    }

    private void cancelActionbar(UUID uuid) {
        BukkitTask task = actionbarTasks.remove(uuid);
        if (task != null) task.cancel();
    }

    public boolean isQueued(UUID uuid) { return playerKitQueue.containsKey(uuid); }
    public String getQueuedKit(UUID uuid) { return playerKitQueue.get(uuid); }
    public int getQueueSize(String kitName) { return queues.getOrDefault(kitName, new LinkedList<>()).size(); }

    public void clearAllQueues() {
        for (UUID uuid : new HashSet<>(playerKitQueue.keySet())) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) removeFromQueue(p);
        }
        actionbarTasks.values().forEach(BukkitTask::cancel);
        actionbarTasks.clear();
    }

    private String getKitDisplayName(String kitName) {
        return switch (kitName) {
            case "LATE_GAME" -> "Late Game";
            default -> kitName;
        };
    }
}
