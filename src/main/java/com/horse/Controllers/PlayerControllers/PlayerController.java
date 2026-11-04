package com.horse.Controllers.PlayerControllers;

import com.horse.Controllers.PlayerDataController;
import com.horse.Models.LifeStage;
import com.horse.Models.PlayerRecord;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.UserBanList;
import net.minecraft.server.players.UserBanListEntry;

import java.util.Date;

public abstract class PlayerController {
    protected final ServerPlayer player;
    protected final PlayerRecord playerRecord;

    public PlayerController(ServerPlayer player, PlayerRecord playerRecord) {
        this.player = player;
        this.playerRecord = playerRecord;
    }

    public abstract void onKill(PlayerController victim);

    // TODO
    public boolean isSelfDefence(PlayerController other) { return false; }

    public void updateLives(int delta) {
        playerRecord.lives += delta;
        if (playerRecord.lives < 1) {
            ban();
        }
        LifeStage previousStage = playerRecord.lifeStage;

        determineLifeStage();

        PlayerDataController.saveRecord(playerRecord);

        if (playerRecord.lifeStage != previousStage){
            showLifeStageTitle();
        }
    }

    public void determineLifeStage() {
        if (playerRecord.lives >= 4)
            playerRecord.lifeStage = LifeStage.Green;
        else if (playerRecord.lives >= 2)
            playerRecord.lifeStage = LifeStage.Yellow;
        else
            playerRecord.lifeStage = LifeStage.Red;
    }

    public void showLifeStageTitle() {
        player.connection.send(
                new ClientboundSetTitleTextPacket(
                        Component.literal("You have " + playerRecord.lives + " lives remaining")
                )
        );
        player.connection.send(
                new ClientboundSetSubtitleTextPacket(
                        Component.literal("You are have a " + playerRecord.lifeStage.name().toLowerCase() + " name")
                                .withColor(
                                        playerRecord.lifeStage == LifeStage.Green
                                        ? TextColor.GREEN
                                        : playerRecord.lifeStage == LifeStage.Yellow
                                        ? TextColor.YELLOW
                                        : TextColor.RED
                                )
                )
        );
    }

    public void ban() {
        MinecraftServer server = player.createCommandSourceStack().getServer();

        UserBanList banList = server.getPlayerList().getBans();

        UserBanListEntry entry = new UserBanListEntry(
                player.nameAndId(),
                new Date(),
                "Mod/System",
                null,
                "You have run out of lives!"
        );

        banList.add(entry);

        player.connection.disconnect(
                net.minecraft.network.chat.Component.literal("You have run out of lives!")
        );
    }
}
