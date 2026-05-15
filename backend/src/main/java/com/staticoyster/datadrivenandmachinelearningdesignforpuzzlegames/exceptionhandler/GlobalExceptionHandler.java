package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.exceptionhandler;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception.BoardSnapshotNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception.GameSessionNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception.LevelNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception.PlayerEventNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception.PlayerNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.exception.TrainingSampleNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(LevelNotFoundException.class)
    public ResponseEntity<String> handleLevelNotFound(LevelNotFoundException exception) {
        // Server logs:
        logger.warn(exception.getMessage());
        // Message to the client:
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Level not found.");
    }

    @ExceptionHandler(BoardSnapshotNotFoundException.class)
    public ResponseEntity<String> handleBoardSnapshotNotFound(BoardSnapshotNotFoundException exception) {
        logger.warn(exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Board snapshot not found.");
    }

    @ExceptionHandler(GameSessionNotFoundException.class)
    public ResponseEntity<String> handleGameSessionNotFound(GameSessionNotFoundException exception) {
        logger.warn(exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Game session not found.");
    }

    @ExceptionHandler(PlayerNotFoundException.class)
    public ResponseEntity<String> handlePlayerNotFound(PlayerNotFoundException exception) {
        logger.warn(exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Player not found.");
    }

    @ExceptionHandler(PlayerEventNotFoundException.class)
    public ResponseEntity<String> handlePlayerEventNotFound(PlayerEventNotFoundException exception) {
        logger.warn(exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Player event not found.");
    }

    @ExceptionHandler(TrainingSampleNotFoundException.class)
    public ResponseEntity<String> handleTrainingSampleNotFound(TrainingSampleNotFoundException exception) {
        logger.warn(exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Training sample not found.");
    }
}
