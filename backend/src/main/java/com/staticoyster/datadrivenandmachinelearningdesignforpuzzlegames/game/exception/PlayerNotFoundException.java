package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception;

public class PlayerNotFoundException extends RuntimeException {

    public PlayerNotFoundException(String playerId) {
        super("Player with player id: " + playerId + " is not found.");
    }

    public PlayerNotFoundException(int player) {
        super("Player with player number: " + player + " is not found.");
    }
}
