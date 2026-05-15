package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.PrimaryElement;
import jakarta.persistence.Id;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Candy implements PrimaryElement {

    @Id
    private String candyId;

    private String boardElement;

    private CandyType candyType;

    private CandyName candy;

    private CandyColor candyColor;

    public Candy() {}

    public String getCandyId() {
        return candyId;
    }

    public void setCandyId(String candyId) {
        this.candyId = candyId;
    }

    public String getBoardElement() {
        return boardElement;
    }

    public void setBoardElement(String boardElement) {
        this.boardElement = boardElement;
    }

    public CandyType getCandyType() {
        return candyType;
    }

    public void setCandyType(CandyType candyType) {
        this.candyType = candyType;
    }

    public CandyName getCandy() {
        return candy;
    }

    public void setCandy(CandyName candy) {
        this.candy = candy;
    }

    public CandyColor getCandyColor() {
        return candyColor;
    }

    public void setCandyColor(CandyColor candyColor) {
        this.candyColor = candyColor;
    }

    private Candy(Builder builder) {
        candyId = builder.candyId;
        boardElement = builder.boardElement;
        candyType = builder.candyType;
        candy = builder.candy;
        candyColor = builder.candyColor;
    }

    public static final class Builder {
        private String candyId;
        private String boardElement;
        private CandyType candyType;
        private CandyName candy;
        private CandyColor candyColor;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withCandyId(String val) {
            candyId = val;
            return this;
        }

        public Builder withBoardElement(String val) {
            boardElement = val;
            return this;
        }

        public Builder withCandyType(CandyType val) {
            candyType = val;
            return this;
        }

        public Builder withCandy(CandyName val) {
            candy = val;
            return this;
        }

        public Builder withCandyColor(CandyColor val) {
            candyColor = val;
            return this;
        }

        public Candy build() {
            return new Candy(this);
        }
    }

    @Override
    public String toString() {
        return "Candy{" + "candyId='"
                + candyId + '\'' + ", boardElement='"
                + boardElement + '\'' + ", candyType="
                + candyType + ", candy="
                + candy + ", candyColor="
                + candyColor + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Candy that = (Candy) object;
        return Objects.equals(candyId, that.candyId)
                && Objects.equals(boardElement, that.boardElement)
                && candyType == that.candyType
                && candy == that.candy
                && candyColor == that.candyColor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(candyId, boardElement, candyType, candy, candyColor);
    }
}
