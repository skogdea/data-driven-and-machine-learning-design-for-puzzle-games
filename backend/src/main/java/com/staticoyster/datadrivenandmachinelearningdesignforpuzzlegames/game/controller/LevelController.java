package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.controller;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.ingredient.IngredientName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.blocker.BlockerName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.mechanism.MechanismName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.LevelDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service.LevelService;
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
@RequestMapping("/level")
public class LevelController {

    private final LevelService levelService;
    private static final Logger logger = LoggerFactory.getLogger(LevelController.class);

    public LevelController(LevelService levelService) {
        this.levelService = levelService;
    }

    @GetMapping("/level-id/{levelId}")
    public ResponseEntity<LevelDto> getLevelByLevelId(@Valid @PathVariable String levelId) {
        logger.debug("Received level id is: {}", levelId);
        LevelDto dtoRequested = levelService.getLevelByLevelId(levelId);
        return ResponseEntity.ok(dtoRequested);
    }

    // level here means levelNumber
    @GetMapping("/level/{level}")
    public ResponseEntity<LevelDto> getLevelByLevel(@Valid @PathVariable int level) {
        logger.debug("Received level is: {}", level);
        LevelDto dtoRequested = levelService.getLevelByLevel(level);
        return ResponseEntity.ok(dtoRequested);
    }

    @GetMapping("/max-move/{maxMove}")
    public ResponseEntity<List<LevelDto>> getLevelsByMoveLimitLessThan(@Valid @PathVariable int maxMove) {
        logger.debug("Received max move is: {}", maxMove);
        List<LevelDto> dtosRequested = levelService.getLevelsByMoveLimitLessThan(maxMove);
        return ResponseEntity.ok(dtosRequested);
    }

    @GetMapping("/min-move/{minMove}")
    public ResponseEntity<List<LevelDto>> getLevelsByMoveLimitMoreThan(@Valid @PathVariable int minMove) {
        logger.debug("Received min move is: {}", minMove);
        List<LevelDto> dtosRequested = levelService.getLevelsByMoveLimitMoreThan(minMove);
        return ResponseEntity.ok(dtosRequested);
    }

    @GetMapping("/booster/{booster}")
    public ResponseEntity<List<LevelDto>> getLevelsHavingACertainBooster(@Valid @PathVariable BoosterName booster) {
        logger.debug("Received booster is: {}", booster);
        List<LevelDto> dtosRequested = levelService.getLevelsHavingACertainBooster(booster);
        return ResponseEntity.ok(dtosRequested);
    }

    @GetMapping("/ingredient/{ingredient}")
    public ResponseEntity<List<LevelDto>> getLevelsHavingIngredient(@Valid @PathVariable IngredientName ingredient) {
        logger.debug("Received ingredient is: {}", ingredient);
        List<LevelDto> dtosRequested = levelService.getLevelsHavingIngredient(ingredient);
        return ResponseEntity.ok(dtosRequested);
    }

    @GetMapping("/blocker/{blocker}")
    public ResponseEntity<List<LevelDto>> getLevelsHavingACertainBlocker(@Valid @PathVariable BlockerName blocker) {
        logger.debug("Received blocker is: {}", blocker);
        List<LevelDto> dtosRequested = levelService.getLevelsHavingACertainBlocker(blocker);
        return ResponseEntity.ok(dtosRequested);
    }

    @GetMapping("/mechanism/{mechanism}")
    public ResponseEntity<List<LevelDto>> getLevelsHavingACertainMechanism(
            @Valid @PathVariable MechanismName mechanism) {
        logger.debug("Received mechanism is: {}", mechanism);
        List<LevelDto> dtosRequested = levelService.getLevelsHavingACertainMechanism(mechanism);
        return ResponseEntity.ok(dtosRequested);
    }
}
