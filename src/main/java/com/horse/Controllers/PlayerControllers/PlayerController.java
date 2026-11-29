package com.horse.Controllers.PlayerControllers;

import com.horse.Controllers.IncentiveController;
import com.horse.Controllers.PlayerDataController;
import com.horse.Controllers.Scheduler;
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
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public abstract class PlayerController {
    protected final ServerPlayer player;
    protected final PlayerRecord playerRecord;

    public PlayerController(ServerPlayer player, PlayerRecord playerRecord) {
        this.player = player;
        this.playerRecord = playerRecord;

        IncentiveController incentiveController = new IncentiveController();
        incentiveController.applyIncentives(this);
    }

    public void registerPlaytimeEvent() {
        UUID playtimeTrackingUUID = Scheduler.getInstance().registerRecurring((_) -> incrementPlaytime(1), 1, 1);
        ServerPlayerEvents.LEAVE.register(_ -> Scheduler.getInstance().unregister(playtimeTrackingUUID));
    }

    public void registerTraitorEvent() {
        int traitorDelay = 1;
        if (playerRecord.playtime >= traitorDelay)
            return;
        UUID playtimeTrackingUUID = Scheduler.getInstance().register((_) -> determineTraitor(), traitorDelay);
        ServerPlayerEvents.LEAVE.register(_ -> Scheduler.getInstance().unregister(playtimeTrackingUUID));
    }

    public abstract void onKill(PlayerController victim);
    public PlayerRecord getPlayerRecord() {return playerRecord; }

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
        player.getInventory().add(stack);
    }

    public void sendMessage(Component component) {
        player.sendSystemMessage(component);
    }

    public void incrementPlaytime(int duration) {
        playerRecord.playtime += duration;
        PlayerDataController.saveRecord(playerRecord);
    }

    public void determineTraitor() {
        if (ThreadLocalRandom.current().nextInt(0, 11) != 5)
            return;

        System.out.println("DETERMINING TRAITOR");
        TraitorController traitorController = new TraitorController(player, playerRecord);
        traitorController.assign();
    }
}
