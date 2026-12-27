package com.horse.Controllers.PlayerControllers;

public class GreenPlayerController extends PlayerTypeController {
    public GreenPlayerController(PlayerController playerController) {
        super(playerController);
    }

    public void onKill(PlayerController victim){
        if (playerController.isTraitor())
            return;
        playerController.updateLives(-1);
    }
    public String getTeamName() {
        return "green";
    }
}
