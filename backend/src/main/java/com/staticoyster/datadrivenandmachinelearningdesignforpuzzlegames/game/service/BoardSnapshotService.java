package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.BoardSnapshot;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.BoardSnapshotDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.ImmutableBoardSnapshotDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception.BoardSnapshotNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.repository.BoardSnapshotRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BoardSnapshotService {

    private final BoardSnapshotRepository boardSnapshotRepository;

    public BoardSnapshotService(BoardSnapshotRepository boardSnapshotRepository) {
        this.boardSnapshotRepository = boardSnapshotRepository;
    }

    public BoardSnapshotDto getSnapshotBySnapshotId(String snapshotId) {
        return boardSnapshotRepository
                .findBySnapshotId(snapshotId)
                .map(this::convertToBoardSnapshotDto)
                .orElseThrow(() -> new BoardSnapshotNotFoundException(snapshotId));
    }

    public List<BoardSnapshotDto> getSnapshotsByLevelId(String levelId) {
        return boardSnapshotRepository.findByLevelId(levelId).stream()
                .map(this::convertToBoardSnapshotDto)
                .toList();
    }

    public List<BoardSnapshotDto> getSnapshotsByLevel(int level) {
        return boardSnapshotRepository.findByLevel(level).stream()
                .map(this::convertToBoardSnapshotDto)
                .toList();
    }

    public BoardSnapshotDto convertToBoardSnapshotDto(BoardSnapshot model) {
        return ImmutableBoardSnapshotDto.builder()
                .snapshotId(model.getSnapshotId())
                .timestamp(model.getTimestamp())
                .levelId(model.getLevelId())
                .level(model.getLevel())
                .levelType(model.getLevelType())
                .gameSessionId(model.getGameSessionId())
                .eventId(model.getEventId())
                .moveLimit(model.getMoveLimit())
                .objectiveProgress(model.getObjectiveProgress())
                .moveLeft(model.getMoveLeft())
                .tiles(model.getTiles())
                .build();
    }

    public BoardSnapshot convertToBoardSnapshot(BoardSnapshotDto dto) {
        return BoardSnapshot.Builder.newBuilder()
                .withSnapshotId(dto.getSnapshotId())
                .withTimestamp(dto.getTimestamp())
                .withLevelId(dto.getLevelId())
                .withLevel(dto.getLevel())
                .withLevelType(dto.getLevelType())
                .withGameSessionId(dto.getGameSessionId())
                .withEventId(dto.getEventId())
                .withMoveLimit(dto.getMoveLimit())
                .withObjectiveProgress(dto.getObjectiveProgress())
                .withMoveLeft(dto.getMoveLeft())
                .withTiles(dto.getTiles())
                .build();
    }
}
