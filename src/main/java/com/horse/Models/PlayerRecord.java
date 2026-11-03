package com.horse.Models;

import java.time.LocalDate;

public class PlayerRecord {
    public int id;
    public String username;
    public int lives;
    public LifeStage lifeStage;
    public int num_missed_sessions;
    public LocalDate joinTime;
    public boolean isTraitor;
}
