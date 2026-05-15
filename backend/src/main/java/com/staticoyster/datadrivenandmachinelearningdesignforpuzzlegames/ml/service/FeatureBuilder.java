package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.service;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample.TrainingSampleDto;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FeatureBuilder {
    /**
     * This class builds fixed-length feature vectors from business raw data via feature engineering.
     */
    private static final Logger logger = LoggerFactory.getLogger(FeatureBuilder.class);

    // This is populated by loading FeatureSchema.json at startup:
    private final List<Map<String, Object>> featureSchema;

    public FeatureBuilder(FeatureSchemaLoader featureSchemaLoader) {
        this.featureSchema = featureSchemaLoader.getFeatureSchema();
    }

    // Each data point/vector is built independently at three phases for each game session, which are QUARTER(0.25),
    // HALF(0.5) and THREE_QUARTER(0.75), see Sampling.java for details:
    // Max. 3 data points for each game session if it has gone to that far;
    public List<Double> buildFeaturesVector(TrainingSampleDto dto, Map<Integer, Integer> samplingPoint) {

        List<Double> features = new ArrayList<>();

        int levelObjectiveAmount = calculateLevelObjectiveAmount(dto);

        // 3 samples are taken at three phases of each game session:

        // Get the key of the samplingPoint passed as the parameter:
        int moveMade = samplingPoint.keySet().iterator().next();
        logger.debug("moveMade: {}", moveMade);

        // samplingPoint is structured as {moveMade, itsIndex}, is the position within the moveMadeList
        // for example, {2, 2} means moveMade 2, whose index is exactly the same, 2, as moveMadeList starts from 0
        // and its index is 0 too:

        // Get the value of the samplingPoint:
        Integer sampleIndex = samplingPoint.get(moveMade);
        logger.debug("sampleIndex: {}", sampleIndex);
        if (sampleIndex != null) {
            int objectiveProgressAmount = calculateObjectiveProgress(dto, sampleIndex);
            logger.debug("objectiveProgressAmount: {}", objectiveProgressAmount);
            if (featureSchema.isEmpty()) {
                logger.warn("featureSchema is empty!");
            }
            // Iterate through the feature schema to ensure feature vectors are built in order strictly, which is
            // for ML training:
            for (Map<String, Object> featureMetadata : featureSchema) {
                if (featureMetadata == null) {
                    logger.debug("featureMetadata is null");
                }
                // Get feature name from FeatureSchema.json:
                assert featureMetadata != null;
                String name = (String) featureMetadata.get("name");
                logger.debug("The current feature name is {}", name);
                double feature =
                        computeValue(name, dto, moveMade, sampleIndex, levelObjectiveAmount, objectiveProgressAmount);
                features.add(feature);
                logger.debug("feature added is {}.", feature);
            }
        } else {
            logger.warn("sampleIndex is null!");
        }
        logger.debug("length of features: {}", features.size());
        return features;
    }

    private double computeValue(
            String featureName,
            TrainingSampleDto dto,
            int moveMade,
            int sampleIndex,
            int levelObjectiveAmount,
            int objectiveProgressAmount) {
        return switch (featureName) {
                // Static Features:
            case "level" -> (double) dto.getLevel();
            case "levelType" -> (double) dto.getLevelType().ordinal();
            case "levelObjectiveAmount" -> (double) levelObjectiveAmount;
            case "hasBooster" -> dto.hasBooster() ? 1.0 : 0.0;
            case "hasBlocker" -> dto.hasBlocker() ? 1.0 : 0.0;
            case "moveLimit" -> (double) dto.getMoveLimit();

                // Runtime Features:
            case "moveMade" -> (double) moveMade;
            case "specialCandyMatchedAmount" -> calculateSpecialCandyMatchedAmount(dto, sampleIndex);
            case "comboCombinedAmount" -> calculateComboCombinedAmount(dto, sampleIndex);
            case "boosterUsedAmount" -> calculateBoosterUsedAmount(dto, sampleIndex);
            case "objectiveProgressAmount" -> objectiveProgressAmount;

                // Synthetic Features, which will be calculated in the ML training pipeline:
            case "moveProgress" -> -1.0;
            case "objectiveProgressRatio" -> -1.0;

                // Except unknown:
            default -> {
                logger.warn("Unknown feature in schema: {}", featureName);
                yield -1.0;
            }
        };
    }

    // levelObjective total amount:
    private int calculateLevelObjectiveAmount(TrainingSampleDto dto) {
        return dto.getLevelObjective().values().stream()
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
    }

    private int calculateObjectiveProgress(TrainingSampleDto dto, int index) {
        List<Map<String, Integer>> objectiveProgressList = dto.getObjectiveProgressList();
        int objectiveProgressAmount = 0;
        if (!objectiveProgressList.isEmpty() && index <= objectiveProgressList.size()) {
            Map<String, Integer> objectiveProgress = objectiveProgressList.get(index);
            if (objectiveProgress != null) {
                return objectiveProgress.values().stream()
                        .mapToInt(Integer::intValue)
                        .sum();
            }
        }
        return objectiveProgressAmount;
    }

    private double calculateSpecialCandyMatchedAmount(TrainingSampleDto dto, int index) {

        // specialCandyMatchedList/comboCombinedList/boosterUsedList is populated with maps all the way through
        // all playerEventTypes, which is populated with an empty list if the playerEventType is not
        // SpecialCandyMatched/ComboCombined/BoosterUsed, we can map the moveMadeList index back to the index
        // of the playerEventTypeList or specialCandyMatchedList/comboCombinedList/boosterUsedList, which is the same:
        List<PlayerEventType> eventTypes = dto.getPlayerEventTypeList();
        List<Map<CandyName, Integer>> specialCandyMatchedList = dto.getSpecialCandyMatchedList();
        return calculateTotalAmount(index, eventTypes, specialCandyMatchedList);
    }

    private double calculateComboCombinedAmount(TrainingSampleDto dto, int index) {
        List<PlayerEventType> eventTypes = dto.getPlayerEventTypeList();
        List<Map<String, Integer>> comboCombinedList = dto.getComboCombinedList();
        return calculateTotalAmount(index, eventTypes, comboCombinedList);
    }

    private double calculateBoosterUsedAmount(TrainingSampleDto dto, int index) {
        List<PlayerEventType> eventTypes = dto.getPlayerEventTypeList();
        List<Map<BoosterName, Integer>> boosterUsedList = dto.getBoosterUsedList();
        return calculateTotalAmount(index, eventTypes, boosterUsedList);
    }

    private static double calculateTotalAmount(
            int index, List<PlayerEventType> eventTypes, List<? extends Map<?, Integer>> list) {
        double total = 0.0;

        // Initialize a move counter, start at -1 so the first LEVEL_START makes it 0:
        int currentMoveCounter = -1;

        for (int i = 0; i < eventTypes.size(); i++) {
            PlayerEventType type = eventTypes.get(i);

            // Increment the move counter only on two events, because the moveMadeList only grows when a LEVEL_START or
            // MOVE_MADE event occurs:
            if (type == PlayerEventType.LEVEL_START || type == PlayerEventType.MOVE_MADE) {
                currentMoveCounter++;
            }

            // When passing the sampling index, stop and return:
            if (currentMoveCounter > index) {
                break;
            }

            // Sum:
            Map<?, Integer> currentMap = list.get(i);
            if (currentMap != null && !currentMap.isEmpty()) {
                total +=
                        currentMap.values().stream().mapToInt(Integer::intValue).sum();
            }
        }
        return total;
    }
}
