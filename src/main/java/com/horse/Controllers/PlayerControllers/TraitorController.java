package com.horse.Controllers.PlayerControllers;

import com.horse.Controllers.PlayerDataController;
import com.horse.Models.PlayerRecord;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerPlayer;

public class TraitorController extends PlayerController {
    public TraitorController(ServerPlayer player, PlayerRecord playerRecord) {
        super(player, playerRecord);
    }

    public void assign() {
        playerRecord.isTraitor = true;

        PlayerDataController.saveRecord(playerRecord);

        showTitle("You are a traitor!", TextColor.DARK_RED, 5, false);
        showTitle("You must kill 1 player before the end of the session or you will lose a life", TextColor.WHITE, 5, true);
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
