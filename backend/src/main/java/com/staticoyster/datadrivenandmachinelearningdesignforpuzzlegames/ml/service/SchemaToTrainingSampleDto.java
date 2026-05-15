package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.service;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.schema.BoardSnapshotSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.schema.ImmutableObjectiveProgressWrapper;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.blocker.BlockerName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.schema.PlayerEventSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.gamesession.schema.GameSessionSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Result;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.schema.ImmutableCandyDropBlueprintBlockerWrapper;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.schema.ImmutableCandyDropBlueprintBoosterWrapper;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.schema.LevelObjectiveSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.schema.LevelSchema;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample.ImmutableTrainingSampleDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample.TrainingSampleDto;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SchemaToTrainingSampleDto {

    private static final Logger logger = LoggerFactory.getLogger(SchemaToTrainingSampleDto.class);

    public static TrainingSampleDto fromSchemaToTrainingSampleDto(
            LevelSchema levelSchema,
            GameSessionSchema gameSessionSchema,
            List<PlayerEventSchema> playerEventsSchema,
            List<BoardSnapshotSchema> boardSnapshotsSchema) {

        List<Integer> moveMadeList = new ArrayList<>();
        List<Long> timestampList = new ArrayList<>();
        List<PlayerEventType> playerEventTypeList = new ArrayList<>();
        List<Map<CandyName, Integer>> specialCandyMatchedList = new ArrayList<>();
        List<Map<String, Integer>> comboCombinedList = new ArrayList<>();
        List<Map<BoosterName, Integer>> boosterUsedList = new ArrayList<>();
        List<Map<String, Integer>> objectiveProgressList = new ArrayList<>();

        int score = -1;
        int star = -1;
        Result levelResult = null;

        // Map is better for vectorizing than List, convert List<Wrapper> to Map<Enum, Integer>:

        Map<BoosterName, Integer> candyDropBlueprintBoosterMap =
                convertWrapperListToBoosterMap(levelSchema.getCandyDropBlueprintBooster());

        Map<BlockerName, Integer> candyDropBlueprintBlockerMap =
                convertWrapperListToBlockerMap(levelSchema.getCandyDropBlueprintBlocker());

        Map<String, Integer> levelObjectiveMap = convertListToLevelObjectiveMap(levelSchema.getLevelObjective());

        for (PlayerEventSchema eventSchema : playerEventsSchema) {

            if (eventSchema != null) {
                // Prevent from adding repeated moveMade and timestamp since SpecialCandyMatched, ComboCombined and
                // BoosterUsed events are synchronous with MoveMade event and ending events have the same moveMade and
                // timestamp as the last moveMade event:
                if (eventSchema.getPlayerEventType() == PlayerEventType.LEVEL_START
                        || eventSchema.getPlayerEventType() == PlayerEventType.MOVE_MADE) {

                    moveMadeList.add(eventSchema.getMoveMade());
                    timestampList.add(eventSchema.getTimestamp());
                }
                playerEventTypeList.add(eventSchema.getPlayerEventType());

                // Get the attributes from the child schemas subclasses:

                if (eventSchema instanceof PlayerEventSchema.SpecialCandyMatchedSchema) {
                    // Cast to child schema before adding to its list:
                    specialCandyMatchedList.add(convertWrapperListToSpecialCandyMatchedMap(
                            ((PlayerEventSchema.SpecialCandyMatchedSchema) eventSchema).getSpecialCandyMatched()));
                } else {
                    specialCandyMatchedList.add(Collections.emptyMap());
                }

                if (eventSchema instanceof PlayerEventSchema.ComboCombinedSchema) {
                    // Cast to child schema before adding to its list:
                    comboCombinedList.add(convertWrapperListToComboCombinedMap(
                            ((PlayerEventSchema.ComboCombinedSchema) eventSchema).getComboCombined()));
                } else {
                    comboCombinedList.add(Collections.emptyMap());
                }

                if (eventSchema instanceof PlayerEventSchema.BoosterUsedSchema) {
                    // Cast to child schema before adding to its list:
                    boosterUsedList.add((convertWrapperListToBoosterUsedMap(
                            ((PlayerEventSchema.BoosterUsedSchema) eventSchema).getBoosterUsed())));
                } else {
                    boosterUsedList.add(Collections.emptyMap());
                }

                // Get the attributes from the child schemas subclasses:

                if (eventSchema instanceof PlayerEventSchema.ScoreGainedSchema) {
                    // Cast to child schema and set the field:
                    score = ((PlayerEventSchema.ScoreGainedSchema) eventSchema).getScore();
                }

                if (eventSchema instanceof PlayerEventSchema.StarGainedSchema) {
                    // Cast to child schema and set the field:
                    star = ((PlayerEventSchema.StarGainedSchema) eventSchema).getStar();
                }

                if (eventSchema instanceof PlayerEventSchema.LevelResultSchema levelResultSchema) {
                    levelResult = levelResultSchema.getLevelResult();
                    if (levelResult == null) {
                        logger.info("level {} with null leverResult", eventSchema.getLevel());
                    }
                }
            }
        }

        for (BoardSnapshotSchema snapshotSchema : boardSnapshotsSchema) {
            /*
            if (snapshotSchema.getLevel() == 258) {
                logger.debug("objectiveProgress of current snapshotSchema: {} of level {} at move {}",
                        snapshotSchema.getObjectiveProgress(), snapshotSchema.getLevel(),
                        (snapshotSchema.getMoveLimit() - snapshotSchema.getMoveLeft()));
            }
            */

            if (snapshotSchema != null) {
                List<ImmutableObjectiveProgressWrapper> objectiveProgress = snapshotSchema.getObjectiveProgress();
                objectiveProgressList.add(convertWrapperListToObjectiveProgressMap(objectiveProgress));

                /*
                if (snapshotSchema.getLevel() == 258) {
                    logger.debug("objectiveProgressList: {}", objectiveProgressList);
                }
                */
            }
        }

        // No id is intentionally set in builder considering that when FeatureService failed to process a batch of data,
        // but some of the data have been saved in the database, when system retry the failed batch, since _id cannot
        // be changed, data will be saved again:
        // In MongoDB, the _id field is immutable; once a document is created, its _id cannot be changed.
        return ImmutableTrainingSampleDto.builder()
                .gameSessionId(gameSessionSchema.getGameSessionId())
                .playerId(gameSessionSchema.getPlayerId())
                .level(levelSchema.getLevel())
                .levelType(levelSchema.getLevelType())
                .levelObjective(levelObjectiveMap)
                .moveLimit(levelSchema.getMoveLimit())
                .targetScoreToGainStar(levelSchema.getTargetScoreToGainStar())
                .hasBooster(hasBooster(candyDropBlueprintBoosterMap))
                .hasBlocker(hasBlocker(candyDropBlueprintBlockerMap))
                .startTime(gameSessionSchema.getStartTime())
                .endTime(gameSessionSchema.getEndTime())
                .totalMovesMade(gameSessionSchema.getTotalMovesMade())
                .moveMadeList(moveMadeList)
                .timestampList(timestampList)
                .playerEventTypeList(playerEventTypeList)
                .specialCandyMatchedList(specialCandyMatchedList)
                .comboCombinedList(comboCombinedList)
                .boosterUsedList(boosterUsedList)
                .score(score)
                .star(star)
                .objectiveProgressList(objectiveProgressList)
                .levelResult(levelResult)
                .build();
    }

    private static Map<String, Integer> convertListToLevelObjectiveMap(List<LevelObjectiveSchema> levelObjective) {

        if (levelObjective == null) {
            return Collections.emptyMap();
        }
        return levelObjective.stream()
                .collect(Collectors.toMap(LevelObjectiveSchema::getObjective, LevelObjectiveSchema::getAmount));
    }

    private static Map<BoosterName, Integer> convertWrapperListToBoosterMap(
            List<ImmutableCandyDropBlueprintBoosterWrapper> wrappers) {
        if (wrappers == null) {
            return Collections.emptyMap();
        }
        return wrappers.stream()
                .collect(Collectors.toMap(
                        ImmutableCandyDropBlueprintBoosterWrapper::getBoosterName,
                        ImmutableCandyDropBlueprintBoosterWrapper::getAmount));
    }

    private static Map<BlockerName, Integer> convertWrapperListToBlockerMap(
            List<ImmutableCandyDropBlueprintBlockerWrapper> wrappers) {
        if (wrappers == null) {
            return Collections.emptyMap();
        }
        return wrappers.stream()
                .collect(Collectors.toMap(
                        ImmutableCandyDropBlueprintBlockerWrapper::getBlockerName,
                        ImmutableCandyDropBlueprintBlockerWrapper::getAmount));
    }

    private static Map<CandyName, Integer> convertWrapperListToSpecialCandyMatchedMap(
            List<PlayerEventSchema.SpecialCandyMatchedWrapper> specialCandyMatched) {
        if (specialCandyMatched == null) {
            return Collections.emptyMap();
        }
        return specialCandyMatched.stream()
                .collect(Collectors.toMap(
                        PlayerEventSchema.SpecialCandyMatchedSchema.SpecialCandyMatchedWrapper::getSpecialCandyMatched,
                        PlayerEventSchema.SpecialCandyMatchedSchema.SpecialCandyMatchedWrapper::getAmount));
    }

    private static Map<String, Integer> convertWrapperListToComboCombinedMap(
            List<PlayerEventSchema.ComboCombinedWrapper> comboCombined) {
        if (comboCombined == null) {
            return Collections.emptyMap();
        }
        return comboCombined.stream()
                .collect(Collectors.toMap(
                        PlayerEventSchema.ComboCombinedSchema.ComboCombinedWrapper::getCombo,
                        PlayerEventSchema.ComboCombinedSchema.ComboCombinedWrapper::getAmount));
    }

    private static Map<BoosterName, Integer> convertWrapperListToBoosterUsedMap(
            List<PlayerEventSchema.BoosterUsedWrapper> boosterUsed) {
        if (boosterUsed == null) {
            return Collections.emptyMap();
        }
        return boosterUsed.stream()
                .collect(Collectors.toMap(
                        PlayerEventSchema.BoosterUsedSchema.BoosterUsedWrapper::getBoosterUsed,
                        PlayerEventSchema.BoosterUsedSchema.BoosterUsedWrapper::getAmount));
    }

    private static Map<String, Integer> convertWrapperListToObjectiveProgressMap(
            List<ImmutableObjectiveProgressWrapper> objectiveProgressWrapper) {
        if (objectiveProgressWrapper == null) {
            return Collections.emptyMap();
        }
        return objectiveProgressWrapper.stream()
                .collect(Collectors.toMap(
                        ImmutableObjectiveProgressWrapper::getObjective,
                        ImmutableObjectiveProgressWrapper::getProgress));
    }

    private static boolean hasBooster(Map<BoosterName, Integer> candyDropBlueprintBoosterMap) {
        return candyDropBlueprintBoosterMap != null && !candyDropBlueprintBoosterMap.isEmpty();
    }

    private static boolean hasBlocker(Map<BlockerName, Integer> candyDropBlueprintBlockerMap) {
        return candyDropBlueprintBlockerMap != null && !candyDropBlueprintBlockerMap.isEmpty();
    }
}
