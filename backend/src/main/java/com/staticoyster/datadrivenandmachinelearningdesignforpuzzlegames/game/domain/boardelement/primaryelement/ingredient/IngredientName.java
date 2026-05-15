package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.ingredient;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.PrimaryElement;

public enum IngredientName implements PrimaryElement {
    GUMMI_DRAGON("INGREDIENT_GUMMI_DRAGON");

    private final String boardElement;

    IngredientName(String boardElement) {
        this.boardElement = boardElement;
    }

    // For Jackson (kafka) to use .value() to serialize instead of .name(), in this case use boardElement to serialize:
    @JsonValue
    public String getBoardElement() {
        return boardElement;
    }

    // For Jackson (kafka) to pass JSON to this static factory method to deserialize:
    @JsonCreator
    public static IngredientName fromBoardElement(String input) {
        // Scenario 1: Check against the serialized boardElement (For Kafka/JSON input):
        for (IngredientName i : IngredientName.values()) {
            if (i.boardElement.equals(input)) {
                return i;
            }
        }
        // Scenario 2: Check against the enum constant name (For MongoDB default storage):
        try {
            return IngredientName.valueOf(input);
        } catch (IllegalArgumentException e) {
            // If neither matches:
            throw new IllegalArgumentException("Unknown IngredientName: " + input, e);
        }
    }
}
