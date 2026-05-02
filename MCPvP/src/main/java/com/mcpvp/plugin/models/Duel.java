package com.mcpvp.plugin.models;

import org.bukkit.entity.Player;

import java.util.UUID;

public class Duel {

    private final UUID id;
    private final UUID player1;
    private final UUID player2;
    private final String kitName;
    private DuelState state;
    private UUID winner;
    private UUID loser;
    private long startTime;

    public Duel(UUID player1, UUID player2, String kitName) {
        this.id = UUID.randomUUID();
        this.player1 = player1;
        this.player2 = player2;
        this.kitName = kitName;
        this.state = DuelState.WAITING;
        this.startTime = System.currentTimeMillis();
    }

    public UUID getId() { return id; }
    public UUID getPlayer1() { return player1; }
    public UUID getPlayer2() { return player2; }
    public String getKitName() { return kitName; }
    public DuelState getState() { return state; }
    public void setState(DuelState state) { this.state = state; }
    public UUID getWinner() { return winner; }
    public UUID getLoser() { return loser; }
    public long getStartTime() { return startTime; }

    public void setWinner(UUID winner) {
        this.winner = winner;
        this.loser = winner.equals(player1) ? player2 : player1;
    }

    public boolean hasPlayer(UUID uuid) {
        return player1.equals(uuid) || player2.equals(uuid);
    }

    public UUID getOpponent(UUID uuid) {
        return player1.equals(uuid) ? player2 : player1;
    }

    public long getDurationSeconds() {
        return (System.currentTimeMillis() - startTime) / 1000;
    }
}
