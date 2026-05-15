package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception;

public class GameSessionNotFoundException extends RuntimeException {

    public GameSessionNotFoundException(String gameSessionId) {
        super("GameSession with game session id: " + gameSessionId + " is not found.");
    }
}
