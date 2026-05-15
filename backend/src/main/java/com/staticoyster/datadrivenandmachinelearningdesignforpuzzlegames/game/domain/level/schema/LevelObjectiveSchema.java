package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.schema;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.LevelType;
import java.util.Objects;
import org.springframework.data.annotation.TypeAlias;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@TypeAlias("LevelObjectiveSchema")
public class LevelObjectiveSchema {

    private LevelType levelType;

    private String objective;

    private int amount;

    public LevelObjectiveSchema() {}

    public LevelType getLevelType() {
        return levelType;
    }

    public void setLevelType(LevelType levelType) {
        this.levelType = levelType;
    }

    public String getObjective() {
        return objective;
    }

    public void setObjective(String objective) {
        this.objective = objective;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    private LevelObjectiveSchema(LevelObjectiveSchema.Builder builder) {
        levelType = builder.levelType;
        objective = builder.objective;
        amount = builder.amount;
    }

    public static final class Builder {
        private LevelType levelType;
        private String objective;
        private int amount;

        private Builder() {}

        public static LevelObjectiveSchema.Builder newBuilder() {
            return new LevelObjectiveSchema.Builder();
        }

        public LevelObjectiveSchema.Builder withLevelType(LevelType val) {
            levelType = val;
            return this;
        }

        public LevelObjectiveSchema.Builder withObjective(String val) {
            objective = val;
            return this;
        }

        public LevelObjectiveSchema.Builder withAmount(int val) {
            amount = val;
            return this;
        }

        public LevelObjectiveSchema build() {
            return new LevelObjectiveSchema(this);
        }
    }

    @Override
    public String toString() {
        return "LevelObjectiveSchema{" + "levelType="
                + levelType + ", objective='"
                + objective + '\'' + ", amount="
                + amount + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        LevelObjectiveSchema that = (LevelObjectiveSchema) object;
        return amount == that.amount && levelType == that.levelType && Objects.equals(objective, that.objective);
    }

    @Override
    public int hashCode() {
        return Objects.hash(levelType, objective, amount);
    }
}
