package com.horse.Controllers.PlayerControllers;

import com.horse.Controllers.PlayerDataController;
import com.horse.Models.PlayerRecord;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerPlayer;

public class TraitorController extends PlayerController {
    public TraitorController(ServerPlayer player, PlayerRecord playerRecord) {
        super(player, playerRecord);
    }
    public void onKill(PlayerController victim){
        playerRecord.isTraitor = false;
        player.connection.send(
                new ClientboundSetTitleTextPacket(
                        Component.literal("Cured!")
                )
        );
        player.connection.send(
                new ClientboundSetSubtitleTextPacket(
                        Component.literal("You are no longer a traitor")
                )
        );
        PlayerDataController.saveRecord(playerRecord);
    }
}
