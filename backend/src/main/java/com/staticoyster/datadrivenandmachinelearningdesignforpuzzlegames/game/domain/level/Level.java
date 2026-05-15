package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.ingredient.IngredientName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.blocker.BlockerName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.mechanism.MechanismName;
import jakarta.persistence.Id;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Level {
    /*
    In this class, all attributes are metadata/blueprint of each level.
     */

    @Id
    private String levelId;

    private int level;

    private LevelType levelType;

    private Map<LevelObjective, Integer> levelObjective;

    private int moveLimit;

    private TargetScoreToGainStar targetScoreToGainStar;

    private Map<CandyName, Integer> candyDropBlueprintByCandy;

    private Map<BoosterName, Integer> candyDropBlueprintByBooster;

    private Map<IngredientName, Integer> candyDropBlueprintByIngredient;

    private Map<BlockerName, Integer> candyDropBlueprintByBlocker;

    private Map<MechanismName, Integer> candyDropBlueprintByMechanism;

    public Level() {}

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

    public Map<LevelObjective, Integer> getLevelObjective() {
        return levelObjective;
    }

    public void setLevelObjective(Map<LevelObjective, Integer> levelObjective) {
        this.levelObjective = levelObjective;
    }

    public int getMoveLimit() {
        return moveLimit;
    }

    public void setMoveLimit(int moveLimit) {
        this.moveLimit = moveLimit;
    }

    public TargetScoreToGainStar getTargetScoreToGainStar() {
        return targetScoreToGainStar;
    }

    public void setTargetScoreToGainStar(TargetScoreToGainStar targetScoreToGainStar) {
        this.targetScoreToGainStar = targetScoreToGainStar;
    }

    public Map<CandyName, Integer> getCandyDropBlueprintByCandy() {
        return candyDropBlueprintByCandy;
    }

    public void setCandyDropBlueprintByCandy(Map<CandyName, Integer> candyDropBlueprintByCandy) {
        this.candyDropBlueprintByCandy = candyDropBlueprintByCandy;
    }

    public Map<BoosterName, Integer> getCandyDropBlueprintByBooster() {
        return candyDropBlueprintByBooster;
    }

    public void setCandyDropBlueprintByBooster(Map<BoosterName, Integer> candyDropBlueprintByBooster) {
        this.candyDropBlueprintByBooster = candyDropBlueprintByBooster;
    }

    public Map<IngredientName, Integer> getCandyDropBlueprintByIngredient() {
        return candyDropBlueprintByIngredient;
    }

    public void setCandyDropBlueprintByIngredient(Map<IngredientName, Integer> candyDropBlueprintByIngredient) {
        this.candyDropBlueprintByIngredient = candyDropBlueprintByIngredient;
    }

    public Map<BlockerName, Integer> getCandyDropBlueprintByBlocker() {
        return candyDropBlueprintByBlocker;
    }

    public void setCandyDropBlueprintByBlocker(Map<BlockerName, Integer> candyDropBlueprintByBlocker) {
        this.candyDropBlueprintByBlocker = candyDropBlueprintByBlocker;
    }

    public Map<MechanismName, Integer> getCandyDropBlueprintByMechanism() {
        return candyDropBlueprintByMechanism;
    }

    public void setCandyDropBlueprintByMechanism(Map<MechanismName, Integer> candyDropBlueprintByMechanism) {
        this.candyDropBlueprintByMechanism = candyDropBlueprintByMechanism;
    }

    private Level(Builder builder) {
        levelId = builder.levelId;
        level = builder.level;
        levelType = builder.levelType;
        levelObjective = builder.levelObjective;
        moveLimit = builder.moveLimit;
        targetScoreToGainStar = builder.targetScoreToGainStar;
        candyDropBlueprintByCandy = builder.candyDropBlueprintByCandy;
        candyDropBlueprintByBooster = builder.candyDropBlueprintByBooster;
        candyDropBlueprintByIngredient = builder.candyDropBlueprintByIngredient;
        candyDropBlueprintByBlocker = builder.candyDropBlueprintByBlocker;
        candyDropBlueprintByMechanism = builder.candyDropBlueprintByMechanism;
    }

    public static final class Builder {
        private String levelId;
        private int level;
        private LevelType levelType;
        private Map<LevelObjective, Integer> levelObjective;
        private int moveLimit;
        private TargetScoreToGainStar targetScoreToGainStar;
        private Map<CandyName, Integer> candyDropBlueprintByCandy;
        private Map<BoosterName, Integer> candyDropBlueprintByBooster;
        private Map<IngredientName, Integer> candyDropBlueprintByIngredient;
        private Map<BlockerName, Integer> candyDropBlueprintByBlocker;
        private Map<MechanismName, Integer> candyDropBlueprintByMechanism;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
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

        public Builder withLevelObjective(Map<LevelObjective, Integer> val) {
            levelObjective = val;
            return this;
        }

        public Builder withMoveLimit(int val) {
            moveLimit = val;
            return this;
        }

        public Builder withTargetScoreToGainStar(TargetScoreToGainStar val) {
            targetScoreToGainStar = val;
            return this;
        }

        public Builder withCandyDropBlueprintByCandy(Map<CandyName, Integer> val) {
            candyDropBlueprintByCandy = val;
            return this;
        }

        public Builder withCandyDropBlueprintByBooster(Map<BoosterName, Integer> val) {
            candyDropBlueprintByBooster = val;
            return this;
        }

        public Builder withCandyDropBlueprintByIngredient(Map<IngredientName, Integer> val) {
            candyDropBlueprintByIngredient = val;
            return this;
        }

        public Builder withCandyDropBlueprintByBlocker(Map<BlockerName, Integer> val) {
            candyDropBlueprintByBlocker = val;
            return this;
        }

        public Builder withCandyDropBlueprintByMechanism(Map<MechanismName, Integer> val) {
            candyDropBlueprintByMechanism = val;
            return this;
        }

        public Level build() {
            return new Level(this);
        }
    }

    @Override
    public String toString() {
        return "Level{" + ", levelId='"
                + levelId + '\'' + ", level="
                + level + ", levelType="
                + levelType + ", levelObjective="
                + levelObjective + ", moveLimit="
                + moveLimit + ", targetScoreToGainStar="
                + targetScoreToGainStar + ", candyDropBlueprintByCandy="
                + candyDropBlueprintByCandy + ", candyDropBlueprintByBooster="
                + candyDropBlueprintByBooster + ", candyDropBlueprintByIngredient="
                + candyDropBlueprintByIngredient + ", candyDropBlueprintByBlocker="
                + candyDropBlueprintByBlocker + ", candyDropBlueprintByMechanism="
                + candyDropBlueprintByMechanism + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Level that = (Level) object;
        return level == that.level
                && moveLimit == that.moveLimit
                && Objects.equals(levelId, that.levelId)
                && levelType == that.levelType
                && Objects.equals(levelObjective, that.levelObjective)
                && targetScoreToGainStar == that.targetScoreToGainStar
                && Objects.equals(candyDropBlueprintByCandy, that.candyDropBlueprintByCandy)
                && Objects.equals(candyDropBlueprintByBooster, that.candyDropBlueprintByBooster)
                && Objects.equals(candyDropBlueprintByIngredient, that.candyDropBlueprintByIngredient)
                && Objects.equals(candyDropBlueprintByBlocker, that.candyDropBlueprintByBlocker)
                && Objects.equals(candyDropBlueprintByMechanism, that.candyDropBlueprintByMechanism);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                levelId,
                level,
                levelType,
                levelObjective,
                moveLimit,
                targetScoreToGainStar,
                candyDropBlueprintByCandy,
                candyDropBlueprintByBooster,
                candyDropBlueprintByIngredient,
                candyDropBlueprintByBlocker,
                candyDropBlueprintByMechanism);
    }
}
