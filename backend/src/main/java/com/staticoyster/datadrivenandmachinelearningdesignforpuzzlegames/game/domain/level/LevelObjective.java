package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level;

import jakarta.persistence.Id;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class LevelObjective {

    @Id
    private String id;

    private LevelType levelType;

    private Map<String, Integer> objective; // e.g. how many jellies to be cleared

    public LevelObjective() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LevelType getLevelType() {
        return levelType;
    }

    public void setLevelType(LevelType levelType) {
        this.levelType = levelType;
    }

    public Map<String, Integer> getObjective() {
        return objective;
    }

    public void setObjective(Map<String, Integer> objective) {
        this.objective = objective;
    }

    private LevelObjective(Builder builder) {
        id = builder.id;
        levelType = builder.levelType;
        objective = builder.objective;
    }

    public static final class Builder {
        private String id;
        private LevelType levelType;
        private Map<String, Integer> objective;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withId(String val) {
            id = val;
            return this;
        }

        public Builder withLevelType(LevelType val) {
            levelType = val;
            return this;
        }

        public Builder withObjective(Map<String, Integer> val) {
            objective = val;
            return this;
        }

        public LevelObjective build() {
            return new LevelObjective(this);
        }
    }

    @Override
    public String toString() {
        return "LevelObjective{" + "id='" + id + '\'' + ", levelType=" + levelType + ", objective=" + objective + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        LevelObjective that = (LevelObjective) object;
        return Objects.equals(id, that.id) && levelType == that.levelType && Objects.equals(objective, that.objective);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, levelType, objective);
    }
}
