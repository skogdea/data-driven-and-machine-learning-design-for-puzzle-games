package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.schema;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot.Tile;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.LevelType;
import jakarta.persistence.Id;
import java.util.List;
import java.util.Objects;
import org.immutables.value.Value;
import org.springframework.data.annotation.TypeAlias;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@TypeAlias("BoardSnapshotSchema")
public class BoardSnapshotSchema {

    @Id
    private String snapshotId;

    private long timestamp;

    private String levelId;

    private int level;

    private LevelType levelType;

    private double moveProgress;

    private String gameSessionId;

    private String eventId;

    private int moveLimit;

    // How much progress has been made against the objectives of different level type: e.g. in Jelly Level how many
    // (double) jellies have been cleared. When compare it against level objectives, it will get whether objectives are
    // achieved.
    private List<ImmutableObjectiveProgressWrapper> objectiveProgress; // cumulative

    private int moveLeft;

    private List<Tile> tiles;

    public BoardSnapshotSchema() {}

    public String getSnapshotId() {
        return snapshotId;
    }

    public void setSnapshotId(String snapshotId) {
        this.snapshotId = snapshotId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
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

    public LevelType getLevelType() {
        return levelType;
    }

    public void setLevelType(LevelType levelType) {
        this.levelType = levelType;
    }

    public double getMoveProgress() {
        return moveProgress;
    }

    public void setMoveProgress(double moveProgress) {
        this.moveProgress = moveProgress;
    }

    public String getGameSessionId() {
        return gameSessionId;
    }

    public void setGameSessionId(String gameSessionId) {
        this.gameSessionId = gameSessionId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public int getMoveLimit() {
        return moveLimit;
    }

    public void setMoveLimit(int moveLimit) {
        this.moveLimit = moveLimit;
    }

    public List<ImmutableObjectiveProgressWrapper> getObjectiveProgress() {
        return objectiveProgress;
    }

    public void setObjectiveProgress(List<ImmutableObjectiveProgressWrapper> objectiveProgress) {
        this.objectiveProgress = objectiveProgress;
    }

    public int getMoveLeft() {
        return moveLeft;
    }

    public void setMoveLeft(int moveLeft) {
        this.moveLeft = moveLeft;
    }

    public List<Tile> getTiles() {
        return tiles;
    }

    public void setTiles(List<Tile> tileDtos) {
        this.tiles = tileDtos;
    }

    private BoardSnapshotSchema(BoardSnapshotSchema.Builder builder) {
        snapshotId = builder.snapshotId;
        timestamp = builder.timestamp;
        levelId = builder.levelId;
        level = builder.level;
        levelType = builder.levelType;
        moveProgress = builder.moveProgress;
        gameSessionId = builder.gameSessionId;
        eventId = builder.eventId;
        moveLimit = builder.moveLimit;
        objectiveProgress = builder.objectiveProgress;
        moveLeft = builder.moveLeft;
        tiles = builder.tiles;
    }

    public static final class Builder {
        private String snapshotId;
        private long timestamp;
        private String levelId;
        private int level;
        private LevelType levelType;
        private double moveProgress;
        private String gameSessionId;
        private String eventId;
        private int moveLimit;
        private List<ImmutableObjectiveProgressWrapper> objectiveProgress;
        private int moveLeft;
        private List<Tile> tiles;

        private Builder() {}

        public static BoardSnapshotSchema.Builder newBuilder() {
            return new BoardSnapshotSchema.Builder();
        }

        public BoardSnapshotSchema.Builder withSnapshotId(String val) {
            snapshotId = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withTimestamp(long val) {
            timestamp = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withLevelId(String val) {
            levelId = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withLevel(int val) {
            level = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withLevelType(LevelType val) {
            levelType = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withmoveProgress(double val) {
            moveProgress = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withGameSessionId(String val) {
            gameSessionId = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withEventId(String val) {
            eventId = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withMoveLimit(int val) {
            moveLimit = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withObjectiveProgress(List<ImmutableObjectiveProgressWrapper> val) {
            objectiveProgress = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withMoveLeft(int val) {
            moveLeft = val;
            return this;
        }

        public BoardSnapshotSchema.Builder withTiles(List<Tile> val) {
            tiles = val;
            return this;
        }

        public BoardSnapshotSchema build() {
            return new BoardSnapshotSchema(this);
        }
    }

    @Override
    public String toString() {
        return "BoardSnapshotSchema{" + ", snapshotId='"
                + snapshotId + '\'' + ", timestamp="
                + timestamp + ", levelId='"
                + levelId + '\'' + ", level="
                + level + ", levelType="
                + levelType + ", moveProgress="
                + moveProgress + ", gameSessionId='"
                + gameSessionId + '\'' + ", eventId='"
                + eventId + '\'' + ", moveLimit="
                + moveLimit + ", objectiveProgress="
                + objectiveProgress + ", moveLeft="
                + moveLeft + ", tiles="
                + tiles + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        BoardSnapshotSchema that = (BoardSnapshotSchema) object;
        return timestamp == that.timestamp
                && level == that.level
                && Double.compare(moveProgress, that.moveProgress) == 0
                && moveLimit == that.moveLimit
                && moveLeft == that.moveLeft
                && Objects.equals(snapshotId, that.snapshotId)
                && Objects.equals(levelId, that.levelId)
                && levelType == that.levelType
                && Objects.equals(gameSessionId, that.gameSessionId)
                && Objects.equals(eventId, that.eventId)
                && Objects.equals(objectiveProgress, that.objectiveProgress)
                && Objects.equals(tiles, that.tiles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                snapshotId,
                timestamp,
                levelId,
                level,
                levelType,
                moveProgress,
                gameSessionId,
                eventId,
                moveLimit,
                objectiveProgress,
                moveLeft,
                tiles);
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
