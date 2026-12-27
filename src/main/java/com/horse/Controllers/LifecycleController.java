package com.horse.Controllers;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.horse.Models.PlayerRecord;
import net.minecraft.server.MinecraftServer;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class LifecycleController {
    private MinecraftServer server;

    public LifecycleController(MinecraftServer server) {
        this.server = server;
    }

    public void register(Scheduler scheduler) {
        float total_run_hours = 4 / 60f;
        scheduler.registerRecurring((_) -> whitelistUsers(), 0, 1);
        scheduler.registerRecurring((_) -> respawnVaults(), 0, 1);

        scheduler.register((_) -> halfwayMessage(), total_run_hours * 30);
        scheduler.register((_) -> oneHourMessage(), (total_run_hours-1) * 60);
        scheduler.register((_) -> tenMinsMessage(), total_run_hours * 60 - 10);
        scheduler.register((_) -> tenSecondsMessage(), total_run_hours * 60 - 10 / 60f);
    }

    private void whitelistUsers() {
        String filePath = "mods/data/whitelist_queue.json";
        Type listType = new TypeToken<ArrayList<String>>(){}.getType();
        Gson gson = new Gson();

        ArrayList<String> users = new ArrayList<>();

        try (FileReader fileReader = new FileReader(filePath);
             BufferedReader bufferedReader = new BufferedReader(fileReader)) {
            users = gson.fromJson(bufferedReader, listType);
        } catch (IOException _) {
        }

        CommandController commandController = new CommandController();
        for (String user : users) {
            String command = "/whitelist add " + user;
            commandController.execute(command, server);
        }

        try {
            FileWriter myWriter = new FileWriter(filePath);
            myWriter.write("[]");
            myWriter.close();
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }

    private void respawnVaults() {
        ArrayList<String> commands = new ArrayList<>(List.of(
                "/setblock -72 120 21 minecraft:vault{config:{key_item:{id:\"minecraft:trial_key\",count:1,components:{\"minecraft:custom_name\":[{text:\"Playtime Reward Key\",italic:false,color:\"yellow\"}],\"minecraft:lore\":[[{text:\"Tier III\",italic:false,color:\"gray\"}]]}}}}",
                "/setblock -72 119 22 minecraft:vault{config:{key_item:{id:\"minecraft:trial_key\",count:1,components:{\"minecraft:custom_name\":[{text:\"Playtime Reward Key\",italic:false,color:\"yellow\"}],\"minecraft:lore\":[[{text:\"Tier II\",italic:false,color:\"gray\"}]]}}}}",
                "/setblock -72 119 20 minecraft:vault{config:{key_item:{id:\"minecraft:trial_key\",count:1,components:{\"minecraft:custom_name\":[{text:\"Playtime Reward Key\",italic:false,color:\"yellow\"}],\"minecraft:lore\":[[{text:\"Tier I\",italic:false,color:\"gray\"}]]}}}}",
                "/setblock -71 120 21 minecraft:cyan_candle[candles=3,lit=true]",
                "/setblock -71 119 22 minecraft:cyan_candle[candles=2,lit=true]",
                "/setblock -71 119 20 minecraft:cyan_candle[candles=1,lit=true]",
                "/setblock -71 120 21 minecraft:cyan_candle[candles=3,lit=true]"
        ));

        CommandController commandController = new CommandController();

        for (String command : commands) {
            commandController.execute(command, server);
        }
    }

    private void halfwayMessage() {
        CommandController commandController = new CommandController();
        commandController.execute("/title @a title \"2 hours remaining\"", server);
    }

    private void oneHourMessage() {
        CommandController commandController = new CommandController();
        commandController.execute("/title @a title \"1 hour remaining\"", server);
    }

    private void tenMinsMessage() {
        CommandController commandController = new CommandController();
        commandController.execute("/title @a title \"10 mins remaining\"", server);
    }

    private void tenSecondsMessage() {
        CommandController commandController = new CommandController();
        for(int i = 0; i < 10; i++) {
            commandController.execute("/title @a title '" + (10-i) + "'", server);
            try {
                Thread.sleep(1000);
            } catch (Exception _){}
        }
        server.halt(false);
    }
}
