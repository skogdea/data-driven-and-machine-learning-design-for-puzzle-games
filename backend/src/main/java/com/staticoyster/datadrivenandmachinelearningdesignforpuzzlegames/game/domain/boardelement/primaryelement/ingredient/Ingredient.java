package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.ingredient;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.PrimaryElement;
import jakarta.persistence.Id;
import java.util.Objects;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public class Ingredient implements PrimaryElement {

    @Id
    private String ingredientId;

    private String boardElement;

    private IngredientName ingredient;

    public Ingredient() {}

    public String getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(String ingredientId) {
        this.ingredientId = ingredientId;
    }

    public String getBoardElement() {
        return boardElement;
    }

    public void setBoardElement(String boardElement) {
        this.boardElement = boardElement;
    }

    public IngredientName getIngredient() {
        return ingredient;
    }

    public void setIngredient(IngredientName ingredient) {
        this.ingredient = ingredient;
    }

    private Ingredient(Builder builder) {
        ingredientId = builder.ingredientId;
        boardElement = builder.boardElement;
        ingredient = builder.ingredient;
    }

    public static final class Builder {
        private String ingredientId;
        private String boardElement;
        private IngredientName ingredient;

        private Builder() {}

        public static Builder newBuilder() {
            return new Builder();
        }

        public Builder withIngredientId(String val) {
            ingredientId = val;
            return this;
        }

        public Builder withBoardElement(String val) {
            boardElement = val;
            return this;
        }

        public Builder withIngredient(IngredientName val) {
            ingredient = val;
            return this;
        }

        public Ingredient build() {
            return new Ingredient(this);
        }
    }

    @Override
    public String toString() {
        return "Ingredient{" + "ingredientId='"
                + ingredientId + '\'' + ", boardElement='"
                + boardElement + '\'' + ", ingredient="
                + ingredient + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || getClass() != object.getClass()) {
            return false;
        }
        Ingredient that = (Ingredient) object;
        return Objects.equals(ingredientId, that.ingredientId)
                && Objects.equals(boardElement, that.boardElement)
                && ingredient == that.ingredient;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ingredientId, boardElement, ingredient);
    }
}
