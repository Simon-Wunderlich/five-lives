package com.horse.Controllers.PlayerControllers;

public class RedPlayerController extends PlayerTypeController {
    public RedPlayerController(PlayerController playerController) {
        super(playerController);
    }

    public String getTeamName() { return "red";}

    public void onKill(PlayerController victim){
        if (victim.getPlayerTypeController() instanceof GreenPlayerController)
            playerController.updateLives(1);
    }


}
