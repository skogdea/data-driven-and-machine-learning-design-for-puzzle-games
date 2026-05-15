package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

public class Tile {

    @JsonProperty("x")
    @JsonAlias("row")
    private int x;

    @JsonProperty("y")
    @JsonAlias("col")
    private int y;

    @JsonProperty("board_element")
    private String boardElement;

    public Tile() {}

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public String getBoardElement() {
        return boardElement;
    }

    public void setBoardElement(String boardElement) {
        this.boardElement = boardElement;
    }

    private Tile(Builder builder) {
        x = builder.x;
        y = builder.y;
        boardElement = builder.boardElement;
    }

    public static final class Builder {
        private int x;
        private int y;
        private String boardElement;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withX(int val) {
            x = val;
            return this;
        }

        public Builder withY(int val) {
            y = val;
            return this;
        }

        public Builder withBoardElement(String val) {
            boardElement = val;
            return this;
        }

        public Tile build() {
            return new Tile(this);
        }
    }

    @Override
    public String toString() {
        return "Tile{" + "x=" + x + ", y=" + y + ", boardElement=" + boardElement + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Tile tile = (Tile) object;
        return x == tile.x && y == tile.y && Objects.equals(boardElement, tile.boardElement);
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, boardElement);
    }
}
