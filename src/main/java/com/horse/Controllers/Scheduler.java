package com.horse.Controllers;

import com.horse.Models.ScheduledEvent;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class Scheduler {
    private int game_tick = 0;
    private final HashMap<Integer, ArrayList<ScheduledEvent>> events = new HashMap<>();
    private Scheduler() {}

    private static class Holder {
        private static final Scheduler INSTANCE = new Scheduler();
    }

    public static Scheduler getInstance() {
        return Holder.INSTANCE;
    }

    public void start() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            game_tick++;
            if (events.containsKey(game_tick))
                events.get(game_tick).forEach(callback ->
                        callback.callback.accept(server)
                );
        });
    }

    public UUID register(Consumer<MinecraftServer> callback, double time_mins){
        ScheduledEvent event = new ScheduledEvent();
        event.callback = callback;
        event.uuid = UUID.randomUUID();

        int ticks = (int)(time_mins * 60 * 20);
        if (!events.containsKey(ticks))
            events.put(ticks, new ArrayList<>());
        events.get(ticks).add(event);

        return event.uuid;
    }

    public UUID registerRecurring(Consumer<MinecraftServer> callback, double start_time_mins, double loop_time_mins){
        ScheduledEvent event = new ScheduledEvent();
        event.callback = callback;
        event.uuid = UUID.randomUUID();

        int ticks = (int)(start_time_mins * 60 * 20);
        while (ticks < 216000) {
            System.out.println("hello?");
            if (!events.containsKey(ticks))
                events.put(ticks, new ArrayList<>());
            events.get(ticks).add(event);
            ticks = (int) (ticks + loop_time_mins * 60 * 20);
        }
        return event.uuid;
    }

    public void unregister(UUID uuid) {
        events.forEach((_,v) -> v.forEach(g -> System.out.println(g.uuid)));
        events.replaceAll(
                (_, v) -> v.stream()
                        .filter(event -> event.uuid != uuid).collect(Collectors.toCollection(ArrayList::new)));
        events.forEach((_,v) -> v.forEach(g -> System.out.println(g.uuid)));
    }
}
