package com.horse.Controllers.PlayerControllers;

import com.horse.Models.PlayerRecord;
import net.minecraft.server.level.ServerPlayer;

public class YellowPlayerController extends PlayerTypeController {
    public YellowPlayerController(PlayerController playerController) {
        super(playerController);
    }

    public void onKill(PlayerController victim){
        if (victim.getPlayerTypeController() instanceof TraitorController || victim.getPlayerTypeController() instanceof GreenPlayerController)
            return;
        playerController.updateLives(-1);
    }

    @Override
    public String getTeamName() {
        return "yellow";
    }
}
