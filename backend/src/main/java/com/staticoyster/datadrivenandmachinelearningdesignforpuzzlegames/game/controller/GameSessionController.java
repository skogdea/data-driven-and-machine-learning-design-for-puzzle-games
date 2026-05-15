package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.controller;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.gamesession.GameSessionDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service.GameSessionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/game-session")
public class GameSessionController {

    private final GameSessionService gameSessionService;
    private static final Logger logger = LoggerFactory.getLogger(GameSessionController.class);

    public GameSessionController(GameSessionService gameSessionService) {
        this.gameSessionService = gameSessionService;
    }

    @GetMapping("/game-session-id/{gameSessionId}")
    public ResponseEntity<GameSessionDto> getGameSessionByGameSessionId(@Valid @PathVariable String gameSessionId) {
        logger.debug("Received game session id is: {}", gameSessionId);
        GameSessionDto dtoRequested = gameSessionService.getGameSessionByGameSessionId(gameSessionId);
        return ResponseEntity.ok(dtoRequested);
    }
}
