package com.mcpvp.plugin.listeners;

import com.mcpvp.plugin.MCPvPPlugin;
import com.mcpvp.plugin.managers.DuelManager;
import com.mcpvp.plugin.models.Duel;
import com.mcpvp.plugin.models.DuelState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class DuelListener implements Listener {

    private final MCPvPPlugin plugin;

    public DuelListener(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        DuelManager dm = plugin.getDuelManager();

        // Prevent damage during animation
        if (dm.isInAnimation(player.getUniqueId())) {
            event.setCancelled(true);
            return;
        }

        Duel duel = dm.getDuelByPlayer(player.getUniqueId());

        // If not in duel and in arena world, cancel damage
        if (duel == null) {
            if (player.getWorld().equals(plugin.getWorldManager().getArenaWorld())) {
                event.setCancelled(true);
            }
            return;
        }

        // If duel not active, cancel damage
        if (duel.getState() != DuelState.ACTIVE) {
            event.setCancelled(true);
            return;
        }

        // Handle near-death: instead of dying, trigger duel end at 0.5 HP
        double newHealth = player.getHealth() - event.getFinalDamage();
        if (newHealth <= 0.5) {
            event.setCancelled(true);
            if (duel.getState() == DuelState.ACTIVE) {
                // Find killer
                Player killer = null;
                if (event instanceof EntityDamageByEntityEvent edbe) {
                    Entity damager = edbe.getDamager();
                    if (damager instanceof Player p) {
                        killer = p;
                    } else if (damager instanceof Projectile proj && proj.getShooter() instanceof Player p) {
                        killer = p;
                    }
                }
                plugin.getDuelManager().handlePlayerDeath(player, killer);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        DuelManager dm = plugin.getDuelManager();

        if (dm.isInDuel(player.getUniqueId())) {
            event.setCancelled(true);
            // Respawn will handle itself since we use fake death via damage cancel
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        // Prevent damaging players in lobby world
        if (!(event.getEntity() instanceof Player victim)) return;

        if (victim.getWorld().equals(plugin.getWorldManager().getLobbyWorld())) {
            event.setCancelled(true);
            return;
        }

        // Prevent non-opponents from damaging each other in arena
        DuelManager dm = plugin.getDuelManager();
        Duel victimDuel = dm.getDuelByPlayer(victim.getUniqueId());

        if (victimDuel != null) {
            Player attacker = null;
            if (event.getDamager() instanceof Player p) {
                attacker = p;
            } else if (event.getDamager() instanceof Projectile proj && proj.getShooter() instanceof Player p) {
                attacker = p;
            }

            if (attacker != null && !victimDuel.hasPlayer(attacker.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        DuelManager dm = plugin.getDuelManager();

        // Freeze during animation
        if (dm.isInAnimation(player.getUniqueId())) {
            // Allow looking around but not walking
            if (event.getFrom().getBlockX() != event.getTo().getBlockX() ||
                event.getFrom().getBlockZ() != event.getTo().getBlockZ()) {
                event.setCancelled(true);
            }
        }

        // Void protection in arena
        if (player.getWorld().equals(plugin.getWorldManager().getArenaWorld())) {
            if (player.getLocation().getY() < -10) {
                if (dm.isInDuel(player.getUniqueId())) {
                    dm.handlePlayerDeath(player, null);
                } else {
                    dm.returnToLobby(player);
                }
            }
        }
    }
}
