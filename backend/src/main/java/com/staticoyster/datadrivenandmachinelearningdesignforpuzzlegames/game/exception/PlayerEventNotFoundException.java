package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;

public class PlayerEventNotFoundException extends RuntimeException {
    public PlayerEventNotFoundException(String eventId) {
        super("The player event with event id: " + eventId + " is not found.");
    }

    public PlayerEventNotFoundException(PlayerEventType playerEventType) {
        super("The player event with Player Event Type: " + playerEventType + " is not found.");
    }
}
