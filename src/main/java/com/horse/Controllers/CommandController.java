package com.horse.Controllers;

import com.horse.Controllers.PlayerControllers.PlayerController;
import com.horse.Models.PlayerRecord;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import javax.swing.text.html.parser.Entity;
import java.util.List;

public class CommandController {
    public void initialise() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
            dispatcher.register(
                    Commands.literal("gift_life")
                            .then(Commands.argument("name", EntityArgument.player())
                            .executes(this::gift_life))
            );
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
            dispatcher.register(
                    Commands.literal("assign_traitor")
                            .then(Commands.argument("traitor", EntityArgument.player())
                            .executes(this::assign_traitor))
            );
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
            dispatcher.register(
                    Commands.literal("simulate_session")
                            .executes(this::simulate_session)
            );
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
            dispatcher.register(
                    Commands.literal("set_playtime")
                            .then(Commands.argument("player", EntityArgument.player())
                                    .then(Commands.argument("minutes", IntegerArgumentType.integer())
                                    .executes(this::set_playtime))
            ));
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
            dispatcher.register(
                    Commands.literal("set_lives")
                            .then(Commands.argument("name", EntityArgument.player())
                                    .then(Commands.argument("lives", IntegerArgumentType.integer())
                                    .executes(this::set_life))
            ));
        });
    }

    public int gift_life(CommandContext<CommandSourceStack> context) {
        ServerPlayer beneficiary;
        try {
            beneficiary = EntityArgument.getPlayer(context, "name");
        }
        catch (Exception e) {
            context.getSource().sendFailure(
                    Component.literal("Player doesn't exist!")
            );
            return 0;
        }

        ServerPlayer player = context.getSource().getPlayer();

        PlayerController beneficiaryController = new PlayerController(beneficiary);
        PlayerController playerController = new PlayerController(player);

        if (beneficiaryController.getPlayerRecord().lives == 0) {
            context.getSource().sendFailure(
                    Component.literal("Player is already dead!")
            );
            return 0;
        }

        if (playerController.getPlayerRecord().lives == 0) {
            context.getSource().sendFailure(
                    Component.literal("You are already dead!")
            );
            return 0;
        }

        if (beneficiary.getUUID() == player.getUUID()) {
            context.getSource().sendFailure(
                    Component.literal("You can't give yourself a life!")
            );
            return 0;
        }

        playerController.updateLives(-1);
        beneficiaryController.updateLives(1);

        return Command.SINGLE_SUCCESS;
    }

    public int set_life(CommandContext<CommandSourceStack> context) {
        ServerPlayer beneficiary;
        try {
            beneficiary = EntityArgument.getPlayer(context, "name");
        }
        catch (Exception e) {
            context.getSource().sendFailure(
                    Component.literal("Player doesn't exist!")
            );
            return 0;
        }

        PlayerController beneficiaryController = new PlayerController(beneficiary);

        int lives = IntegerArgumentType.getInteger(context, "lives");
        int deltaLives = lives - beneficiaryController.getPlayerRecord().lives;

        beneficiaryController.updateLives(deltaLives);

        return Command.SINGLE_SUCCESS;
    }


    public int assign_traitor(CommandContext<CommandSourceStack> context) {
        ServerPlayer traitor;
        try {
            traitor = EntityArgument.getPlayer(context, "traitor");
        }
        catch (Exception e) {
            context.getSource().sendFailure(
                    Component.literal("Player doesn't exist!")
            );
            return 0;
        }

        PlayerController playerController = new PlayerController(traitor);
        playerController.determineTraitor(false);

        context.getSource().sendSuccess(
                () -> Component.literal(playerController.getPlayerRecord().username + " has been made a traitor"),
                false
        );
        return 1;
    }

    public int simulate_session(CommandContext<CommandSourceStack> context) {
        IncentiveController incentiveController = new IncentiveController();
        incentiveController.shutdown();

        List<ServerPlayer> players = context.getSource().getServer().getPlayerList().getPlayers();
        for (ServerPlayer player : players) {
            PlayerController playerController = new PlayerController(player);
            incentiveController.applyIncentives(playerController);
        }

        return 1;
    }

    public int set_playtime(CommandContext<CommandSourceStack> context) {
        ServerPlayer player;
        try {
            player = EntityArgument.getPlayer(context, "player");
        }
        catch (Exception e) {
            context.getSource().sendFailure(
                    Component.literal("Player doesn't exist!")
            );
            return 0;
        }

        int playtime = IntegerArgumentType.getInteger(context, "minutes");

        PlayerController playerController = new PlayerController(player);
        PlayerRecord playerRecord = playerController.getPlayerRecord();
        playerRecord.playtime = playtime;
        PlayerDataController.saveRecord(playerRecord);

        context.getSource().sendSuccess(
                () -> Component.literal("Playtime set to " + playtime + " minutes"),
                false
        );
        return 1;
    }

    public void execute(String command, MinecraftServer server) {
        Commands commands = server.getCommands();
        CommandSourceStack source = server.createCommandSourceStack();

        commands.performPrefixedCommand(source, command);
    }
}
