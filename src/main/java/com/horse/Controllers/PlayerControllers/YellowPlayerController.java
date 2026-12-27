package com.horse.Controllers.PlayerControllers;

public class YellowPlayerController extends PlayerTypeController {
    public YellowPlayerController(PlayerController playerController) {
        super(playerController);
    }

    public void onKill(PlayerController victim){
        if (victim.getPlayerTypeController() instanceof GreenPlayerController)
            return;
        if (playerController.isTraitor())
            return;
        playerController.updateLives(-1);
    }

    @Override
    public String getTeamName() {
        return "yellow";
    }
}
