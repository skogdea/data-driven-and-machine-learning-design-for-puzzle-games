package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.elementdrop;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import jakarta.persistence.Id;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class CandyDrop implements ElementDrop {

    @Id
    private String boardElement;

    private String gameSessionId;

    private long timestamp;

    private PlayerEventType playerEventType;

    private String levelId;

    private int level;

    private Map<CandyName, Integer> candy;

    private Map<String, Object> extraData;

    public CandyDrop() {}

    public String getBoardElement() {
        return boardElement;
    }

    public void setBoardElement(String boardElement) {
        this.boardElement = boardElement;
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

    public Map<CandyName, Integer> getCandy() {
        return candy;
    }

    public void setCandy(Map<CandyName, Integer> candy) {
        this.candy = candy;
    }

    public Map<String, Object> getExtraData() {
        return extraData;
    }

    public void setExtraData(Map<String, Object> extraData) {
        this.extraData = extraData;
    }

    private CandyDrop(Builder builder) {
        boardElement = builder.boardElement;
        gameSessionId = builder.gameSessionId;
        timestamp = builder.timestamp;
        playerEventType = builder.playerEventType;
        levelId = builder.levelId;
        level = builder.level;
        candy = builder.candy;
        extraData = builder.extraData;
    }

    public static final class Builder {
        private String boardElement;
        private String gameSessionId;
        private long timestamp;
        private PlayerEventType playerEventType;
        private String levelId;
        private int level;
        private Map<CandyName, Integer> candy;
        private Map<String, Object> extraData;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withBoardElement(String val) {
            boardElement = val;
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

        public Builder withCandy(Map<CandyName, Integer> val) {
            candy = val;
            return this;
        }

        public Builder withExtraData(Map<String, Object> val) {
            extraData = val;
            return this;
        }

        public CandyDrop build() {
            return new CandyDrop(this);
        }
    }

    @Override
    public String toString() {
        return "CandyDrop{" + "boardElement='"
                + boardElement + '\'' + ", gameSessionId='"
                + gameSessionId + '\'' + ", timestamp="
                + timestamp + ", playerEventType="
                + playerEventType + ", levelId='"
                + levelId + '\'' + ", level="
                + level + ", candy="
                + candy + ", extraData="
                + extraData + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        CandyDrop candyDrop = (CandyDrop) object;
        return timestamp == candyDrop.timestamp
                && level == candyDrop.level
                && Objects.equals(boardElement, candyDrop.boardElement)
                && Objects.equals(gameSessionId, candyDrop.gameSessionId)
                && playerEventType == candyDrop.playerEventType
                && Objects.equals(levelId, candyDrop.levelId)
                && Objects.equals(candy, candyDrop.candy)
                && Objects.equals(extraData, candyDrop.extraData);
    }

    @Override
    public int hashCode() {
        return Objects.hash(boardElement, gameSessionId, timestamp, playerEventType, levelId, level, candy, extraData);
    }
}
