package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.controller;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.BoardSnapshotDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service.BoardSnapshotService;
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
@RequestMapping("/board-snapshot")
public class BoardSnapshotController {

    private final BoardSnapshotService boardSnapshotService;
    private static final Logger logger = LoggerFactory.getLogger(BoardSnapshotController.class);

    public BoardSnapshotController(BoardSnapshotService boardSnapshotService) {
        this.boardSnapshotService = boardSnapshotService;
    }

    @GetMapping("/snapshot-id/{snapshotId}")
    public ResponseEntity<BoardSnapshotDto> getSnapshotBySnapshotId(@Valid @PathVariable String snapshotId) {
        logger.debug("Received snapshot id is: {}", snapshotId);
        BoardSnapshotDto dtoRequested = boardSnapshotService.getSnapshotBySnapshotId(snapshotId);
        return ResponseEntity.ok(dtoRequested);
    }

    @GetMapping("/level-id/{levelId}")
    public ResponseEntity<List<BoardSnapshotDto>> getSnapshotsByLevelId(@Valid @PathVariable String levelId) {
        logger.debug("Received level id is: {}", levelId);
        List<BoardSnapshotDto> dtosRequested = boardSnapshotService.getSnapshotsByLevelId(levelId);
        return ResponseEntity.ok(dtosRequested);
    }

    @GetMapping("/level/{level}")
    public ResponseEntity<List<BoardSnapshotDto>> getSnapshotsByLevel(@Valid @PathVariable int level) {
        logger.debug("Received level number is: {}", level);
        List<BoardSnapshotDto> dtosRequested = boardSnapshotService.getSnapshotsByLevel(level);
        return ResponseEntity.ok(dtosRequested);
    }
}
