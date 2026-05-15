package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.controller;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.player.PlayerDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service.PlayerService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/player")
public class PlayerController {

    private final PlayerService playerService;
    private static final Logger logger = LoggerFactory.getLogger(PlayerController.class);

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/player-id/{playerId}")
    public ResponseEntity<PlayerDto> getPlayerByPlayerId(@Valid @PathVariable String playerId) {
        logger.debug("Received player id is: {}", playerId);
        PlayerDto dtoRequested = playerService.getPlayerByPlayerId(playerId);
        return ResponseEntity.ok(dtoRequested);
    }

    @GetMapping("/player/{player}")
    public ResponseEntity<PlayerDto> getPlayerByPlayer(@Valid @PathVariable int player) {
        logger.debug("Received player is: {}", player);
        PlayerDto dtoRequested = playerService.getPlayerByPlayer(player);
        return ResponseEntity.ok(dtoRequested);
    }
}
