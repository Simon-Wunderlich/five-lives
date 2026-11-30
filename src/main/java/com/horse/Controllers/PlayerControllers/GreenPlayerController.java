package com.horse.Controllers.PlayerControllers;

import com.horse.Controllers.ScoreboardController;
import com.horse.Models.PlayerRecord;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public class GreenPlayerController extends PlayerTypeController {
    public GreenPlayerController(PlayerController playerController) {
        super(playerController);
    }

    public void onKill(PlayerController victim){
        if (victim.getPlayerTypeController() instanceof TraitorController)
            return;
        playerController.updateLives(-1);
    }
    public String getTeamName() {
        return "green";
    }
}
