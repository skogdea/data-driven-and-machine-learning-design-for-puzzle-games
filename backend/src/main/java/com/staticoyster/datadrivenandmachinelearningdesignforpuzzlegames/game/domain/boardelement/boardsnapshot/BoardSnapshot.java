package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.BoardElement;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.LevelType;
import jakarta.persistence.Id;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class BoardSnapshot {

    @Id
    private String snapshotId;

    private long timestamp;

    private String levelId;

    private int level;

    private LevelType levelType;

    private String gameSessionId;

    private String eventId;

    private int moveLimit;

    // How much progress has been made against the objectives of different level type: e.g. in Jelly Level how many
    // (double) jellies have been cleared. When compare it against level objectives, it will get whether objectives are
    // achieved.
    private Map<BoardElement, Integer> objectiveProgress; // cumulative

    private int moveLeft;

    private List<Tile> tiles;

    public BoardSnapshot() {}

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

    public Map<BoardElement, Integer> getObjectiveProgress() {
        return objectiveProgress;
    }

    public void setObjectiveProgress(Map<BoardElement, Integer> objectiveProgress) {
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

    public void setTiles(List<Tile> tiles) {
        this.tiles = tiles;
    }

    private BoardSnapshot(Builder builder) {
        snapshotId = builder.snapshotId;
        timestamp = builder.timestamp;
        levelId = builder.levelId;
        level = builder.level;
        levelType = builder.levelType;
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
        private String gameSessionId;
        private String eventId;
        private int moveLimit;
        private Map<BoardElement, Integer> objectiveProgress;
        private int moveLeft;
        private List<Tile> tiles;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withSnapshotId(String val) {
            snapshotId = val;
            return this;
        }

        public Builder withTimestamp(long val) {
            timestamp = val;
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

        public Builder withLevelType(LevelType val) {
            levelType = val;
            return this;
        }

        public Builder withGameSessionId(String val) {
            gameSessionId = val;
            return this;
        }

        public Builder withEventId(String val) {
            eventId = val;
            return this;
        }

        public Builder withMoveLimit(int val) {
            moveLimit = val;
            return this;
        }

        public Builder withObjectiveProgress(Map<BoardElement, Integer> val) {
            objectiveProgress = val;
            return this;
        }

        public Builder withMoveLeft(int val) {
            moveLeft = val;
            return this;
        }

        public Builder withTiles(List<Tile> val) {
            tiles = val;
            return this;
        }

        public BoardSnapshot build() {
            return new BoardSnapshot(this);
        }
    }

    @Override
    public String toString() {
        return "BoardSnapshot{" + ", snapshotId='"
                + snapshotId + '\'' + ", timestamp="
                + timestamp + ", levelId='"
                + levelId + '\'' + ", level="
                + level + ", levelType="
                + levelType + ", gameSessionId='"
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
        BoardSnapshot that = (BoardSnapshot) object;
        return timestamp == that.timestamp
                && level == that.level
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
                gameSessionId,
                eventId,
                moveLimit,
                objectiveProgress,
                moveLeft,
                tiles);
    }
}
