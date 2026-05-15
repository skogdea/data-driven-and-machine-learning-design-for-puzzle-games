package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception;

public class BoardSnapshotNotFoundException extends RuntimeException {

    public BoardSnapshotNotFoundException(String boardSnapshotId) {
        super("The board snapshot with snapshot id: " + boardSnapshotId + " is not found.");
    }
}
