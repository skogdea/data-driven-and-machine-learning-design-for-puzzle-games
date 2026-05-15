package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.mechanism;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.SecondaryElement;
import jakarta.persistence.Id;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Mechanism implements SecondaryElement {

    @Id
    private String mechanismId;

    private String boardElement;

    private MechanismName mechanism;

    public Mechanism() {}

    public String getMechanismId() {
        return mechanismId;
    }

    public void setMechanismId(String mechanismId) {
        this.mechanismId = mechanismId;
    }

    public String getBoardElement() {
        return boardElement;
    }

    public void setBoardElement(String boardElement) {
        this.boardElement = boardElement;
    }

    public MechanismName getMechanism() {
        return mechanism;
    }

    public void setMechanism(MechanismName mechanism) {
        this.mechanism = mechanism;
    }

    private Mechanism(Builder builder) {
        mechanismId = builder.mechanismId;
        boardElement = builder.boardElement;
        mechanism = builder.mechanism;
    }

    public static final class Builder {
        private String mechanismId;
        private String boardElement;
        private MechanismName mechanism;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withMechanismId(String val) {
            mechanismId = val;
            return this;
        }

        public Builder withBoardElement(String val) {
            boardElement = val;
            return this;
        }

        public Builder withMechanism(MechanismName val) {
            mechanism = val;
            return this;
        }

        public Mechanism build() {
            return new Mechanism(this);
        }
    }

    @Override
    public String toString() {
        return "Mechanism{" + "mechanismId='"
                + mechanismId + '\'' + ", boardElement='"
                + boardElement + '\'' + ", mechanism="
                + mechanism + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Mechanism that = (Mechanism) object;
        return Objects.equals(mechanismId, that.mechanismId)
                && Objects.equals(boardElement, that.boardElement)
                && mechanism == that.mechanism;
    }

    @Override
    public int hashCode() {
        return Objects.hash(mechanismId, boardElement, mechanism);
    }
}
