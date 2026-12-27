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

import java.util.List;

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
        List<PlayerRecord> playerRecords = PlayerDataController.loadAllData();
        for(PlayerRecord record : playerRecords) {
            System.out.println(record.username);
            judgePlaytime(record);
        }
    }

    private void judgePlaytime(PlayerRecord player) {
        player.totalPlaytime += player.playtime;
        if (player.playtime < 45) {
            if (player.num_missed_sessions >= 2)
                player.pendingPunishments += 1;
            else
                player.pendingWarnings += 1;
            player.num_missed_sessions += 1;
            player.pendingRewards.clear();
        }
        else if (player.playtime >= 120)
            player.pendingRewards.add(calculateRewardTier(player));

        if (player.isTraitor)
            player.pendingPunishments += 1;

        player.playtime = 0;
        player.traitorChecked = false;
        PlayerDataController.saveRecord(player);
    }

    private String calculateRewardTier(PlayerRecord player) {
        if (player.totalPlaytime < 5 * 60)
            return "I";
        if (player.totalPlaytime < 10 * 60)
            return "II";
        return "III";
    }

    public void applyIncentives(PlayerController controller) {
        PlayerRecord record = controller.getPlayerRecord();
        if (record.lives > 0) {
            for (String tier : record.pendingRewards) {
                applyRewards(controller, tier);
            }

            if (record.pendingWarnings > 0)
                applyWarnings(controller, record);

            if (record.pendingPunishments > 0)
                applyPunishments(controller, record);
        }

        record.pendingRewards.clear();
        record.pendingPunishments = 0;
        record.pendingWarnings = 0;
        record.isTraitor = false;
        PlayerDataController.saveRecord(record);
    }

    private void applyRewards(PlayerController controller, String tier) {
        ItemStack item = new ItemStack(Items.TRIAL_KEY, 1);
        Component customName = Component.literal(ChatFormatting.stripFormatting("Playtime Reward Key"))
                .withStyle(style -> style.withItalic(false))
                .withStyle(ChatFormatting.YELLOW);
        item.set(DataComponents.CUSTOM_NAME, customName);
        ItemLore customLore = new ItemLore(List.of(Component.literal("Tier " + tier)
                .withStyle(style -> style.withItalic(false))
                .withStyle(ChatFormatting.GRAY)));
        item.set(DataComponents.LORE, customLore);
        controller.giveItems(item);

        MutableComponent chatMessage = Component.literal("You have received a ");
        chatMessage.append(Component.literal("playtime bonus")
                .withStyle(ChatFormatting.GOLD)
                .withStyle(ChatFormatting.BOLD));
        chatMessage.append(Component.literal(" for playing over 2 hours. Cash it in at spawn to claim your reward"));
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

