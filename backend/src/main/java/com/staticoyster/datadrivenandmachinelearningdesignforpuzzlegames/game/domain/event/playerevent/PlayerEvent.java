package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.BoardElement;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.Combo;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Result;
import jakarta.persistence.Id;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class PlayerEvent {

    @Id
    private String eventId;

    private String playerId;

    private int livesBeforeStart;

    private String gameSessionId;

    private long timestamp;

    private PlayerEventType playerEventType;

    private String levelId; // current level id

    private int level;

    private Map<CandyName, Integer> specialCandyMatched;

    private Map<Combo, Integer> comboCombined;

    private Map<BoosterName, Integer> boosterUsed;

    private int livesLost;

    private int livesRecharged;

    private int moveMade; // Current move made

    // How much progress has been made against the objectives of different level type: e.g. in Jelly Level how many
    // (double) jellies have been cleared. When compare it against level objectives, it will get whether objectives are
    // achieved.
    private Map<BoardElement, Integer> objectiveProgress;

    private Result levelResult;

    private int score; // score gained at the end of each game session

    private int star; // star gained at the end of each game session

    private Map<BoardElement, Integer> candyDrop;

    private Map<String, Object> extraData;

    public PlayerEvent() {}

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

    public int getLivesBeforeStart() {
        return livesBeforeStart;
    }

    public void setLivesBeforeStart(int livesBeforeStart) {
        this.livesBeforeStart = livesBeforeStart;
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

    public Map<CandyName, Integer> getSpecialCandyMatched() {
        return specialCandyMatched;
    }

    public void setSpecialCandyMatched(Map<CandyName, Integer> specialCandyMatched) {
        this.specialCandyMatched = specialCandyMatched;
    }

    public Map<Combo, Integer> getComboCombined() {
        return comboCombined;
    }

    public void setComboCombined(Map<Combo, Integer> comboCombined) {
        this.comboCombined = comboCombined;
    }

    public Map<BoosterName, Integer> getBoosterUsed() {
        return boosterUsed;
    }

    public void setBoosterUsed(Map<BoosterName, Integer> boosterUsed) {
        this.boosterUsed = boosterUsed;
    }

    public int getLivesLost() {
        return livesLost;
    }

    public void setLivesLost(int livesLost) {
        this.livesLost = livesLost;
    }

    public int getLivesRecharged() {
        return livesRecharged;
    }

    public void setLivesRecharged(int livesRecharged) {
        this.livesRecharged = livesRecharged;
    }

    public int getMoveMade() {
        return moveMade;
    }

    public void setMoveMade(int moveMade) {
        this.moveMade = moveMade;
    }

    public Map<BoardElement, Integer> getObjectiveProgress() {
        return objectiveProgress;
    }

    public void setObjectiveProgress(Map<BoardElement, Integer> objectiveProgress) {
        this.objectiveProgress = objectiveProgress;
    }

    public Result getLevelResult() {
        return levelResult;
    }

    public void setLevelResult(Result levelResult) {
        this.levelResult = levelResult;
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

    public Map<BoardElement, Integer> getCandyDrop() {
        return candyDrop;
    }

    public void setCandyDrop(Map<BoardElement, Integer> candyDrop) {
        this.candyDrop = candyDrop;
    }

    public Map<String, Object> getExtraData() {
        return extraData;
    }

    public void setExtraData(Map<String, Object> extraData) {
        this.extraData = extraData;
    }

    private PlayerEvent(Builder builder) {
        eventId = builder.eventId;
        playerId = builder.playerId;
        livesBeforeStart = builder.livesBeforeStart;
        gameSessionId = builder.gameSessionId;
        timestamp = builder.timestamp;
        playerEventType = builder.playerEventType;
        levelId = builder.levelId;
        level = builder.level;
        specialCandyMatched = builder.specialCandyMatched;
        comboCombined = builder.comboCombined;
        boosterUsed = builder.boosterUsed;
        moveMade = builder.moveMade;
        objectiveProgress = builder.objectiveProgress;
        livesLost = builder.livesLost;
        livesRecharged = builder.livesRecharged;
        levelResult = builder.levelResult;
        score = builder.score;
        star = builder.star;
        candyDrop = builder.candyDrop;
        extraData = builder.extraData;
    }

    public static final class Builder {
        private String eventId;
        private String playerId;
        private int livesBeforeStart;
        private String gameSessionId;
        private long timestamp;
        private PlayerEventType playerEventType;
        private String levelId;
        private int level;
        private Map<CandyName, Integer> specialCandyMatched;
        private Map<Combo, Integer> comboCombined;
        private Map<BoosterName, Integer> boosterUsed;
        private int livesLost;
        private int livesRecharged;
        private int moveMade;
        private Map<BoardElement, Integer> objectiveProgress;
        private Result levelResult;
        private int score;
        private int star;
        private Map<BoardElement, Integer> candyDrop;
        private Map<String, Object> extraData;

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

        public Builder withLivesBeforeStart(int val) {
            livesBeforeStart = val;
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

        public Builder withSpecialCandyMatched(Map<CandyName, Integer> val) {
            specialCandyMatched = val;
            return this;
        }

        public Builder withComboCombined(Map<Combo, Integer> val) {
            comboCombined = val;
            return this;
        }

        public Builder withBoosterUsed(Map<BoosterName, Integer> val) {
            boosterUsed = val;
            return this;
        }

        public Builder withLivesLost(int val) {
            livesLost = val;
            return this;
        }

        public Builder withLivesRecharged(int val) {
            livesRecharged = val;
            return this;
        }

        public Builder withMoveMade(int val) {
            moveMade = val;
            return this;
        }

        public Builder withObjectiveProgress(Map<BoardElement, Integer> val) {
            objectiveProgress = val;
            return this;
        }

        public Builder withLevelResult(Result val) {
            levelResult = val;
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

        public Builder withCandyDrop(Map<BoardElement, Integer> val) {
            candyDrop = val;
            return this;
        }

        public Builder withExtraData(Map<String, Object> val) {
            extraData = val;
            return this;
        }

        public PlayerEvent build() {
            return new PlayerEvent(this);
        }
    }

    @Override
    public String toString() {
        return "PlayerEvent{" + ", eventId='"
                + eventId + '\'' + ", playerId='"
                + playerId + '\'' + ", livesBeforeStart="
                + livesBeforeStart + ", gameSessionId='"
                + gameSessionId + '\'' + ", timestamp="
                + timestamp + ", playerEventType="
                + playerEventType + ", levelId='"
                + levelId + '\'' + ", level="
                + level + ", specialCandyMatched="
                + specialCandyMatched + ", comboCombined="
                + comboCombined + ", boosterUsed="
                + boosterUsed + ", livesLost="
                + livesLost + ", livesRecharged="
                + livesRecharged + ", moveMade="
                + moveMade + ", objectiveProgress="
                + objectiveProgress + ", levelResult="
                + levelResult + ", score="
                + score + ", star="
                + star + ", candyDrop="
                + candyDrop + ", extraData="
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
        PlayerEvent that = (PlayerEvent) object;
        return livesBeforeStart == that.livesBeforeStart
                && timestamp == that.timestamp
                && level == that.level
                && livesLost == that.livesLost
                && livesRecharged == that.livesRecharged
                && moveMade == that.moveMade
                && score == that.score
                && star == that.star
                && Objects.equals(eventId, that.eventId)
                && Objects.equals(playerId, that.playerId)
                && Objects.equals(gameSessionId, that.gameSessionId)
                && playerEventType == that.playerEventType
                && Objects.equals(levelId, that.levelId)
                && Objects.equals(specialCandyMatched, that.specialCandyMatched)
                && Objects.equals(comboCombined, that.comboCombined)
                && Objects.equals(boosterUsed, that.boosterUsed)
                && Objects.equals(objectiveProgress, that.objectiveProgress)
                && levelResult == that.levelResult
                && Objects.equals(candyDrop, that.candyDrop)
                && Objects.equals(extraData, that.extraData);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                eventId,
                playerId,
                livesBeforeStart,
                gameSessionId,
                timestamp,
                playerEventType,
                levelId,
                level,
                specialCandyMatched,
                comboCombined,
                boosterUsed,
                livesLost,
                livesRecharged,
                moveMade,
                objectiveProgress,
                levelResult,
                score,
                star,
                candyDrop,
                extraData);
    }
}
