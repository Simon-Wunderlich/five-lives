package com.horse.Models;

import net.minecraft.server.MinecraftServer;

import java.util.UUID;
import java.util.function.Consumer;

public class ScheduledEvent {
    public Consumer<MinecraftServer> callback;
    public UUID uuid;
}
