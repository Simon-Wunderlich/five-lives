package com.horse.Controllers;

import com.horse.Controllers.PlayerControllers.PlayerController;
import com.horse.Models.PlayerRecord;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.ItemLore;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class IncentiveController {
    private final int MAX_MISSED_SESSIONS = 2;

    public void blockPlacingSpawnEgg() {
        UseBlockCallback.EVENT.register((player, _, hand, _) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof SpawnEggItem) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, _, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof SpawnEggItem) {
                return InteractionResult.FAIL;
            }

            return InteractionResult.PASS;
        });
    }

    // Run at end of session
    public void shutdown() {
        Path dir = Path.of("");
        String glob = "*.json";

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, glob)) {
            for (Path entry : stream) {
                String filename = entry.getFileName().toString();
                try {
                    UUID.fromString(filename.replace(".json", ""));
                    PlayerRecord record = PlayerDataController.loadData(filename);
                    assert record != null;
                    judgePlaytime(record);
                }
                catch (Exception _){}
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void judgePlaytime(PlayerRecord player) {
        if (player.playtime < 60) {
            if (player.num_missed_sessions >= 2)
                player.pendingPunishments += 1;
            else
                player.pendingWarnings += 1;
            player.num_missed_sessions += 1;
            //TODO uncomment this guy
//            player.pendingRewards = 0;
        }
        else if (player.playtime > 120)
            player.pendingRewards += 1;

        if (player.isTraitor)
            player.pendingPunishments += 1;

        player.playtime = 0;
        PlayerDataController.saveRecord(player);
    }

    public void applyIncentives(PlayerController controller) {
        PlayerRecord record = controller.getPlayerRecord();

        System.out.println(record.pendingRewards + "hi");
        if (record.pendingRewards > 0)
            applyRewards(controller);

        if (record.pendingWarnings > 0)
            applyWarnings(controller, record);

        if (record.pendingPunishments > 0)
            applyPunishments(controller, record);

        record.pendingRewards = 0;
        record.pendingPunishments = 0;
        record.pendingWarnings = 0;
        record.isTraitor = false;
        PlayerDataController.saveRecord(record);
    }

    private void applyRewards(PlayerController controller) {
        System.out.println("REWARD FOR ME YAY");
        ItemStack item = new ItemStack(Items.CAMEL_SPAWN_EGG, 1);
        Component customName = Component.literal("Playtime bonus")
                .withStyle(ChatFormatting.GOLD)
                .withStyle(ChatFormatting.BOLD);
        item.set(DataComponents.CUSTOM_NAME, customName);
        ItemLore customLore = new ItemLore(List.of(Component.literal("Cash in at spawn to receive your reward")));
        item.set(DataComponents.LORE, customLore);
        controller.giveItems(item);
        System.out.println("REWARD FOR ME YAY3");

        MutableComponent chatMessage = Component.literal("You have received a ");
        chatMessage.append(Component.literal("playtime bonus")
                .withStyle(ChatFormatting.GOLD)
                .withStyle(ChatFormatting.BOLD));
        chatMessage.append(Component.literal(" for playing over 2 hours. Cash it in at spawn to claim your reward"));
        System.out.println("REWARD FOR ME YAY4");
        controller.sendMessage(chatMessage);
    }

    private void applyPunishments(PlayerController controller, PlayerRecord record) {
        controller.updateLives(-record.pendingPunishments);

        if (record.isTraitor) {
            controller.sendMessage(Component.literal("You have lost 1 life for failing to clear the traitor curse")
                    .withStyle(ChatFormatting.BOLD)
                    .withStyle(ChatFormatting.RED));
            record.pendingPunishments--;
        }

        if (record.pendingPunishments == 1)
            controller.sendMessage(Component.literal("You have lost 1 life for missing a session")
                    .withStyle(ChatFormatting.BOLD)
                    .withStyle(ChatFormatting.RED));
        else if (record.pendingPunishments > 1)
            controller.sendMessage(Component.literal("You have lost " + record.pendingPunishments + " lives for missing sessions")
                    .withStyle(ChatFormatting.BOLD)
                    .withStyle(ChatFormatting.RED));

        controller.sendMessage(Component.literal("You are a bad person")
                .withStyle(ChatFormatting.RED));
    }

    private void applyWarnings(PlayerController controller, PlayerRecord record) {
            controller.sendMessage(Component.literal("You have missed " + record.num_missed_sessions + " session" + (record.num_missed_sessions == 1 ? "" : "s"))
                    .withStyle(ChatFormatting.YELLOW));
            if (record.num_missed_sessions - MAX_MISSED_SESSIONS == 0) {
                controller.sendMessage(Component.literal("If you miss any more sessions you will lose a life")
                        .withStyle(ChatFormatting.YELLOW));
            }
            else
                controller.sendMessage(Component.literal("If you miss " + (MAX_MISSED_SESSIONS - record.num_missed_sessions) + " more session" + (MAX_MISSED_SESSIONS - record.num_missed_sessions == 1 ? "" : "s") + " you will lose a life")
                        .withStyle(ChatFormatting.YELLOW));
    }
}

