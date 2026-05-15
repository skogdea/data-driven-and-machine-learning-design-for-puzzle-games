package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain;

import jakarta.persistence.Id;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Checkpoint {
    @Id
    private String id = "default";

    private long lastProcessedTimestamp;

    public Checkpoint() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getLastProcessedTimestamp() {
        return lastProcessedTimestamp;
    }

    public void setLastProcessedTimestamp(long lastProcessedTimestamp) {
        this.lastProcessedTimestamp = lastProcessedTimestamp;
    }

    private Checkpoint(Builder builder) {
        id = builder.id;
        lastProcessedTimestamp = builder.lastProcessedTimestamp;
    }

    public static final class Builder {
        private String id;
        private long lastProcessedTimestamp;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withId(String val) {
            id = val;
            return this;
        }

        public Builder withLastProcessedTimestamp(long val) {
            lastProcessedTimestamp = val;
            return this;
        }

        public Checkpoint build() {
            return new Checkpoint(this);
        }
    }

    @Override
    public String toString() {
        return "Checkpoint{" + "id='" + id + '\'' + ", lastProcessedTimestamp=" + lastProcessedTimestamp + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Checkpoint that = (Checkpoint) object;
        return lastProcessedTimestamp == that.lastProcessedTimestamp && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, lastProcessedTimestamp);
    }
}
