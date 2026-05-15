package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.controller;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service.PlayerEventService;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/player-event")
public class PlayerEventController {

    private final PlayerEventService playerEventService;
    private static final Logger logger = LoggerFactory.getLogger(PlayerEventController.class);

    public PlayerEventController(PlayerEventService playerEventService) {
        this.playerEventService = playerEventService;
    }

    @GetMapping("/event-id/{eventId}")
    public ResponseEntity<PlayerEventDto> getPlayerEventByEventId(@Valid @PathVariable String eventId) {
        logger.debug("Received event id is: {}.", eventId);
        PlayerEventDto dtoRequested = playerEventService.getPlayerEventByEventId(eventId);
        return ResponseEntity.ok(dtoRequested);
    }

    @GetMapping("/game-session-id/{gameSessionId}")
    public ResponseEntity<List<PlayerEventDto>> getPlayerEventsByGameSessionIdOrderByTimestampAsc(
            @Valid @PathVariable String gameSessionId) {
        logger.debug("Received game session id is: {}", gameSessionId);
        List<PlayerEventDto> dtosRequested =
                playerEventService.getPlayerEventsByGameSessionIdOrderByTimestampAsc(gameSessionId);
        return ResponseEntity.ok(dtosRequested);
    }

    @GetMapping("/player-id/{playerId}")
    public ResponseEntity<List<PlayerEventDto>> getPlayerEventsByPlayerIdOrderByTimestampAsc(
            @Valid @PathVariable String playerId) {
        logger.debug("Received player id is: {}", playerId);
        List<PlayerEventDto> dtosRequested = playerEventService.getPlayerEventsByPlayerIdOrderByTimestampAsc(playerId);
        return ResponseEntity.ok(dtosRequested);
    }

    @GetMapping("/player-event-type/{playerEventType}")
    public ResponseEntity<PlayerEventDto> getPlayerEventByPlayerEventType(
            @Valid @PathVariable PlayerEventType playerEventType) {
        logger.debug("Received player event type is: {}", playerEventType);
        PlayerEventDto dtoRequested = playerEventService.getPlayerEventByPlayerEventType(playerEventType);
        return ResponseEntity.ok(dtoRequested);
    }

    @GetMapping("/level-id/{levelId}")
    public ResponseEntity<List<PlayerEventDto>> getPlayerEventsByLevelIdOrderByTimestampAsc(
            @Valid @PathVariable String levelId) {
        logger.debug("Received level id is: {}", levelId);
        List<PlayerEventDto> dtosRequested = playerEventService.getPlayerEventsByLevelIdOrderByTimestampAsc(levelId);
        return ResponseEntity.ok(dtosRequested);
    }

    @GetMapping("/level/{level}")
    public ResponseEntity<List<PlayerEventDto>> getPlayerEventsByLevelOrderByTimestampAsc(
            @Valid @PathVariable int level) {
        logger.debug("Received level is: {}", level);
        List<PlayerEventDto> dtosRequested = playerEventService.getPlayerEventsByLevelOrderByTimestampAsc(level);
        return ResponseEntity.ok(dtosRequested);
    }
}
