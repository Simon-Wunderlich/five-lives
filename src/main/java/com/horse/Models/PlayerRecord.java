package com.horse.Models;

import java.util.ArrayList;
import java.util.List;

public class PlayerRecord {
    public String id;
    public String username;
    public int lives = 5;
    public LifeStage lifeStage = LifeStage.Green;
    public int num_missed_sessions = 0;
    public int playtime = 0;
    public int totalPlaytime = 0;
    public boolean isTraitor = false;
    public List<String> pendingRewards = new ArrayList<>();
    public int pendingPunishments = 0;
    public int pendingWarnings = 0;
    public boolean traitorChecked = false;

    public PlayerRecord() {}
}
