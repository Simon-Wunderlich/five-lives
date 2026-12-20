package com.horse.Controllers.PlayerControllers;

public class YellowPlayerController extends PlayerTypeController {
    public YellowPlayerController(PlayerController playerController) {
        super(playerController);
    }

    public void onKill(PlayerController victim){
        if (victim.isTraitor() || victim.getPlayerTypeController() instanceof GreenPlayerController)
            return;
        playerController.updateLives(-1);
    }

    @Override
    public String getTeamName() {
        return "yellow";
    }
}
