package com.horse.Controllers.PlayerControllers;

import com.horse.Models.PlayerRecord;
import net.minecraft.server.level.ServerPlayer;

public class TraitorPlayerController extends PlayerController {
    public TraitorPlayerController(ServerPlayer player, PlayerRecord playerRecord) {
        super(player, playerRecord);
    }
    public void onKill(PlayerController victim){}
}
