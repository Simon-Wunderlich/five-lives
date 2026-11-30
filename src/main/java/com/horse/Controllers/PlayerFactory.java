package com.horse.Controllers;

import com.horse.Controllers.PlayerControllers.*;
import com.horse.Models.PlayerRecord;

public class PlayerFactory {
    public PlayerTypeController build(PlayerRecord playerRecord, PlayerController playerController) {
        if (playerRecord.isTraitor)
            return new TraitorController(playerRecord.lifeStage.toString().toLowerCase(), playerController);

        return switch (playerRecord.lifeStage) {
            case Red -> new RedPlayerController(playerController);
            case Green -> new GreenPlayerController(playerController);
            case Yellow -> new YellowPlayerController(playerController);
        };
    }
}
