package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.blocker;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.SecondaryElement;
import jakarta.persistence.Id;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Blocker implements SecondaryElement {

    @Id
    private String blockerId;

    private String boardElement;

    private BlockerName blocker;

    public Blocker() {}

    public String getBlockerId() {
        return blockerId;
    }

    public void setBlockerId(String blockerId) {
        this.blockerId = blockerId;
    }

    public String getBoardElement() {
        return boardElement;
    }

    public void setBoardElement(String boardElement) {
        this.boardElement = boardElement;
    }

    public BlockerName getBlocker() {
        return blocker;
    }

    public void setBlocker(BlockerName blocker) {
        this.blocker = blocker;
    }

    private Blocker(Builder builder) {
        blockerId = builder.blockerId;
        boardElement = builder.boardElement;
        blocker = builder.blocker;
    }

    public static final class Builder {
        private String blockerId;
        private String boardElement;
        private BlockerName blocker;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withBlockerId(String val) {
            blockerId = val;
            return this;
        }

        public Builder withBoardElement(String val) {
            boardElement = val;
            return this;
        }

        public Builder withBlocker(BlockerName val) {
            blocker = val;
            return this;
        }

        public Blocker build() {
            return new Blocker(this);
        }
    }

    @Override
    public String toString() {
        return "Blocker{" + "blockerId='"
                + blockerId + '\'' + ", boardElement='"
                + boardElement + '\'' + ", blocker="
                + blocker + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Blocker that = (Blocker) object;
        return Objects.equals(blockerId, that.blockerId)
                && Objects.equals(boardElement, that.boardElement)
                && blocker == that.blocker;
    }

    @Override
    public int hashCode() {
        return Objects.hash(blockerId, boardElement, blocker);
    }
}
