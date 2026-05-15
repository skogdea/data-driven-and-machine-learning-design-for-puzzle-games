package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.ImmutablePlayerEventDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEvent;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception.PlayerEventNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.repository.PlayerEventRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PlayerEventService {

    private final PlayerEventRepository playerEventRepository;

    public PlayerEventService(PlayerEventRepository playerEventRepository) {
        this.playerEventRepository = playerEventRepository;
    }

    public PlayerEventDto getPlayerEventByEventId(String eventId) {
        return playerEventRepository
                .findByEventId(eventId)
                .map(this::convertToPlayerEventDto)
                .orElseThrow(() -> new PlayerEventNotFoundException(eventId));
    }

    public List<PlayerEventDto> getPlayerEventsByGameSessionIdOrderByTimestampAsc(String gameSessionId) {
        return playerEventRepository.findByPlayerIdOrderByTimestampAsc(gameSessionId).stream()
                .map(this::convertToPlayerEventDto)
                .toList();
    }

    public List<PlayerEventDto> getPlayerEventsByPlayerIdOrderByTimestampAsc(String playerId) {
        return playerEventRepository.findByPlayerIdOrderByTimestampAsc(playerId).stream()
                .map(this::convertToPlayerEventDto)
                .toList();
    }

    public PlayerEventDto getPlayerEventByPlayerEventType(PlayerEventType playerEventType) {
        return playerEventRepository
                .findByPlayerEventType(playerEventType)
                .map(this::convertToPlayerEventDto)
                .orElseThrow(() -> new PlayerEventNotFoundException(playerEventType));
    }

    public List<PlayerEventDto> getPlayerEventsByLevelIdOrderByTimestampAsc(String levelId) {
        return playerEventRepository.findByLevelIdOrderByTimestampAsc(levelId).stream()
                .map(this::convertToPlayerEventDto)
                .toList();
    }

    public List<PlayerEventDto> getPlayerEventsByLevelOrderByTimestampAsc(int level) {
        return playerEventRepository.findByLevelOrderByTimestampAsc(level).stream()
                .map(this::convertToPlayerEventDto)
                .toList();
    }

    public PlayerEventDto convertToPlayerEventDto(PlayerEvent model) {
        return ImmutablePlayerEventDto.builder()
                .eventId(model.getEventId())
                .playerId(model.getPlayerId())
                .livesBeforeStart(model.getLivesBeforeStart())
                .gameSessionId(model.getGameSessionId())
                .timestamp(model.getTimestamp())
                .playerEventType(model.getPlayerEventType())
                .levelId(model.getLevelId())
                .level(model.getLevel())
                .specialCandyMatched(model.getSpecialCandyMatched())
                .comboCombined(model.getComboCombined())
                .boosterUsed(model.getBoosterUsed())
                .livesLost(model.getLivesLost())
                .livesRecharged(model.getLivesRecharged())
                .moveMade(model.getMoveMade())
                .objectiveProgress(model.getObjectiveProgress())
                .levelResult(model.getLevelResult())
                .score(model.getScore())
                .star(model.getStar())
                .candyDrop(model.getCandyDrop())
                .extraData(model.getExtraData())
                .build();
    }

    public PlayerEvent convertToPlayerEvent(PlayerEventDto dto) {
        return PlayerEvent.Builder.newBuilder()
                .withEventId(dto.getEventId())
                .withPlayerId(dto.getPlayerId())
                .withLivesBeforeStart(dto.getLivesBeforeStart())
                .withGameSessionId(dto.getGameSessionId())
                .withTimestamp(dto.getTimestamp())
                .withPlayerEventType(dto.getPlayerEventType())
                .withLevelId(dto.getLevelId())
                .withLevel(dto.getLevel())
                .withSpecialCandyMatched(dto.getSpecialCandyMatched())
                .withComboCombined(dto.getComboCombined())
                .withBoosterUsed(dto.getBoosterUsed())
                .withLivesLost(dto.getLivesLost())
                .withLivesRecharged(dto.getLivesRecharged())
                .withMoveMade(dto.getMoveMade())
                .withObjectiveProgress(dto.getObjectiveProgress())
                .withLevelResult(dto.getLevelResult())
                .withScore(dto.getScore())
                .withStar(dto.getStar())
                .withCandyDrop(dto.getCandyDrop())
                .withExtraData(dto.getExtraData())
                .build();
    }
}
