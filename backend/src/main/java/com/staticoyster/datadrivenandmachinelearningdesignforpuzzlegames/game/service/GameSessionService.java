package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.gamesession.GameSession;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.gamesession.GameSessionDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.gamesession.ImmutableGameSessionDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception.GameSessionNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.repository.GameSessionRepository;
import org.springframework.stereotype.Service;

@Service
public class GameSessionService {

    private final GameSessionRepository gameSessionRepository;

    public GameSessionService(GameSessionRepository gameSessionRepository) {
        this.gameSessionRepository = gameSessionRepository;
    }

    public GameSessionDto getGameSessionByGameSessionId(String gameSessionId) {
        return gameSessionRepository
                .findByGameSessionId(gameSessionId)
                .map(this::convertToGameSessionDto)
                .orElseThrow(() -> new GameSessionNotFoundException(gameSessionId));
    }

    public GameSessionDto convertToGameSessionDto(GameSession model) {
        return ImmutableGameSessionDto.builder()
                .gameSessionId(model.getGameSessionId())
                .playerId(model.getPlayerId())
                .levelId(model.getLevelId())
                .level(model.getLevel())
                .startTime(model.getStartTime())
                .endTime(model.getEndTime())
                .levelResult(model.getLevelResult())
                .totalMovesMade(model.getTotalMovesMade())
                .score(model.getScore())
                .build();
    }

    public GameSession convertToGameSession(GameSessionDto dto) {
        return GameSession.Builder.newBuilder()
                .withGameSessionId(dto.getGameSessionId())
                .withPlayerId(dto.getPlayerId())
                .withLevelId(dto.getLevelId())
                .withLevel(dto.getLevel())
                .withStartTime(dto.getStartTime())
                .withEndTime(dto.getEndTime())
                .withLevelResult(dto.getLevelResult())
                .withTotalMovesMade(dto.getTotalMovesMade())
                .withScore(dto.getScore())
                .build();
    }
}
