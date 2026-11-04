package com.horse;

import com.horse.Controllers.DeathController;
import com.horse.Controllers.PlayerFactory;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.resources.Identifier;

public class FiveLives implements ModInitializer {
	public static final String MOD_ID = "5-lives";

	@Override
	public void onInitialize() {
		ServerPlayerEvents.JOIN.register(player -> {
			PlayerFactory playerFactory = new PlayerFactory();
			playerFactory.build(player);
		});
		new DeathController();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
