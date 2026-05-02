package com.mcpvp.plugin.models;

import java.util.UUID;

public class PlayerStats {

    private final UUID uuid;
    private String name;
    private int kills;
    private int deaths;
    private int wins;
    private int losses;
    private int currentKillStreak;
    private int bestKillStreak;
    private int coins;

    public PlayerStats(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
        this.kills = 0;
        this.deaths = 0;
        this.wins = 0;
        this.losses = 0;
        this.currentKillStreak = 0;
        this.bestKillStreak = 0;
        this.coins = 0;
    }

    public void addKill() {
        kills++;
        currentKillStreak++;
        if (currentKillStreak > bestKillStreak) bestKillStreak = currentKillStreak;
        coins += 10;
    }

    public void addDeath() {
        deaths++;
        currentKillStreak = 0;
    }

    public void addWin() {
        wins++;
        coins += 25;
    }

    public void addLoss() { losses++; }

    public double getKDR() {
        if (deaths == 0) return kills;
        return Math.round((double) kills / deaths * 100.0) / 100.0;
    }

    public double getWinRate() {
        int total = wins + losses;
        if (total == 0) return 0;
        return Math.round((double) wins / total * 100.0) / 100.0;
    }

    // Getters & Setters
    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getKills() { return kills; }
    public void setKills(int kills) { this.kills = kills; }
    public int getDeaths() { return deaths; }
    public void setDeaths(int deaths) { this.deaths = deaths; }
    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }
    public int getLosses() { return losses; }
    public void setLosses(int losses) { this.losses = losses; }
    public int getCurrentKillStreak() { return currentKillStreak; }
    public void setCurrentKillStreak(int currentKillStreak) { this.currentKillStreak = currentKillStreak; }
    public int getBestKillStreak() { return bestKillStreak; }
    public void setBestKillStreak(int bestKillStreak) { this.bestKillStreak = bestKillStreak; }
    public int getCoins() { return coins; }
    public void setCoins(int coins) { this.coins = coins; }
}
