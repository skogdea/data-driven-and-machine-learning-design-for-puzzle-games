package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.gamesession.schema;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Result;
import jakarta.persistence.Id;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.annotation.TypeAlias;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@TypeAlias("GameSessionSchema")
public class GameSessionSchema {

    @Id
    private String gameSessionId;

    private String playerId;

    private String levelId; // current level id

    private int level; // current level

    private Instant startTime;

    private Instant endTime;

    private Result levelResult;

    private int totalMovesMade;

    private int score;

    private Map<PlayerEventType, String> playerEventMappingEventId;

    public GameSessionSchema() {}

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

    public Result getLevelResult() {
        return levelResult;
    }

    public void setLevelResult(Result levelResult) {
        this.levelResult = levelResult;
    }

    public int getTotalMovesMade() {
        return totalMovesMade;
    }

    public void setTotalMovesMade(int totalMovesMade) {
        this.totalMovesMade = totalMovesMade;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public Map<PlayerEventType, String> getPlayerEventMappingEventId() {
        return playerEventMappingEventId;
    }

    public void setPlayerEventMappingEventId(Map<PlayerEventType, String> playerEventMappingEventId) {
        this.playerEventMappingEventId = playerEventMappingEventId;
    }

    private GameSessionSchema(GameSessionSchema.Builder builder) {
        gameSessionId = builder.gameSessionId;
        playerId = builder.playerId;
        levelId = builder.levelId;
        level = builder.level;
        startTime = builder.startTime;
        endTime = builder.endTime;
        levelResult = builder.levelResult;
        totalMovesMade = builder.totalMovesMade;
        score = builder.score;
        playerEventMappingEventId = builder.playerEventMappingEventId;
    }

    public static final class Builder {
        private String gameSessionId;
        private String playerId;
        private String levelId;
        private int level;
        private Instant startTime;
        private Instant endTime;
        private Result levelResult;
        private int totalMovesMade;
        private int score;
        private Map<PlayerEventType, String> playerEventMappingEventId;

        private Builder() {}

        public static GameSessionSchema.Builder newBuilder() {
            return new GameSessionSchema.Builder();
        }

        public GameSessionSchema.Builder withGameSessionId(String val) {
            gameSessionId = val;
            return this;
        }

        public GameSessionSchema.Builder withPlayerId(String val) {
            playerId = val;
            return this;
        }

        public GameSessionSchema.Builder withLevelId(String val) {
            levelId = val;
            return this;
        }

        public GameSessionSchema.Builder withLevel(int val) {
            level = val;
            return this;
        }

        public GameSessionSchema.Builder withStartTime(Instant val) {
            startTime = val;
            return this;
        }

        public GameSessionSchema.Builder withEndTime(Instant val) {
            endTime = val;
            return this;
        }

        public GameSessionSchema.Builder withLevelResult(Result val) {
            levelResult = val;
            return this;
        }

        public GameSessionSchema.Builder withTotalMovesMade(int val) {
            totalMovesMade = val;
            return this;
        }

        public GameSessionSchema.Builder withScore(int val) {
            score = val;
            return this;
        }

        public GameSessionSchema.Builder withPlayerEventMappingEventId(Map<PlayerEventType, String> val) {
            playerEventMappingEventId = val;
            return this;
        }

        public GameSessionSchema build() {
            return new GameSessionSchema(this);
        }
    }

    @Override
    public String toString() {
        return "GameSessionSchema{" + ", gameSessionId='"
                + gameSessionId + '\'' + ", playerId='"
                + playerId + '\'' + ", levelId='"
                + levelId + '\'' + ", level="
                + level + ", startTime="
                + startTime + ", endTime="
                + endTime + ", levelResult="
                + levelResult + ", totalMovesMade="
                + totalMovesMade + ", score="
                + score + ", playerEventMappingEventId="
                + playerEventMappingEventId + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        GameSessionSchema that = (GameSessionSchema) object;
        return level == that.level
                && totalMovesMade == that.totalMovesMade
                && score == that.score
                && Objects.equals(gameSessionId, that.gameSessionId)
                && Objects.equals(playerId, that.playerId)
                && Objects.equals(levelId, that.levelId)
                && Objects.equals(startTime, that.startTime)
                && Objects.equals(endTime, that.endTime)
                && levelResult == that.levelResult
                && Objects.equals(playerEventMappingEventId, that.playerEventMappingEventId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                gameSessionId,
                playerId,
                levelId,
                level,
                startTime,
                endTime,
                levelResult,
                totalMovesMade,
                score,
                playerEventMappingEventId);
    }
}
