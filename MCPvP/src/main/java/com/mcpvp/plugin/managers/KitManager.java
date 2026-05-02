package com.mcpvp.plugin.managers;

import com.mcpvp.plugin.MCPvPPlugin;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KitManager {

    private final MCPvPPlugin plugin;

    public KitManager(MCPvPPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Gives the Crystal PvP (Late Game) kit to a player.
     * Full Netherite Protection IV + End Crystals, Totems, Gaps, Sharp V sword, etc.
     */
    public void giveCrystalKit(Player player) {
        player.getInventory().clear();

        // ── ARMOR ──────────────────────────────────────────────────────
        ItemStack helmet = new ItemStack(Material.NETHERITE_HELMET);
        ItemMeta hm = helmet.getItemMeta();
        hm.setDisplayName("§5§lCrystal Helmet");
        hm.addEnchant(Enchantment.PROTECTION, 4, true);
        hm.addEnchant(Enchantment.UNBREAKING, 3, true);
        hm.addEnchant(Enchantment.MENDING, 1, true);
        hm.addEnchant(Enchantment.BLAST_PROTECTION, 4, true);
        helmet.setItemMeta(hm);

        ItemStack chestplate = new ItemStack(Material.NETHERITE_CHESTPLATE);
        ItemMeta cm = chestplate.getItemMeta();
        cm.setDisplayName("§5§lCrystal Chestplate");
        cm.addEnchant(Enchantment.PROTECTION, 4, true);
        cm.addEnchant(Enchantment.UNBREAKING, 3, true);
        cm.addEnchant(Enchantment.MENDING, 1, true);
        chestplate.setItemMeta(cm);

        ItemStack leggings = new ItemStack(Material.NETHERITE_LEGGINGS);
        ItemMeta lm = leggings.getItemMeta();
        lm.setDisplayName("§5§lCrystal Leggings");
        lm.addEnchant(Enchantment.PROTECTION, 4, true);
        lm.addEnchant(Enchantment.UNBREAKING, 3, true);
        lm.addEnchant(Enchantment.MENDING, 1, true);
        leggings.setItemMeta(lm);

        ItemStack boots = new ItemStack(Material.NETHERITE_BOOTS);
        ItemMeta bm = boots.getItemMeta();
        bm.setDisplayName("§5§lCrystal Boots");
        bm.addEnchant(Enchantment.PROTECTION, 4, true);
        bm.addEnchant(Enchantment.UNBREAKING, 3, true);
        bm.addEnchant(Enchantment.MENDING, 1, true);
        bm.addEnchant(Enchantment.FEATHER_FALLING, 4, true);
        boots.setItemMeta(bm);

        player.getInventory().setHelmet(helmet);
        player.getInventory().setChestplate(chestplate);
        player.getInventory().setLeggings(leggings);
        player.getInventory().setBoots(boots);

        // ── SWORD (slot 0) ────────────────────────────────────────────
        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta sm = sword.getItemMeta();
        sm.setDisplayName("§6§lCrystal Sword");
        sm.addEnchant(Enchantment.SHARPNESS, 5, true);
        sm.addEnchant(Enchantment.UNBREAKING, 3, true);
        sm.addEnchant(Enchantment.MENDING, 1, true);
        sm.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
        sm.addEnchant(Enchantment.LOOTING, 3, true);
        sm.addEnchant(Enchantment.KNOCKBACK, 2, true);
        List<String> swordLore = new ArrayList<>();
        swordLore.add("§8Crystal PvP Kit");
        sm.setLore(swordLore);
        sword.setItemMeta(sm);
        player.getInventory().setItem(0, sword);

        // ── PICKAXE (slot 1) ──────────────────────────────────────────
        ItemStack pick = new ItemStack(Material.NETHERITE_PICKAXE);
        ItemMeta pm = pick.getItemMeta();
        pm.setDisplayName("§7Crystal Pickaxe");
        pm.addEnchant(Enchantment.EFFICIENCY, 5, true);
        pm.addEnchant(Enchantment.UNBREAKING, 3, true);
        pm.addEnchant(Enchantment.MENDING, 1, true);
        pick.setItemMeta(pm);
        player.getInventory().setItem(1, pick);

        // ── AXE (slot 2) ──────────────────────────────────────────────
        ItemStack axe = new ItemStack(Material.NETHERITE_AXE);
        ItemMeta am = axe.getItemMeta();
        am.setDisplayName("§7Crystal Axe");
        am.addEnchant(Enchantment.SHARPNESS, 5, true);
        am.addEnchant(Enchantment.EFFICIENCY, 5, true);
        am.addEnchant(Enchantment.UNBREAKING, 3, true);
        am.addEnchant(Enchantment.MENDING, 1, true);
        axe.setItemMeta(am);
        player.getInventory().setItem(2, axe);

        // ── END CRYSTALS (slot 3 - 8 crystals) ───────────────────────
        ItemStack crystals = new ItemStack(Material.END_CRYSTAL, 8);
        ItemMeta ecm = crystals.getItemMeta();
        ecm.setDisplayName("§d§lEnd Crystal §7x8");
        crystals.setItemMeta(ecm);
        player.getInventory().setItem(3, crystals);

        // ── OBSIDIAN (slot 4 - for crystal placement) ─────────────────
        ItemStack obsidian = new ItemStack(Material.OBSIDIAN, 64);
        player.getInventory().setItem(4, obsidian);

        // ── GOLDEN APPLES (slot 5) ────────────────────────────────────
        ItemStack gaps = new ItemStack(Material.GOLDEN_APPLE, 8);
        ItemMeta gapm = gaps.getItemMeta();
        gapm.setDisplayName("§6§lGolden Apple §7x8");
        gaps.setItemMeta(gapm);
        player.getInventory().setItem(5, gaps);

        // ── TOTEM OF UNDYING (slot 6 + offhand) ──────────────────────
        ItemStack totem = new ItemStack(Material.TOTEM_OF_UNDYING, 2);
        player.getInventory().setItem(6, totem);
        player.getInventory().setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING));

        // ── STRENGTH II POTION (slot 7) ──────────────────────────────
        ItemStack strengthPot = new ItemStack(Material.POTION);
        PotionMeta potm = (PotionMeta) strengthPot.getItemMeta();
        potm.setDisplayName("§cStrength II");
        potm.addCustomEffect(new PotionEffect(PotionEffectType.STRENGTH, 3600, 1), true);
        potm.setColor(Color.RED);
        strengthPot.setItemMeta(potm);
        player.getInventory().setItem(7, strengthPot);

        // ── ENDER PEARLS (slot 8) ─────────────────────────────────────
        ItemStack pearls = new ItemStack(Material.ENDER_PEARL, 16);
        player.getInventory().setItem(8, pearls);

        // ── EXTRA CRYSTALS (slot 9-11) ───────────────────────────────
        player.getInventory().setItem(9, new ItemStack(Material.END_CRYSTAL, 8));
        player.getInventory().setItem(10, new ItemStack(Material.OBSIDIAN, 64));
        player.getInventory().setItem(11, new ItemStack(Material.OBSIDIAN, 64));

        // ── REGEN POTIONS (slot 12) ───────────────────────────────────
        ItemStack regenPot = new ItemStack(Material.SPLASH_POTION, 3);
        PotionMeta rm = (PotionMeta) regenPot.getItemMeta();
        rm.setDisplayName("§dRegen II");
        rm.addCustomEffect(new PotionEffect(PotionEffectType.REGENERATION, 200, 1), true);
        rm.setColor(Color.FUCHSIA);
        regenPot.setItemMeta(rm);
        player.getInventory().setItem(12, regenPot);

        // Apply persistent effects
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20);
    }

    /**
     * Returns the GUI icon for the Late Game kit slot.
     */
    public ItemStack getLateGameIcon(int queuedCount, boolean isQueued) {
        ItemStack icon = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = icon.getItemMeta();
        meta.setDisplayName("§6§lLate Game");
        List<String> lore = new ArrayList<>();
        lore.add("§8Crystal PvP");
        lore.add("");
        lore.add("§7Players in queue: §e" + queuedCount);
        lore.add("");
        if (isQueued) {
            lore.add("§a✔ §aQueued §7- Click to leave");
        } else {
            lore.add("§eClick to queue!");
        }
        meta.setLore(lore);
        // Enchant glow if queued
        if (isQueued) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS);
        }
        icon.setItemMeta(meta);
        return icon;
    }

    /**
     * The Queue Sword given to players in lobby.
     */
    public ItemStack getQueueSword() {
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = sword.getItemMeta();
        meta.setDisplayName("§b§lQueue Duels");
        List<String> lore = new ArrayList<>();
        lore.add("§7Right-click to open");
        lore.add("§7the duel queue menu!");
        meta.setLore(lore);
        meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS);
        sword.setItemMeta(meta);
        return sword;
    }
}
