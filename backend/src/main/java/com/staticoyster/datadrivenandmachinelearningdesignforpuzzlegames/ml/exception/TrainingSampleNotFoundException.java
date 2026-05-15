package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.exception;

public class TrainingSampleNotFoundException extends RuntimeException {

    private TrainingSampleNotFoundException(String message) {
        super(message);
    }

    public static TrainingSampleNotFoundException byGameSessionId(String gameSessionId) {
        return new TrainingSampleNotFoundException(
                "The training sample with game session id: " + gameSessionId + " is not found.");
    }

    public static TrainingSampleNotFoundException byLevel(int level) {
        return new TrainingSampleNotFoundException(
                "The training sample with level number: " + level + " is not found.");
    }
}
