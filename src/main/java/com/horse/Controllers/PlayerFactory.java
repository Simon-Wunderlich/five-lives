package com.horse.Controllers;

import com.horse.Controllers.PlayerControllers.*;
import com.horse.Models.PlayerRecord;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class PlayerFactory {
    public PlayerController build(ServerPlayer player) {
        PlayerRecord playerRecord = PlayerDataController.initialiseData(player);
        return getController(playerRecord, player);
    }

    public PlayerController build(PlayerRecord playerRecord, MinecraftServer server) {
        ServerPlayer player = server.getPlayerList().getPlayer(playerRecord.id);
        return getController(playerRecord, player);
    }

    private PlayerController getController(PlayerRecord playerRecord, ServerPlayer player) {
        if (playerRecord.isTraitor)
            return new TraitorController(player, playerRecord);

        return switch (playerRecord.lifeStage) {
            case Red -> new RedPlayerController(player, playerRecord);
            case Green -> new GreenPlayerController(player, playerRecord);
            case Yellow -> new YellowPlayerController(player, playerRecord);
            case null -> null;
        };
    }
}
