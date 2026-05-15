package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.service;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.ingredient.IngredientName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.blocker.BlockerName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.mechanism.MechanismName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.ImmutableLevelDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Level;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.LevelDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.exception.LevelNotFoundException;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.repository.LevelRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LevelService {

    private final LevelRepository levelRepository;

    public LevelService(LevelRepository levelRepository) {
        this.levelRepository = levelRepository;
    }

    public LevelDto getLevelByLevelId(String levelId) {
        return levelRepository
                .findByLevelId(levelId)
                .map(this::convertToLevelDto)
                .orElseThrow(() -> new LevelNotFoundException(levelId));
    }

    // level here means levelNumber:
    public LevelDto getLevelByLevel(int level) {
        return levelRepository
                .findByLevel(level)
                .map(this::convertToLevelDto)
                .orElseThrow(() -> new LevelNotFoundException(level));
    }

    public List<LevelDto> getLevelsByMoveLimitLessThan(int maxMove) {
        return levelRepository.findByMoveLimitLessThan(maxMove).stream()
                .map(this::convertToLevelDto)
                .toList();
    }

    public List<LevelDto> getLevelsByMoveLimitMoreThan(int minMove) {
        return levelRepository.findByMoveLimitMoreThan(minMove).stream()
                .map(this::convertToLevelDto)
                .toList();
    }

    public List<LevelDto> getLevelsHavingACertainBooster(BoosterName booster) {
        return levelRepository.findLevelsHavingACertainBooster(booster.name()).stream()
                .map(this::convertToLevelDto)
                .toList();
    }

    public List<LevelDto> getLevelsHavingIngredient(IngredientName ingredient) {
        return levelRepository.findLevelsHavingIngredient(ingredient.name()).stream()
                .map(this::convertToLevelDto)
                .toList();
    }

    public List<LevelDto> getLevelsHavingACertainBlocker(BlockerName blocker) {
        return levelRepository.findLevelsHavingACertainBlocker(blocker.name()).stream()
                .map(this::convertToLevelDto)
                .toList();
    }

    public List<LevelDto> getLevelsHavingACertainMechanism(MechanismName mechanism) {
        return levelRepository.findLevelsHavingACertainMechanism(mechanism.name()).stream()
                .map(this::convertToLevelDto)
                .toList();
    }

    public LevelDto convertToLevelDto(Level model) {
        return ImmutableLevelDto.builder()
                .levelId(model.getLevelId())
                .level(model.getLevel())
                .levelType(model.getLevelType())
                .moveLimit(model.getMoveLimit())
                .targetScoreToGainStar(model.getTargetScoreToGainStar())
                .candyDropBlueprintByCandy(model.getCandyDropBlueprintByCandy())
                .candyDropBlueprintByBooster(model.getCandyDropBlueprintByBooster())
                .candyDropBlueprintByIngredient(model.getCandyDropBlueprintByIngredient())
                .candyDropBlueprintByBlocker(model.getCandyDropBlueprintByBlocker())
                .candyDropBlueprintByMechanism(model.getCandyDropBlueprintByMechanism())
                .build();
    }

    public Level convertToLevel(LevelDto dto) {
        return Level.Builder.newBuilder()
                .withLevelId(dto.getLevelId())
                .withLevel(dto.getLevel())
                .withLevel(dto.getLevel())
                .withLevel(dto.getLevel())
                .withLevelType(dto.getLevelType())
                .withMoveLimit(dto.getMoveLimit())
                .withTargetScoreToGainStar(dto.getTargetScoreToGainStar())
                .withCandyDropBlueprintByCandy(dto.getCandyDropBlueprintByCandy())
                .withCandyDropBlueprintByBooster(dto.getCandyDropBlueprintByBooster())
                .withCandyDropBlueprintByIngredient(dto.getCandyDropBlueprintByIngredient())
                .withCandyDropBlueprintByBlocker(dto.getCandyDropBlueprintByBlocker())
                .withCandyDropBlueprintByMechanism(dto.getCandyDropBlueprintByMechanism())
                .build();
    }
}
