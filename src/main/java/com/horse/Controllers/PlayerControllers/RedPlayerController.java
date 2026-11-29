package com.horse.Controllers.PlayerControllers;

import com.horse.Models.PlayerRecord;
import net.minecraft.server.level.ServerPlayer;

public class RedPlayerController extends PlayerController {

    public RedPlayerController(ServerPlayer player, PlayerRecord playerRecord) {
        super(player, playerRecord);
    }
    public void onKill(PlayerController victim){
        updateLives(1);
    }
}
