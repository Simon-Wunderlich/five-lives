package com.horse.Controllers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.horse.Models.LifeStage;
import com.horse.Models.PlayerRecord;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PlayerDataController {
    private static final Logger log = LoggerFactory.getLogger(PlayerDataController.class);

    public static PlayerRecord initialiseData(ServerPlayer player) {
        String filePath = player.getStringUUID() + ".json";

        Path path = Paths.get(filePath);
        if (Files.exists(path)) {
            log.info("Reading data");
            return loadData(filePath);
        }
        else {
            log.info("Initialising user");
            return createRecord(path, player);
        }
    }

    public static void saveRecord(PlayerRecord record) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        String filePath = record.id + ".json";
        Path path = Paths.get(filePath);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            gson.toJson(record, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static PlayerRecord loadData(String filePath) {
        Gson gson = new Gson();
        try (FileReader fileReader = new FileReader(filePath);
             BufferedReader bufferedReader = new BufferedReader(fileReader)) {
            return gson.fromJson(bufferedReader, PlayerRecord.class);
        } catch (IOException e) {
            log.error("Error: ", e);
        }
        return null;
    }

    private static PlayerRecord createRecord(Path path, ServerPlayer player) {
        PlayerRecord record = new PlayerRecord();
        record.lives = 5;
        record.lifeStage = LifeStage.Green;
        record.num_missed_sessions = 0;
        record.playtime = 0;
        record.isTraitor = false;
        record.pendingRewards = 0;
        record.pendingPunishments = 0;
        record.pendingWarnings = 0;

        record.id = player.getStringUUID();
        record.username = player.getPlainTextName();

        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            gson.toJson(record, writer);
            return record;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
