package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception;

public class LevelNotFoundException extends RuntimeException {

    public LevelNotFoundException(String levelId) {
        super("Level with level id: " + levelId + " is not found.");
    }

    public LevelNotFoundException(int level) {
        super("Level with level number: " + level + " is not found.");
    }
}
