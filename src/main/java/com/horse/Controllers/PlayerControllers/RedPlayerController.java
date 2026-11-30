package com.horse.Controllers.PlayerControllers;

import com.horse.Models.PlayerRecord;
import net.minecraft.server.level.ServerPlayer;

public class RedPlayerController extends PlayerTypeController {
    public RedPlayerController(PlayerController playerController) {
        super(playerController);
    }

    public String getTeamName() { return "red";}

    public void onKill(PlayerController victim){
        playerController.updateLives(1);
    }


}
