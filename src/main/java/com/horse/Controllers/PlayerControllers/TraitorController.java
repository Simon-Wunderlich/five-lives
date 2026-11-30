package com.horse.Controllers.PlayerControllers;

import com.horse.Controllers.PlayerDataController;
import com.horse.Models.PlayerRecord;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerPlayer;

public class TraitorController extends PlayerTypeController {
    private final String team;
    public TraitorController(String team, PlayerController playerController) {
        this.team = team;
        super(playerController);
    }

    public void assign() {
        playerController.playerRecord.isTraitor = true;

        PlayerDataController.saveRecord(playerController.playerRecord);

        playerController.showTitle("You are a traitor!", TextColor.DARK_RED, 5, false);
        playerController.showTitle("You must kill 1 player before the end of the session or you will lose a life", TextColor.WHITE, 5, true);
    }

    public void onKill(PlayerController victim){
        playerController.playerRecord.isTraitor = false;
        playerController.player.connection.send(
                new ClientboundSetTitleTextPacket(
                        Component.literal("Cured!")
                )
        );
        playerController.player.connection.send(
                new ClientboundSetSubtitleTextPacket(
                        Component.literal("You are no longer a traitor")
                )
        );
        PlayerDataController.saveRecord(playerController.playerRecord);
    }

    public String getTeamName() {
        return team;
    }
}
