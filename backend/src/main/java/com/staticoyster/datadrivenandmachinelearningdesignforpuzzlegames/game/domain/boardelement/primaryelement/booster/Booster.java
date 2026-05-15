package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.PrimaryElement;
import jakarta.persistence.Id;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Booster implements PrimaryElement {

    @Id
    private String boosterId;

    private String boardElement;

    private BoosterName booster;

    public Booster() {}

    public String getBoosterId() {
        return boosterId;
    }

    public void setBoosterId(String boosterId) {
        this.boosterId = boosterId;
    }

    public String getBoardElement() {
        return boardElement;
    }

    public void setBoardElement(String boardElement) {
        this.boardElement = boardElement;
    }

    public BoosterName getBooster() {
        return booster;
    }

    public void setBooster(BoosterName booster) {
        this.booster = booster;
    }

    private Booster(Builder builder) {
        boosterId = builder.boosterId;
        boardElement = builder.boardElement;
        booster = builder.booster;
    }

    public static final class Builder {
        private String boosterId;
        private String boardElement;
        private BoosterName booster;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withBoosterId(String val) {
            boosterId = val;
            return this;
        }

        public Builder withBoardElement(String val) {
            boardElement = val;
            return this;
        }

        public Builder withBooster(BoosterName val) {
            booster = val;
            return this;
        }

        public Booster build() {
            return new Booster(this);
        }
    }

    @Override
    public String toString() {
        return "Booster{" + "boosterId='"
                + boosterId + '\'' + ", boardElement='"
                + boardElement + '\'' + ", booster="
                + booster + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Booster that = (Booster) object;
        return Objects.equals(boosterId, that.boosterId)
                && Objects.equals(boardElement, that.boardElement)
                && booster == that.booster;
    }

    @Override
    public int hashCode() {
        return Objects.hash(boosterId, boardElement, booster);
    }
}
