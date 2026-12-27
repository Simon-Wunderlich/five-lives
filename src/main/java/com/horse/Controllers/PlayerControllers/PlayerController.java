package com.horse.Controllers.PlayerControllers;

import com.horse.Controllers.*;
import com.horse.Models.LifeStage;
import com.horse.Models.PlayerRecord;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class PlayerController {
    protected final ServerPlayer player;
    protected PlayerRecord playerRecord;
    private PlayerTypeController playerTypeController;

    public PlayerTypeController getPlayerTypeController() {
        return playerTypeController;
    }
    public boolean isTraitor() { return playerTypeController instanceof TraitorController; }
    public PlayerController(ServerPlayer player) {
        this.player = player;
        this.playerRecord = PlayerDataController.initialiseData(player);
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
        determineLifeStage();
        assignNameColour();
    }

    public void registerPlaytimeEvent() {
        UUID playtimeTrackingUUID = Scheduler.getInstance().registerRecurring((_) -> incrementPlaytime(1), 1, 1);
        ServerPlayerEvents.LEAVE.register(_ -> Scheduler.getInstance().unregister(playtimeTrackingUUID));
    }

    public void registerTraitorEvent() {
        int traitorDelay = 30;
        if (playerRecord.traitorChecked)
            return;
        if (Scheduler.getInstance().getGame_tick() < traitorDelay * 60 * 20) {
            UUID uuid = Scheduler.getInstance().register((_) -> determineTraitor(true), traitorDelay);
            ServerPlayerEvents.LEAVE.register(_ -> Scheduler.getInstance().unregister(uuid));
        }
        else
            determineTraitor(true);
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

        MinecraftServer server = player.level().getServer();
        CommandController commandController = new CommandController();
        String command = "/scoreboard players set " + playerRecord.username + " lives " + playerRecord.lives;
        commandController.execute(command, server);

    }

    public void determineLifeStage() {
        if (playerRecord.lives >= 4) {
            playerRecord.lifeStage = LifeStage.Green;
            playerTypeController = new GreenPlayerController(this);
        }
        else if (playerRecord.lives >= 2) {
            playerRecord.lifeStage = LifeStage.Yellow;
            playerTypeController = new YellowPlayerController(this);
        }
        else {
            playerRecord.lifeStage = LifeStage.Red;
            playerTypeController = new RedPlayerController(this);
        }

        PlayerDataController.saveRecord(playerRecord);
    }

    public void showLifeStageTitle() {
        player.connection.send(
                new ClientboundSetTitleTextPacket(
                        Component.literal(playerRecord.lives + " lives left")
                )
        );
        player.connection.send(
                new ClientboundSetSubtitleTextPacket(
                        Component.literal("You have a " + playerRecord.lifeStage.name().toLowerCase() + " name")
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
        player.setGameMode(GameType.SPECTATOR);

        server.getPlayerList().broadcastSystemMessage(Component.literal(playerRecord.username + " has run out of lives!")
                .withStyle(ChatFormatting.BOLD)
                .withStyle(ChatFormatting.RED), false);
    }

    public void giveItems(ItemStack stack) {
        player.getInventory().add(stack);
    }

    public void sendMessage(Component component) {
        player.sendSystemMessage(component);
    }

    public void incrementPlaytime(int duration) {
        this.playerRecord = PlayerDataController.initialiseData(player);
        playerRecord.playtime += duration;
        PlayerDataController.saveRecord(playerRecord);
    }

    public void determineTraitor(boolean random) {
        if (isTraitor())
            return;
        this.playerRecord = PlayerDataController.initialiseData(player);
        if (playerRecord.lives < 1)
            return;
        if (random && ThreadLocalRandom.current().nextInt(0, 11) != 5)
        {
            showTitle("You are NOT a traitor :D", TextColor.GREEN, 5, false);
            return;
        }

        playerRecord.traitorChecked = true;
        TraitorController traitorController = new TraitorController(playerTypeController.getTeamName(), this);
        traitorController.assign();
        this.playerTypeController = traitorController;
        PlayerDataController.saveRecord(playerRecord);
    }

    public MinecraftServer getServer() {
        return player.level().getServer();
    }
}
