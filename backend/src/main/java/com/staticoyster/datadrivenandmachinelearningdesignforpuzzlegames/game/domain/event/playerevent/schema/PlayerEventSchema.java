package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.schema;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.schema.ImmutableObjectiveProgressWrapper;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Result;
import jakarta.persistence.Id;
import java.util.List;
import java.util.Objects;
import org.immutables.value.Value;
import org.springframework.data.annotation.TypeAlias;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "player_event_type", visible = true)
@JsonSubTypes({
    @JsonSubTypes.Type(value = PlayerEventSchema.LevelStartSchema.class, name = "LEVEL_START"),
    @JsonSubTypes.Type(value = PlayerEventSchema.MoveMadeSchema.class, name = "MOVE_MADE"),
    @JsonSubTypes.Type(value = PlayerEventSchema.SpecialCandyMatchedSchema.class, name = "SPECIAL_CANDY_MATCHED"),
    @JsonSubTypes.Type(value = PlayerEventSchema.ComboCombinedSchema.class, name = "COMBO_COMBINED"),
    @JsonSubTypes.Type(value = PlayerEventSchema.BoosterUsedSchema.class, name = "BOOSTER_USED"),
    @JsonSubTypes.Type(value = PlayerEventSchema.LivesLostSchema.class, name = "LIVES_LOST"),
    @JsonSubTypes.Type(value = PlayerEventSchema.LivesRechargedSchema.class, name = "LIVES_RECHARGED"),
    @JsonSubTypes.Type(value = PlayerEventSchema.LevelResultSchema.class, name = "LEVEL_RESULT"),
    @JsonSubTypes.Type(value = PlayerEventSchema.ScoreGainedSchema.class, name = "SCORE_GAINED"),
    @JsonSubTypes.Type(value = PlayerEventSchema.StarGainedSchema.class, name = "STAR_GAINED"),
    @JsonSubTypes.Type(value = PlayerEventSchema.LevelEndSchema.class, name = "LEVEL_END"),
})
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@TypeAlias("PlayerEventSchema")
public class PlayerEventSchema {

    @Id
    private String eventId;

    private String playerId;

    private String gameSessionId;

    private long timestamp;

    private PlayerEventType playerEventType;

    private String levelId;

    private int level;

    private double moveProgress;

    private int moveMade; // Current move made

    private List<ImmutableObjectiveProgressWrapper> objectiveProgress;

    public PlayerEventSchema() {}

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public String getGameSessionId() {
        return gameSessionId;
    }

    public void setGameSessionId(String gameSessionId) {
        this.gameSessionId = gameSessionId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public PlayerEventType getPlayerEventType() {
        return playerEventType;
    }

    public void setPlayerEventType(PlayerEventType playerEventType) {
        this.playerEventType = playerEventType;
    }

    public String getLevelId() {
        return levelId;
    }

    public void setLevelId(String levelId) {
        this.levelId = levelId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public double getmoveProgress() {
        return moveProgress;
    }

    public void setmoveProgress(double moveProgress) {
        this.moveProgress = moveProgress;
    }

    public int getMoveMade() {
        return moveMade;
    }

    public void setMoveMade(int moveMade) {
        this.moveMade = moveMade;
    }

    public List<ImmutableObjectiveProgressWrapper> getObjectiveProgress() {
        return objectiveProgress;
    }

    public void setObjectiveProgress(List<ImmutableObjectiveProgressWrapper> objectiveProgress) {
        this.objectiveProgress = objectiveProgress;
    }

    private PlayerEventSchema(Builder builder) {
        eventId = builder.eventId;
        playerId = builder.playerId;
        gameSessionId = builder.gameSessionId;
        timestamp = builder.timestamp;
        playerEventType = builder.playerEventType;
        levelId = builder.levelId;
        level = builder.level;
        moveProgress = builder.moveProgress;
        moveMade = builder.moveMade;
        objectiveProgress = builder.objectiveProgress;
    }

    public static final class Builder {
        private String eventId;
        private String playerId;
        private String gameSessionId;
        private long timestamp;
        private PlayerEventType playerEventType;
        private String levelId;
        private int level;
        private double moveProgress;
        private int moveMade;
        private List<ImmutableObjectiveProgressWrapper> objectiveProgress;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withEventId(String val) {
            eventId = val;
            return this;
        }

        public Builder withPlayerId(String val) {
            playerId = val;
            return this;
        }

        public Builder withGameSessionId(String val) {
            gameSessionId = val;
            return this;
        }

        public Builder withTimestamp(long val) {
            timestamp = val;
            return this;
        }

        public Builder withPlayerEventType(PlayerEventType val) {
            playerEventType = val;
            return this;
        }

        public Builder withLevelId(String val) {
            levelId = val;
            return this;
        }

        public Builder withLevel(int val) {
            level = val;
            return this;
        }

        public Builder withmoveProgress(double val) {
            moveProgress = val;
            return this;
        }

        public Builder withMoveMade(int val) {
            moveMade = val;
            return this;
        }

        public Builder withObjectiveProgress(List<ImmutableObjectiveProgressWrapper> val) {
            objectiveProgress = val;
            return this;
        }

        public PlayerEventSchema build() {
            return new PlayerEventSchema(this);
        }
    }

    @Override
    public String toString() {
        return "PlayerEventSchema{" + ", eventId='"
                + eventId + '\'' + ", playerId='"
                + playerId + '\'' + ", gameSessionId='"
                + gameSessionId + '\'' + ", timestamp="
                + timestamp + ", playerEventType='"
                + playerEventType + '\'' + ", levelId='"
                + levelId + '\'' + ", level="
                + level + ", moveProgress="
                + moveProgress + ", moveMade="
                + moveMade + ", objectiveProgress="
                + objectiveProgress + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        PlayerEventSchema that = (PlayerEventSchema) object;
        return timestamp == that.timestamp
                && level == that.level
                && Double.compare(moveProgress, that.moveProgress) == 0
                && moveMade == that.moveMade
                && Objects.equals(eventId, that.eventId)
                && Objects.equals(playerId, that.playerId)
                && Objects.equals(gameSessionId, that.gameSessionId)
                && playerEventType == that.playerEventType
                && Objects.equals(levelId, that.levelId)
                && Objects.equals(objectiveProgress, that.objectiveProgress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                eventId,
                playerId,
                gameSessionId,
                timestamp,
                playerEventType,
                levelId,
                level,
                moveProgress,
                moveMade,
                objectiveProgress);
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("LevelStartSchema")
    public static class LevelStartSchema extends PlayerEventSchema {
        private List<CandyDropWrapper> candyDrop;

        public List<CandyDropWrapper> getCandyDrop() {
            return candyDrop;
        }

        public void setCandyDrop(List<CandyDropWrapper> candyDrop) {
            this.candyDrop = candyDrop;
        }

        @Override
        public String toString() {
            return "LevelStartSchema{" + "candyDrop=" + candyDrop + '}' + super.toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            if (!super.equals(object)) {
                return false;
            }
            LevelStartSchema that = (LevelStartSchema) object;
            return Objects.equals(candyDrop, that.candyDrop);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), candyDrop);
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("MoveMadeSchema")
    public static class MoveMadeSchema extends PlayerEventSchema {
        private List<CandyDropWrapper> candyDrop;

        public List<CandyDropWrapper> getCandyDrop() {
            return candyDrop;
        }

        public void setCandyDrop(List<CandyDropWrapper> candyDrop) {
            this.candyDrop = candyDrop;
        }

        @Override
        public String toString() {
            return "MoveMadeSchema{" + "candyDrop=" + candyDrop + '}' + super.toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            if (!super.equals(object)) {
                return false;
            }
            MoveMadeSchema that = (MoveMadeSchema) object;
            return Objects.equals(candyDrop, that.candyDrop);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), candyDrop);
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("SpecialCandyMatchedSchema")
    public static class SpecialCandyMatchedSchema extends PlayerEventSchema {
        private List<CandyDropWrapper> candyDrop;
        private List<SpecialCandyMatchedWrapper> specialCandyMatched;

        public List<CandyDropWrapper> getCandyDrop() {
            return candyDrop;
        }

        public void setCandyDrop(List<CandyDropWrapper> candyDrop) {
            this.candyDrop = candyDrop;
        }

        public List<SpecialCandyMatchedWrapper> getSpecialCandyMatched() {
            return specialCandyMatched;
        }

        public void setSpecialCandyMatched(List<SpecialCandyMatchedWrapper> specialCandyMatched) {
            this.specialCandyMatched = specialCandyMatched;
        }

        @Override
        public String toString() {
            return "SpecialCandyMatchedSchema{" + "candyDrop="
                    + candyDrop + ", specialCandyMatched="
                    + specialCandyMatched + '}'
                    + super.toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            if (!super.equals(object)) {
                return false;
            }
            SpecialCandyMatchedSchema that = (SpecialCandyMatchedSchema) object;
            return Objects.equals(candyDrop, that.candyDrop)
                    && Objects.equals(specialCandyMatched, that.specialCandyMatched);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), candyDrop, specialCandyMatched);
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("ComboCombinedSchema")
    public static class ComboCombinedSchema extends PlayerEventSchema {
        private List<CandyDropWrapper> candyDrop;
        private List<ComboCombinedWrapper> comboCombined;

        public List<CandyDropWrapper> getCandyDrop() {
            return candyDrop;
        }

        public void setCandyDrop(List<CandyDropWrapper> candyDrop) {
            this.candyDrop = candyDrop;
        }

        public List<ComboCombinedWrapper> getComboCombined() {
            return comboCombined;
        }

        public void setComboCombined(List<ComboCombinedWrapper> comboCombined) {
            this.comboCombined = comboCombined;
        }

        @Override
        public String toString() {
            return "ComboCombinedSchema{" + "candyDrop="
                    + candyDrop + ", comboCombined="
                    + comboCombined + '}'
                    + super.toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            if (!super.equals(object)) {
                return false;
            }
            ComboCombinedSchema that = (ComboCombinedSchema) object;
            return Objects.equals(candyDrop, that.candyDrop) && Objects.equals(comboCombined, that.comboCombined);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), candyDrop, comboCombined);
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("BoosterUsedSchema")
    public static class BoosterUsedSchema extends PlayerEventSchema {
        private List<CandyDropWrapper> candyDrop;
        private List<BoosterUsedWrapper> boosterUsed;

        public List<CandyDropWrapper> getCandyDrop() {
            return candyDrop;
        }

        public void setCandyDrop(List<CandyDropWrapper> candyDrop) {
            this.candyDrop = candyDrop;
        }

        public List<BoosterUsedWrapper> getBoosterUsed() {
            return boosterUsed;
        }

        public void setBoosterUsed(List<BoosterUsedWrapper> boosterUsed) {
            this.boosterUsed = boosterUsed;
        }

        @Override
        public String toString() {
            return "BoosterUsedSchema{" + "candyDrop="
                    + candyDrop + ", boosterUsed="
                    + boosterUsed + '}'
                    + super.toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            if (!super.equals(object)) {
                return false;
            }
            BoosterUsedSchema that = (BoosterUsedSchema) object;
            return Objects.equals(candyDrop, that.candyDrop) && Objects.equals(boosterUsed, that.boosterUsed);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), candyDrop, boosterUsed);
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("LivesLostSchema")
    public static class LivesLostSchema extends PlayerEventSchema {
        private int livesBeforeStart;
        private int livesLost;

        public int getLivesBeforeStart() {
            return livesBeforeStart;
        }

        public void setLivesBeforeStart(int livesBeforeStart) {
            this.livesBeforeStart = livesBeforeStart;
        }

        public int getLivesLost() {
            return livesLost;
        }

        public void setLivesLost(int livesLost) {
            this.livesLost = livesLost;
        }

        @Override
        public String toString() {
            return "LivesLostSchema{" + "livesBeforeStart="
                    + livesBeforeStart + ", livesLost="
                    + livesLost + '}'
                    + super.toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            if (!super.equals(object)) {
                return false;
            }
            LivesLostSchema that = (LivesLostSchema) object;
            return livesBeforeStart == that.livesBeforeStart && livesLost == that.livesLost;
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), livesBeforeStart, livesLost);
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("LivesRechargedSchema")
    public static class LivesRechargedSchema extends PlayerEventSchema {
        private int livesBeforeStart;
        private int livesRecharged;

        public int getLivesBeforeStart() {
            return livesBeforeStart;
        }

        public void setLivesBeforeStart(int livesBeforeStart) {
            this.livesBeforeStart = livesBeforeStart;
        }

        public int getLivesRecharged() {
            return livesRecharged;
        }

        public void setLivesRecharged(int livesRecharged) {
            this.livesRecharged = livesRecharged;
        }

        @Override
        public String toString() {
            return "LivesRechargedSchema{" + "livesBeforeStart="
                    + livesBeforeStart + ", livesRecharged="
                    + livesRecharged + '}'
                    + super.toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            if (!super.equals(object)) {
                return false;
            }
            LivesRechargedSchema that = (LivesRechargedSchema) object;
            return livesBeforeStart == that.livesBeforeStart && livesRecharged == that.livesRecharged;
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), livesBeforeStart, livesRecharged);
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("LevelResultSchema")
    public static class LevelResultSchema extends PlayerEventSchema {
        private Result levelResult;

        public Result getLevelResult() {
            return levelResult;
        }

        public void setLevelResult(Result levelResult) {
            this.levelResult = levelResult;
        }

        @Override
        public String toString() {
            return "LevelResultSchema{" + "levelResult='" + levelResult + '\'' + '}' + super.toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            if (!super.equals(object)) {
                return false;
            }
            LevelResultSchema that = (LevelResultSchema) object;
            return Objects.equals(levelResult, that.levelResult);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), levelResult);
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("ScoreGainedSchema")
    public static class ScoreGainedSchema extends PlayerEventSchema {
        private int score; // score gained at the end of each game session

        public int getScore() {
            return score;
        }

        public void setScore(int score) {
            this.score = score;
        }

        @Override
        public String toString() {
            return "ScoreGainedSchema{" + "score=" + score + '}' + super.toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            if (!super.equals(object)) {
                return false;
            }
            ScoreGainedSchema that = (ScoreGainedSchema) object;
            return score == that.score;
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), score);
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("StarGainedSchema")
    public static class StarGainedSchema extends PlayerEventSchema {
        private int star; // star gained at the end of each game session

        public int getStar() {
            return star;
        }

        public void setStar(int star) {
            this.star = star;
        }

        @Override
        public String toString() {
            return "StarGainedSchema{" + "star=" + star + '}' + super.toString();
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }
            if (!super.equals(object)) {
                return false;
            }
            StarGainedSchema that = (StarGainedSchema) object;
            return star == that.star;
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), star);
        }
    }

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("LevelEndSchema")
    public static class LevelEndSchema extends PlayerEventSchema {}

    // Wrapper for Map<BoardElement, Integer> candyDrop:
    @Value.Immutable
    @JsonSerialize(as = ImmutableCandyDropWrapper.class)
    @JsonDeserialize(as = ImmutableCandyDropWrapper.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("CandyDropWrapper")
    public interface CandyDropWrapper {

        @JsonProperty("name")
        String getName(); // "RED", "STRIPED_CANDY", "BLOCKER_JELLY", ...

        @JsonProperty("amount")
        int getAmount();
    }

    // Wrapper for Map<CandyName, Integer> specialCandyMatched:
    @Value.Immutable
    @JsonSerialize(as = ImmutableSpecialCandyMatchedWrapper.class)
    @JsonDeserialize(as = ImmutableSpecialCandyMatchedWrapper.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("SpecialCandyMatchedWrapper")
    public interface SpecialCandyMatchedWrapper {

        @JsonProperty("special_candy_matched")
        CandyName getSpecialCandyMatched();

        @JsonProperty("amount")
        int getAmount();
    }

    // Wrapper for Map<Combo, Integer> comboCombined:
    @Value.Immutable
    @JsonSerialize(as = ImmutableComboCombinedWrapper.class)
    @JsonDeserialize(as = ImmutableComboCombinedWrapper.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("ComboCombinedWrapper")
    public interface ComboCombinedWrapper {

        @JsonProperty("combo")
        String getCombo();

        @JsonProperty("amount")
        int getAmount();
    }

    // Wrapper for Map<BoosterName, Integer> boosterUsed:
    @Value.Immutable
    @JsonSerialize(as = ImmutableBoosterUsedWrapper.class)
    @JsonDeserialize(as = ImmutableBoosterUsedWrapper.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("BoosterUsedWrapper")
    public interface BoosterUsedWrapper {

        @JsonProperty("booster_used")
        BoosterName getBoosterUsed();

        @JsonProperty("amount")
        int getAmount();
    }

    // Wrapper for Map<BoardElement, Integer> objectiveProgress:
    @Value.Immutable
    @JsonSerialize(as = ImmutableObjectiveProgressWrapper.class)
    @JsonDeserialize(as = ImmutableObjectiveProgressWrapper.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("ObjectiveProgressWrapper")
    public interface ObjectiveProgressWrapper {

        @JsonProperty("objective")
        String getObjective();

        @JsonProperty("progress")
        int getProgress();
    }
}
