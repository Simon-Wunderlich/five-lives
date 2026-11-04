package com.horse.Controllers.PlayerControllers;

import com.horse.Models.PlayerRecord;
import net.minecraft.server.level.ServerPlayer;

public class GreenPlayerController extends PlayerController {
    public GreenPlayerController(ServerPlayer player, PlayerRecord playerRecord) {
        super(player, playerRecord);
    }
    public void onKill(PlayerController victim){
        if (isSelfDefence(victim) || victim instanceof TraitorController)
            return;
        updateLives(-1);
    }
}
