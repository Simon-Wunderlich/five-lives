package com.horse.Controllers;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.TeamColor;

import java.util.Map;
import java.util.Optional;

public class ScoreboardController {
    PlayerTeam green;
    PlayerTeam yellow;
    PlayerTeam red;
    ServerScoreboard scoreboard;

    public ScoreboardController(MinecraftServer server) {
        this.scoreboard = server.getScoreboard();

        green = scoreboard.getPlayerTeam("green");
        yellow = scoreboard.getPlayerTeam("yellow");
        red = scoreboard.getPlayerTeam("red");

        if (green == null)
            initTeams(scoreboard);
    }

    public void initTeams(ServerScoreboard scoreboard) {
        Map<String, TeamColor> teams = Map.of("green", TeamColor.GREEN, "yellow", TeamColor.YELLOW, "red", TeamColor.RED);

        for (var entry : teams.entrySet()) {
            PlayerTeam teamObj = scoreboard.addPlayerTeam(entry.getKey());
            teamObj.setColor(Optional.of(entry.getValue()));
        }
    }

    public void addToTeam(ServerPlayer player, String teamName) {
        PlayerTeam team = scoreboard.getPlayerTeam(teamName);
        if (team == null) {
            initTeams(scoreboard);
        }

        assert team != null;
        scoreboard.addPlayerToTeam(player.getScoreboardName(), team);
    }
}
