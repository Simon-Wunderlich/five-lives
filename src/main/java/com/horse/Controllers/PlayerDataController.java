package com.horse.Controllers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.horse.Models.PlayerRecord;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class PlayerDataController {
    private static final Logger log = LoggerFactory.getLogger(PlayerDataController.class);

    public static PlayerRecord initialiseData(ServerPlayer player) {
        initialiseDirectories();
        String filePath = "mods/data/users/" + player.getStringUUID() + ".json";

        Path path = Paths.get(filePath);
        if (Files.exists(path)) {
            log.info("Reading data");
            return loadData(filePath);
        }
        else {
            log.info("Initialising user");
            MinecraftServer server = player.level().getServer();
            CommandController commandController = new CommandController();
            String command = "/scoreboard players set " + player.getPlainTextName() + " lives 5";
            commandController.execute(command, server);
            return createRecord(path, player);
        }
    }

    private static void initialiseDirectories() {
        try{
            Files.createDirectories(Paths.get("mods/data/users"));
        }
        catch (Exception _) {}

    }

    public static void saveRecord(PlayerRecord record) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        String filePath = "mods/data/users/" + record.id + ".json";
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

    public static List<PlayerRecord> loadAllData() {
        Path dir = Path.of("mods/data/users");
        String glob = "*.json";
        List<PlayerRecord> playerRecords = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, glob)) {
            for (Path entry : stream) {
                String filename = entry.getFileName().toString();
                try {
                    UUID.fromString(filename.replace(".json", ""));
                    PlayerRecord record = PlayerDataController.loadData("mods/data/users/" +filename);
                    assert record != null;
                    playerRecords.add(record);
                }
                catch (Exception _){}
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return playerRecords;
    }

    private static int getModeLives() {
        List<PlayerRecord> playerRecords = loadAllData();
        Map<Integer, Integer> frequencies = new HashMap<>();
        for (PlayerRecord record : playerRecords) {
            if (!frequencies.containsKey(record.lives))
                frequencies.put(record.lives, 0);
            frequencies.put(record.lives, frequencies.get(record.lives) + 1);
        }
        Map.Entry<Integer, Integer> modeLife = Map.entry(5,0);
        for (Map.Entry<Integer, Integer> entry : frequencies.entrySet()) {
            if (entry.getValue() > modeLife.getValue())
                modeLife = entry;
            else if (entry.getValue().equals(modeLife.getValue()) && entry.getKey() > modeLife.getKey())
                modeLife = entry;
        }
        return modeLife.getKey();
    }

    private static PlayerRecord createRecord(Path path, ServerPlayer player) {
        PlayerRecord record = new PlayerRecord();

        record.lives = getModeLives();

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
