package com.horse;

import com.horse.Controllers.DeathController;
import com.horse.Controllers.PlayerController;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FiveLives implements ModInitializer {
	public static final String MOD_ID = "5-lives";

	@Override
	public void onInitialize() {
		ServerPlayerEvents.JOIN.register(PlayerController::new);
		new DeathController();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
