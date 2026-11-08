package com.horse;

import com.horse.Controllers.DeathController;
import com.horse.Controllers.IncentiveController;
import com.horse.Controllers.PlayerFactory;
import com.horse.Controllers.Scheduler;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.Identifier;

public class FiveLives implements ModInitializer {
	public static final String MOD_ID = "5-lives";

	@Override
	public void onInitialize() {
		DeathController deathController = new DeathController();
		deathController.register();

		Scheduler scheduler = Scheduler.getInstance();
		scheduler.start();

		ServerLifecycleEvents.SERVER_STOPPING.register(_ -> {
			IncentiveController incentiveController = new IncentiveController();
			incentiveController.shutdown();
		});

		ServerPlayerEvents.JOIN.register(player -> {
			PlayerFactory playerFactory = new PlayerFactory();
			playerFactory.build(player);
		});

	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
