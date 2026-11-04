package com.horse.Controllers.PlayerControllers;

import com.horse.Models.PlayerRecord;
import net.minecraft.server.level.ServerPlayer;

public class YellowPlayerController extends PlayerController {
    public YellowPlayerController(ServerPlayer player, PlayerRecord playerRecord) {
        super(player, playerRecord);
    }
    public void onKill(PlayerController victim){
        if (isSelfDefence(victim))
            return;
        if (victim instanceof TraitorController || victim instanceof GreenPlayerController)
            return;
        updateLives(-1);
    }
}
