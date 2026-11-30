package com.horse.Controllers.PlayerControllers;

import com.horse.Controllers.*;
import com.horse.Models.LifeStage;
import com.horse.Models.PlayerRecord;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.UserBanList;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.item.ItemStack;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class PlayerController {
    protected final ServerPlayer player;
    protected final PlayerRecord playerRecord;
    private PlayerTypeController playerTypeController;

    public PlayerTypeController getPlayerTypeController() {
        return playerTypeController;
    }
    public PlayerController(ServerPlayer player) {
        this.player = player;
        this.playerRecord = PlayerDataController.initialiseData(player);
        System.out.println(playerRecord.username + ": " + playerRecord.pendingRewards);
        initialise();
    }

    public void initialise() {
        PlayerFactory playerFactory = new PlayerFactory();
        this.playerTypeController = playerFactory.build(playerRecord, this);
    }

    public void onJoin() {
        IncentiveController incentiveController = new IncentiveController();
        incentiveController.applyIncentives(this);

        registerPlaytimeEvent();
        registerTraitorEvent();
    }

    public void registerPlaytimeEvent() {
        UUID playtimeTrackingUUID = Scheduler.getInstance().registerRecurring((_) -> incrementPlaytime(1), 1, 1);
        ServerPlayerEvents.LEAVE.register(_ -> Scheduler.getInstance().unregister(playtimeTrackingUUID));
    }

    public void registerTraitorEvent() {
        int traitorDelay = 10;
        if (playerRecord.playtime >= traitorDelay)
            return;
        UUID playtimeTrackingUUID = Scheduler.getInstance().register((_) -> determineTraitor(true), traitorDelay);
        ServerPlayerEvents.LEAVE.register(_ -> Scheduler.getInstance().unregister(playtimeTrackingUUID));
    }

    public void onKill(PlayerController victim) {
        playerTypeController.onKill(victim);
    }
    public PlayerRecord getPlayerRecord() {return playerRecord; }

    public void assignNameColour() {
        MinecraftServer server = player.level().getServer();

        ScoreboardController scoreboardController = new ScoreboardController(server);
        String teamName = playerTypeController.getTeamName();
        scoreboardController.addToTeam(player, teamName);
    }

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

        PlayerFactory playerFactory = new PlayerFactory();
        this.playerTypeController = playerFactory.build(playerRecord, this);
        assignNameColour();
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

    public void showTitle(String text, TextColor colour, int duration, boolean isSubtitle) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, duration * 20, 10));
        if (!isSubtitle) {
            player.connection.send(
                    new ClientboundSetTitleTextPacket(Component.literal(text).withColor(colour))
            );
        }
        else {
            player.connection.send(
                    new ClientboundSetSubtitleTextPacket(Component.literal(text).withColor(colour))
            );
        }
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

    public void giveItems(ItemStack stack) {
        System.out.println("REWARD FOR ME YAY2");
        player.getInventory().add(stack);
    }

    public void sendMessage(Component component) {
        player.sendSystemMessage(component);
    }

    public void incrementPlaytime(int duration) {
        playerRecord.playtime += duration;
        PlayerDataController.saveRecord(playerRecord);
    }

    public void determineTraitor(boolean random) {
        if (random && ThreadLocalRandom.current().nextInt(0, 11) != 5)
            return;

        TraitorController traitorController = new TraitorController(playerTypeController.getTeamName(), this);
        traitorController.assign();
        this.playerTypeController = traitorController;
    }
}
