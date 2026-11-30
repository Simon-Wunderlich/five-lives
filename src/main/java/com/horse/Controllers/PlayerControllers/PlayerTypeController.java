package com.horse.Controllers.PlayerControllers;

public abstract class PlayerTypeController {
    protected PlayerController playerController;


    public PlayerTypeController(PlayerController playerController) {
        this.playerController = playerController;
    }

    public abstract void onKill(PlayerController victim);

    public abstract String getTeamName();
}
