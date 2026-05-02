package com.mcpvp.plugin.listeners;

import com.mcpvp.plugin.MCPvPPlugin;
import com.mcpvp.plugin.managers.QueueManager;
import com.mcpvp.plugin.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class QueueGUIListener implements Listener {

    private final MCPvPPlugin plugin;
    private static final String GUI_TITLE = "§8Queue Duels";

    public QueueGUIListener(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        // Must right-click
        if (!event.getAction().name().contains("RIGHT")) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType() != Material.DIAMOND_SWORD) return;
        if (!item.hasItemMeta()) return;

        String displayName = item.getItemMeta().getDisplayName();
        if (displayName == null || !displayName.equals("§b§lQueue Duels")) return;

        // Must be in lobby world
        if (!player.getWorld().equals(plugin.getWorldManager().getLobbyWorld())) return;

        event.setCancelled(true);
        openQueueGUI(player);
    }

    public void openQueueGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, GUI_TITLE);

        QueueManager qm = plugin.getQueueManager();
        boolean isQueued = qm.isQueued(player.getUniqueId());
        String queuedKit = qm.getQueuedKit(player.getUniqueId());
        int lateGameCount = qm.getQueueSize("LATE_GAME");

        // ── LATE GAME SLOT (slot 13 - center) ────────────────────────
        ItemStack lateGameIcon = plugin.getKitManager().getLateGameIcon(
            lateGameCount,
            isQueued && "LATE_GAME".equals(queuedKit)
        );
        gui.setItem(13, lateGameIcon);

        // ── GLASS PANE BORDERS ─────────────────────────────────────
        ItemStack pane = buildPane();
        for (int i = 0; i < 27; i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, pane);
            }
        }

        // ── QUEUE STATUS item (slot 26) ───────────────────────────
        if (isQueued) {
            ItemStack leaveItem = new ItemStack(Material.BARRIER);
            ItemMeta lm = leaveItem.getItemMeta();
            lm.setDisplayName("§c§lLeave Queue");
            List<String> lore = new ArrayList<>();
            lore.add("§7Click to leave the queue.");
            lm.setLore(lore);
            leaveItem.setItemMeta(lm);
            gui.setItem(26, leaveItem);
        }

        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getView().getTitle() == null) return;
        if (!event.getView().getTitle().equals(GUI_TITLE)) return;

        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        String name = clicked.getItemMeta().getDisplayName();
        if (name == null) return;

        QueueManager qm = plugin.getQueueManager();

        // Leave queue button
        if (name.equals("§c§lLeave Queue")) {
            qm.removeFromQueue(player);
            player.closeInventory();
            player.sendMessage(ColorUtils.color("&7You left the queue."));
            return;
        }

        // Late game
        if (name.equals("§6§lLate Game")) {
            player.closeInventory();
            if (qm.isQueued(player.getUniqueId()) && "LATE_GAME".equals(qm.getQueuedKit(player.getUniqueId()))) {
                // Already queued for this - toggle off
                qm.removeFromQueue(player);
                player.sendMessage(ColorUtils.color("&7You left the §6Late Game&7 queue."));
            } else {
                // Queue up
                qm.addToQueue(player, "LATE_GAME");
                player.sendMessage(ColorUtils.color("&aYou joined the &6§lLate Game &aqueue!"));
            }
        }
    }

    private ItemStack buildPane() {
        ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = pane.getItemMeta();
        meta.setDisplayName("§r");
        pane.setItemMeta(meta);
        return pane;
    }
}
