package com.horse;

import com.horse.Controllers.*;
import com.horse.Controllers.PlayerControllers.PlayerController;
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
			PlayerController playerController  = new PlayerController(player);
			playerController.onJoin();
		});

		IncentiveController incentiveController = new IncentiveController();
		incentiveController.blockPlacingSpawnEgg();

		IncentiveDropsController incentiveDropsController = new IncentiveDropsController();
		incentiveDropsController.register();

		CommandController commandController = new CommandController();
		commandController.initialise();

		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			LifecycleController lifecycleController = new LifecycleController(server);
			lifecycleController.register(scheduler);
		});

	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
