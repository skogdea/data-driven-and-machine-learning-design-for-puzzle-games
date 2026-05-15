package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.LevelType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Result;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class TrainingSample {
    /**
     * TrainingSample is based on each game session.
     */
    @Id
    private String gameSessionId;

    private String playerId;

    private int level;

    private LevelType levelType;

    private Map<String, Integer> levelObjective;

    private int moveLimit;
    // This static level data is a powerful predictor of difficulty and success rate:
    private List<Integer> targetScoreToGainStar;

    private boolean hasBooster;

    private boolean hasBlocker;

    // The time a player spends on a level is a primary measure of effort, engagement, and difficulty:
    private Instant startTime;

    // The time a player spends on a level is a primary measure of effort, engagement, and difficulty:
    private Instant endTime;

    // move made at the end of each game session:
    private int totalMovesMade;

    private List<Integer> moveMadeList; // current move

    private List<Long> timestampList;

    private List<PlayerEventType> playerEventTypeList;

    private List<Map<CandyName, Integer>> specialCandyMatchedList;

    private List<Map<String, Integer>> comboCombinedList;

    private List<Map<BoosterName, Integer>> boosterUsedList;

    private int score;

    private int star;

    // Cumulative objective progress at each move:
    private List<Map<String, Integer>> objectiveProgressList;

    // Win means that having reached the target score of 1 star and achieved level objectives:
    private Result levelResult;

    private List<Double> features;

    private double label;

    public TrainingSample() {}

    public String getGameSessionId() {
        return gameSessionId;
    }

    public void setGameSessionId(String gameSessionId) {
        this.gameSessionId = gameSessionId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public LevelType getLevelType() {
        return levelType;
    }

    public void setLevelType(LevelType levelType) {
        this.levelType = levelType;
    }

    public Map<String, Integer> getLevelObjective() {
        return levelObjective;
    }

    public void setLevelObjective(Map<String, Integer> levelObjective) {
        this.levelObjective = levelObjective;
    }

    public int getMoveLimit() {
        return moveLimit;
    }

    public void setMoveLimit(int moveLimit) {
        this.moveLimit = moveLimit;
    }

    public List<Integer> getTargetScoreToGainStar() {
        return targetScoreToGainStar;
    }

    public void setTargetScoreToGainStar(List<Integer> targetScoreToGainStar) {
        this.targetScoreToGainStar = targetScoreToGainStar;
    }

    public boolean isHasBooster() {
        return hasBooster;
    }

    public void setHasBooster(boolean hasBooster) {
        this.hasBooster = hasBooster;
    }

    public boolean isHasBlocker() {
        return hasBlocker;
    }

    public void setHasBlocker(boolean hasBlocker) {
        this.hasBlocker = hasBlocker;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public int getTotalMovesMade() {
        return totalMovesMade;
    }

    public void setTotalMovesMade(int totalMovesMade) {
        this.totalMovesMade = totalMovesMade;
    }

    public List<Integer> getMoveMadeList() {
        return moveMadeList;
    }

    public void setMoveMadeList(List<Integer> moveMadeList) {
        this.moveMadeList = moveMadeList;
    }

    public List<Long> getTimestampList() {
        return timestampList;
    }

    public void setTimestampList(List<Long> timestampList) {
        this.timestampList = timestampList;
    }

    public List<PlayerEventType> getPlayerEventTypeList() {
        return playerEventTypeList;
    }

    public void setPlayerEventTypeList(List<PlayerEventType> playerEventTypeList) {
        this.playerEventTypeList = playerEventTypeList;
    }

    public List<Map<CandyName, Integer>> getSpecialCandyMatchedList() {
        return specialCandyMatchedList;
    }

    public void setSpecialCandyMatchedList(List<Map<CandyName, Integer>> specialCandyMatchedList) {
        this.specialCandyMatchedList = specialCandyMatchedList;
    }

    public List<Map<String, Integer>> getComboCombinedList() {
        return comboCombinedList;
    }

    public void setComboCombinedList(List<Map<String, Integer>> comboCombinedList) {
        this.comboCombinedList = comboCombinedList;
    }

    public List<Map<BoosterName, Integer>> getBoosterUsedList() {
        return boosterUsedList;
    }

    public void setBoosterUsedList(List<Map<BoosterName, Integer>> boosterUsedList) {
        this.boosterUsedList = boosterUsedList;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getStar() {
        return star;
    }

    public void setStar(int star) {
        this.star = star;
    }

    public List<Map<String, Integer>> getObjectiveProgressList() {
        return objectiveProgressList;
    }

    public void setObjectiveProgressList(List<Map<String, Integer>> objectiveProgressList) {
        this.objectiveProgressList = objectiveProgressList;
    }

    public Result getLevelResult() {
        return levelResult;
    }

    public void setLevelResult(Result levelResult) {
        this.levelResult = levelResult;
    }

    public List<Double> getFeatures() {
        return features;
    }

    public void setFeatures(List<Double> features) {
        this.features = features;
    }

    public double getLabel() {
        return label;
    }

    public void setLabel(double label) {
        this.label = label;
    }

    private TrainingSample(Builder builder) {
        gameSessionId = builder.gameSessionId;
        playerId = builder.playerId;
        level = builder.level;
        levelType = builder.levelType;
        levelObjective = builder.levelObjective;
        moveLimit = builder.moveLimit;
        targetScoreToGainStar = builder.targetScoreToGainStar;
        hasBooster = builder.hasBooster;
        hasBlocker = builder.hasBlocker;
        startTime = builder.startTime;
        endTime = builder.endTime;
        totalMovesMade = builder.totalMovesMade;
        moveMadeList = builder.moveMadeList;
        timestampList = builder.timestampList;
        playerEventTypeList = builder.playerEventTypeList;
        specialCandyMatchedList = builder.specialCandyMatchedList;
        comboCombinedList = builder.comboCombinedList;
        boosterUsedList = builder.boosterUsedList;
        score = builder.score;
        star = builder.star;
        objectiveProgressList = builder.objectiveProgressList;
        levelResult = builder.levelResult;
        features = builder.features;
        label = builder.label;
    }

    public static final class Builder {
        private String gameSessionId;
        private String playerId;
        private int level;
        private LevelType levelType;
        private Map<String, Integer> levelObjective;
        private int moveLimit;
        private List<Integer> targetScoreToGainStar;
        private boolean hasBooster;
        private boolean hasBlocker;
        private Instant startTime;
        private Instant endTime;
        private int totalMovesMade;
        private List<Integer> moveMadeList;
        private List<Long> timestampList;
        private List<PlayerEventType> playerEventTypeList;
        private List<Map<CandyName, Integer>> specialCandyMatchedList;
        private List<Map<String, Integer>> comboCombinedList;
        private List<Map<BoosterName, Integer>> boosterUsedList;
        private int score;
        private int star;
        private List<Map<String, Integer>> objectiveProgressList;
        private Result levelResult;
        private List<Double> features;
        private double label;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withGameSessionId(String val) {
            gameSessionId = val;
            return this;
        }

        public Builder withPlayerId(String val) {
            playerId = val;
            return this;
        }

        public Builder withLevel(int val) {
            level = val;
            return this;
        }

        public Builder withLevelType(LevelType val) {
            levelType = val;
            return this;
        }

        public Builder withLevelObjective(Map<String, Integer> val) {
            levelObjective = val;
            return this;
        }

        public Builder withMoveLimit(int val) {
            moveLimit = val;
            return this;
        }

        public Builder withTargetScoreToGainStar(List<Integer> val) {
            targetScoreToGainStar = val;
            return this;
        }

        public Builder withHasBooster(boolean val) {
            hasBooster = val;
            return this;
        }

        public Builder withHasBlocker(boolean val) {
            hasBlocker = val;
            return this;
        }

        public Builder withStartTime(Instant val) {
            startTime = val;
            return this;
        }

        public Builder withEndTime(Instant val) {
            endTime = val;
            return this;
        }

        public Builder withTotalMovesMade(int val) {
            totalMovesMade = val;
            return this;
        }

        public Builder withMoveMadeList(List<Integer> val) {
            moveMadeList = val;
            return this;
        }

        public Builder withTimestampList(List<Long> val) {
            timestampList = val;
            return this;
        }

        public Builder withPlayerEventTypeList(List<PlayerEventType> val) {
            playerEventTypeList = val;
            return this;
        }

        public Builder withSpecialCandyMatchedList(List<Map<CandyName, Integer>> val) {
            specialCandyMatchedList = val;
            return this;
        }

        public Builder withComboCombinedList(List<Map<String, Integer>> val) {
            comboCombinedList = val;
            return this;
        }

        public Builder withBoosterUsedList(List<Map<BoosterName, Integer>> val) {
            boosterUsedList = val;
            return this;
        }

        public Builder withScore(int val) {
            score = val;
            return this;
        }

        public Builder withStar(int val) {
            star = val;
            return this;
        }

        public Builder withObjectiveProgressList(List<Map<String, Integer>> val) {
            objectiveProgressList = val;
            return this;
        }

        public Builder withLevelResult(Result val) {
            levelResult = val;
            return this;
        }

        public Builder withFeatures(List<Double> val) {
            features = val;
            return this;
        }

        public Builder withLabel(double val) {
            label = val;
            return this;
        }

        public TrainingSample build() {
            return new TrainingSample(this);
        }
    }

    @Override
    public String toString() {
        return "TrainingSample{" + ", gameSessionId='"
                + gameSessionId + '\'' + ", playerId='"
                + playerId + '\'' + ", level="
                + level + ", levelType="
                + levelType + ", levelObjective="
                + levelObjective + ", moveLimit="
                + moveLimit + ", targetScoreToGainStar="
                + targetScoreToGainStar + ", hasBooster="
                + hasBooster + ", hasBlocker="
                + hasBlocker + ", startTime="
                + startTime + ", endTime="
                + endTime + ", totalMovesMade="
                + totalMovesMade + ", moveMadeList="
                + moveMadeList + ", timestampList="
                + timestampList + ", playerEventTypeList="
                + playerEventTypeList + ", specialCandyMatchedList="
                + specialCandyMatchedList + ", comboCombinedList="
                + comboCombinedList + ", boosterUsedList="
                + boosterUsedList + ", score="
                + score + ", star="
                + star + ", objectiveProgressList="
                + objectiveProgressList + ", levelResult="
                + levelResult + ", features="
                + features + ", label="
                + label + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        TrainingSample that = (TrainingSample) object;
        return level == that.level
                && moveLimit == that.moveLimit
                && hasBooster == that.hasBooster
                && hasBlocker == that.hasBlocker
                && totalMovesMade == that.totalMovesMade
                && score == that.score
                && star == that.star
                && Double.compare(label, that.label) == 0
                && Objects.equals(gameSessionId, that.gameSessionId)
                && Objects.equals(playerId, that.playerId)
                && levelType == that.levelType
                && Objects.equals(levelObjective, that.levelObjective)
                && Objects.equals(targetScoreToGainStar, that.targetScoreToGainStar)
                && Objects.equals(startTime, that.startTime)
                && Objects.equals(endTime, that.endTime)
                && Objects.equals(moveMadeList, that.moveMadeList)
                && Objects.equals(timestampList, that.timestampList)
                && Objects.equals(playerEventTypeList, that.playerEventTypeList)
                && Objects.equals(specialCandyMatchedList, that.specialCandyMatchedList)
                && Objects.equals(comboCombinedList, that.comboCombinedList)
                && Objects.equals(boosterUsedList, that.boosterUsedList)
                && Objects.equals(objectiveProgressList, that.objectiveProgressList)
                && levelResult == that.levelResult
                && Objects.equals(features, that.features);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                gameSessionId,
                playerId,
                level,
                levelType,
                levelObjective,
                moveLimit,
                targetScoreToGainStar,
                hasBooster,
                hasBlocker,
                startTime,
                endTime,
                totalMovesMade,
                moveMadeList,
                timestampList,
                playerEventTypeList,
                specialCandyMatchedList,
                comboCombinedList,
                boosterUsedList,
                score,
                star,
                objectiveProgressList,
                levelResult,
                features,
                label);
    }
}
