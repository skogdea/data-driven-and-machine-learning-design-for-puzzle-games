package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.player.schema;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.persistence.Id;
import java.util.Objects;
import org.springframework.data.annotation.TypeAlias;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@TypeAlias("PlayerSchema")
public class PlayerSchema {

    @Id
    private String playerId;

    private int player;

    public PlayerSchema() {}

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    public int getPlayer() {
        return player;
    }

    public void setPlayer(int player) {
        this.player = player;
    }

    private PlayerSchema(Builder builder) {
        playerId = builder.playerId;
        player = builder.player;
    }

    public static final class Builder {
        private String playerId;
        private int player;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withPlayerId(String val) {
            playerId = val;
            return this;
        }

        public Builder withPlayer(int val) {
            player = val;
            return this;
        }

        public PlayerSchema build() {
            return new PlayerSchema(this);
        }
    }

    @Override
    public String toString() {
        return "PlayerSchema{" + ", playerId='" + playerId + '\'' + ", player=" + player + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        PlayerSchema that = (PlayerSchema) object;
        return player == that.player && Objects.equals(playerId, that.playerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerId, player);
    }
}
