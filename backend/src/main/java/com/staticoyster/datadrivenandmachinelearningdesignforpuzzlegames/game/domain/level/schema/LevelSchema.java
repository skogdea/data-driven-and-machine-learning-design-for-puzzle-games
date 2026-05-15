package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.schema;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.ingredient.IngredientName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.blocker.BlockerName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.mechanism.MechanismName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.LevelType;
import jakarta.persistence.Id;
import java.util.List;
import java.util.Objects;
import org.immutables.value.Value;
import org.springframework.data.annotation.TypeAlias;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@TypeAlias("LevelSchema")
public class LevelSchema {

    @Id
    private String levelId;

    private int level;

    private LevelType levelType;

    private List<LevelObjectiveSchema> levelObjective;

    private int moveLimit;

    private List<Integer> targetScoreToGainStar;

    private List<ImmutableCandyDropBlueprintCandyWrapper> candyDropBlueprintCandy;

    private List<ImmutableCandyDropBlueprintBoosterWrapper> candyDropBlueprintBooster;

    private List<ImmutableCandyDropBlueprintIngredientWrapper> candyDropBlueprintIngredient;

    private List<ImmutableCandyDropBlueprintBlockerWrapper> candyDropBlueprintBlocker;

    private List<ImmutableCandyDropBlueprintMechanismWrapper> candyDropBlueprintMechanism;

    public LevelSchema() {}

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

    public List<LevelObjectiveSchema> getLevelObjective() {
        return levelObjective;
    }

    public void setLevelObjective(List<LevelObjectiveSchema> levelObjective) {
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

    public List<ImmutableCandyDropBlueprintCandyWrapper> getCandyDropBlueprintCandy() {
        return candyDropBlueprintCandy;
    }

    public void setCandyDropBlueprintCandy(List<ImmutableCandyDropBlueprintCandyWrapper> candyDropBlueprintCandy) {
        this.candyDropBlueprintCandy = candyDropBlueprintCandy;
    }

    public List<ImmutableCandyDropBlueprintBoosterWrapper> getCandyDropBlueprintBooster() {
        return candyDropBlueprintBooster;
    }

    public void setCandyDropBlueprintBooster(
            List<ImmutableCandyDropBlueprintBoosterWrapper> candyDropBlueprintBooster) {
        this.candyDropBlueprintBooster = candyDropBlueprintBooster;
    }

    public List<ImmutableCandyDropBlueprintIngredientWrapper> getCandyDropBlueprintIngredient() {
        return candyDropBlueprintIngredient;
    }

    public void setCandyDropBlueprintIngredient(
            List<ImmutableCandyDropBlueprintIngredientWrapper> candyDropBlueprintIngredient) {
        this.candyDropBlueprintIngredient = candyDropBlueprintIngredient;
    }

    public List<ImmutableCandyDropBlueprintBlockerWrapper> getCandyDropBlueprintBlocker() {
        return candyDropBlueprintBlocker;
    }

    public void setCandyDropBlueprintBlocker(
            List<ImmutableCandyDropBlueprintBlockerWrapper> candyDropBlueprintBlocker) {
        this.candyDropBlueprintBlocker = candyDropBlueprintBlocker;
    }

    public List<ImmutableCandyDropBlueprintMechanismWrapper> getCandyDropBlueprintMechanism() {
        return candyDropBlueprintMechanism;
    }

    public void setCandyDropBlueprintMechanism(
            List<ImmutableCandyDropBlueprintMechanismWrapper> candyDropBlueprintMechanism) {
        this.candyDropBlueprintMechanism = candyDropBlueprintMechanism;
    }

    private LevelSchema(LevelSchema.Builder builder) {
        levelId = builder.levelId;
        level = builder.level;
        levelType = builder.levelType;
        levelObjective = builder.levelObjective;
        moveLimit = builder.moveLimit;
        targetScoreToGainStar = builder.targetScoreToGainStar;
        candyDropBlueprintCandy = builder.candyDropBlueprintCandy;
        candyDropBlueprintBooster = builder.candyDropBlueprintBooster;
        candyDropBlueprintIngredient = builder.candyDropBlueprintIngredient;
        candyDropBlueprintBlocker = builder.candyDropBlueprintBlocker;
        candyDropBlueprintMechanism = builder.candyDropBlueprintMechanism;
    }

    public static final class Builder {
        private String levelId;
        private int level;
        private LevelType levelType;
        private List<LevelObjectiveSchema> levelObjective;
        private int moveLimit;
        private List<Integer> targetScoreToGainStar;
        private List<ImmutableCandyDropBlueprintCandyWrapper> candyDropBlueprintCandy;
        private List<ImmutableCandyDropBlueprintBoosterWrapper> candyDropBlueprintBooster;
        private List<ImmutableCandyDropBlueprintIngredientWrapper> candyDropBlueprintIngredient;
        private List<ImmutableCandyDropBlueprintBlockerWrapper> candyDropBlueprintBlocker;
        private List<ImmutableCandyDropBlueprintMechanismWrapper> candyDropBlueprintMechanism;

        private Builder() {}

        public static LevelSchema.Builder newBuilder() {
            return new LevelSchema.Builder();
        }

        public LevelSchema.Builder withLevelId(String val) {
            levelId = val;
            return this;
        }

        public LevelSchema.Builder withLevel(int val) {
            level = val;
            return this;
        }

        public LevelSchema.Builder withLevelType(LevelType val) {
            levelType = val;
            return this;
        }

        public LevelSchema.Builder withLevelObjective(List<LevelObjectiveSchema> val) {
            levelObjective = val;
            return this;
        }

        public LevelSchema.Builder withMoveLimit(int val) {
            moveLimit = val;
            return this;
        }

        public LevelSchema.Builder withTargetScoreToGainStar(List<Integer> val) {
            targetScoreToGainStar = val;
            return this;
        }

        public LevelSchema.Builder withCandyDropBlueprintCandy(List<ImmutableCandyDropBlueprintCandyWrapper> val) {
            candyDropBlueprintCandy = val;
            return this;
        }

        public LevelSchema.Builder withCandyDropBlueprintBooster(List<ImmutableCandyDropBlueprintBoosterWrapper> val) {
            candyDropBlueprintBooster = val;
            return this;
        }

        public LevelSchema.Builder withCandyDropBlueprintIngredient(
                List<ImmutableCandyDropBlueprintIngredientWrapper> val) {
            candyDropBlueprintIngredient = val;
            return this;
        }

        public LevelSchema.Builder withCandyDropBlueprintBlocker(List<ImmutableCandyDropBlueprintBlockerWrapper> val) {
            candyDropBlueprintBlocker = val;
            return this;
        }

        public LevelSchema.Builder withCandyDropBlueprintMechanism(
                List<ImmutableCandyDropBlueprintMechanismWrapper> val) {
            candyDropBlueprintMechanism = val;
            return this;
        }

        public LevelSchema build() {
            return new LevelSchema(this);
        }
    }

    @Override
    public String toString() {
        return "LevelSchema{" + ", levelId='"
                + levelId + '\'' + ", level="
                + level + ", levelType="
                + levelType + ", levelObjective="
                + levelObjective + ", moveLimit="
                + moveLimit + ", targetScoreToGainStar="
                + targetScoreToGainStar + ", candyDropBlueprintCandy="
                + candyDropBlueprintCandy + ", candyDropBlueprintBooster="
                + candyDropBlueprintBooster + ", candyDropBlueprintIngredient="
                + candyDropBlueprintIngredient + ", candyDropBlueprintBlocker="
                + candyDropBlueprintBlocker + ", candyDropBlueprintMechanism="
                + candyDropBlueprintMechanism + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        LevelSchema that = (LevelSchema) object;
        return level == that.level
                && moveLimit == that.moveLimit
                && Objects.equals(levelId, that.levelId)
                && levelType == that.levelType
                && Objects.equals(levelObjective, that.levelObjective)
                && Objects.equals(targetScoreToGainStar, that.targetScoreToGainStar)
                && Objects.equals(candyDropBlueprintCandy, that.candyDropBlueprintCandy)
                && Objects.equals(candyDropBlueprintBooster, that.candyDropBlueprintBooster)
                && Objects.equals(candyDropBlueprintIngredient, that.candyDropBlueprintIngredient)
                && Objects.equals(candyDropBlueprintBlocker, that.candyDropBlueprintBlocker)
                && Objects.equals(candyDropBlueprintMechanism, that.candyDropBlueprintMechanism);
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
                candyDropBlueprintCandy,
                candyDropBlueprintBooster,
                candyDropBlueprintIngredient,
                candyDropBlueprintBlocker,
                candyDropBlueprintMechanism);
    }

    // Wrapper for Map<CandyName, Integer> candyDropBlueprintByCandy:
    @Value.Immutable
    @JsonSerialize(as = ImmutableCandyDropBlueprintCandyWrapper.class)
    @JsonDeserialize(as = ImmutableCandyDropBlueprintCandyWrapper.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("CandyDropBlueprintCandyWrapper")
    public interface CandyDropBlueprintCandyWrapper {

        @JsonProperty("candy_name")
        CandyName getCandyName();

        @JsonProperty("amount")
        int getAmount();
    }

    // Wrapper for Map<BoosterName, Integer> candyDropBlueprintByBooster:
    @Value.Immutable
    @JsonSerialize(as = ImmutableCandyDropBlueprintBoosterWrapper.class)
    @JsonDeserialize(as = ImmutableCandyDropBlueprintBoosterWrapper.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("CandyDropBlueprintBoosterWrapper")
    public interface CandyDropBlueprintBoosterWrapper {

        @JsonProperty("booster_name")
        BoosterName getBoosterName();

        @JsonProperty("amount")
        int getAmount();
    }

    // Wrapper for Map<IngredientName, Integer> candyDropBlueprintByIngredient:
    @Value.Immutable
    @JsonSerialize(as = ImmutableCandyDropBlueprintIngredientWrapper.class)
    @JsonDeserialize(as = ImmutableCandyDropBlueprintIngredientWrapper.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("CandyDropBlueprintIngredientWrapper")
    public interface CandyDropBlueprintIngredientWrapper {

        @JsonProperty("ingredient_name")
        IngredientName getIngredientName();

        @JsonProperty("amount")
        int getAmount();
    }

    // Wrapper for Map<BlockerName, Integer> candyDropBlueprintByBlocker:
    @Value.Immutable
    @JsonSerialize(as = ImmutableCandyDropBlueprintBlockerWrapper.class)
    @JsonDeserialize(as = ImmutableCandyDropBlueprintBlockerWrapper.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("CandyDropBlueprintBlockerWrapper")
    public interface CandyDropBlueprintBlockerWrapper {

        @JsonProperty("blocker_name")
        BlockerName getBlockerName();

        @JsonProperty("amount")
        int getAmount();
    }

    // Wrapper for Map<MechanismName, Integer> candyDropBlueprintByMechanism:
    @Value.Immutable
    @JsonSerialize(as = ImmutableCandyDropBlueprintMechanismWrapper.class)
    @JsonDeserialize(as = ImmutableCandyDropBlueprintMechanismWrapper.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    @TypeAlias("CandyDropBlueprintMechanismWrapper")
    public interface CandyDropBlueprintMechanismWrapper {

        @JsonProperty("mechanism_name")
        MechanismName getMechanismName();

        @JsonProperty("amount")
        int getAmount();
    }
}
