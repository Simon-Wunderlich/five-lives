package com.horse.Models;

public class PlayerRecord {
    public String id;
    public String username;
    public int lives = 5;
    public LifeStage lifeStage = LifeStage.Green;
    public int num_missed_sessions = 0;
    public int playtime = 0;
    public boolean isTraitor = false;
    public int pendingRewards = 0;
    public int pendingPunishments = 0;
    public int pendingWarnings = 0;

    public PlayerRecord() {}
}
