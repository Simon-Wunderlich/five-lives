package com.horse.Controllers;

import com.horse.Controllers.PlayerControllers.PlayerController;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class DeathController {
    public DeathController() {
        ServerLivingEntityEvents.AFTER_DEATH.register(this::onDeath);
        ServerPlayerEvents.AFTER_RESPAWN.register(this::onRespawn);
    }

    private void onRespawn(ServerPlayer player, ServerPlayer player1, boolean b) {
        PlayerFactory playerFactory = new PlayerFactory();
        PlayerController deadPlayerController = playerFactory.build(player);
        deadPlayerController.showLifeStageTitle();

    }

    public void onDeath(LivingEntity entity, DamageSource damageSource) {
        if (!(entity instanceof Player))
            return;
        PlayerFactory playerFactory = new PlayerFactory();
        PlayerController deadPlayerController = playerFactory.build((ServerPlayer)entity);

        deadPlayerController.updateLives(-1);
        if (!(damageSource.getEntity() instanceof Player))
            return;

        PlayerController killerPlayerController = playerFactory.build((ServerPlayer)damageSource.getEntity());
        killerPlayerController.onKill(deadPlayerController);
    }
}
