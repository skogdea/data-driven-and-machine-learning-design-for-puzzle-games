package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.PrimaryElement;

public enum CandyName implements PrimaryElement {
    JELLY_BEAN("CANDY_REGULAR_JELLY_BEAN", CandyType.REGULAR),
    LOZENGE("CANDY_REGULAR_LOZENGE", CandyType.REGULAR),
    LEMON_DROP("CANDY_REGULAR_LEMON_DROP", CandyType.REGULAR),
    GUM_SQUARE("CANDY_REGULAR_GUM_SQUARE", CandyType.REGULAR),
    LOLLIPOP_HEAD("CANDY_REGULAR_LOLLIPOP_HEAD", CandyType.REGULAR),
    JUJUBE_CLUSTER("CANDY_REGULAR_JUJUBE_CLUSTER", CandyType.REGULAR),
    STRIPED_CANDY("CANDY_SPECIAL_STRIPED_CANDY", CandyType.SPECIAL),
    WRAPPED_CANDY("CANDY_SPECIAL_WRAPPED_CANDY", CandyType.SPECIAL),
    COLOR_BOMB("CANDY_SPECIAL_COLOR_BOMB", CandyType.SPECIAL),
    JELLY_FISH_BLUE("CANDY_SPECIAL_JELLY_FISH", CandyType.SPECIAL),
    COCONUT_WHEEL("CANDY_SPECIAL_COCONUT_WHEEL", CandyType.SPECIAL),
    LUCKY_CANDY("CANDY_SPECIAL_LUCKY_CANDY", CandyType.SPECIAL);

    private final String boardElement;
    private final CandyType candyType;

    // A constructor which is package private:
    CandyName(String boardElement, CandyType candyType) {
        this.boardElement = boardElement;
        this.candyType = candyType;
    }

    public CandyType getCandyType() {
        return candyType;
    }

    // For Jackson (kafka) to use .value() to serialize instead of .name(), in this case use boardElement to serialize:
    @JsonValue
    public String getBoardElement() {
        return boardElement;
    }

    // For Jackson (kafka) to pass JSON to this static factory method to deserialize:
    @JsonCreator
    public static CandyName fromBoardElement(String input) {
        // Scenario 1: Check against the serialized boardElement (For Kafka/JSON input):
        for (CandyName c : CandyName.values()) {
            if (c.boardElement.equals(input)) {
                return c;
            }
        }
        // Scenario 2: Check against the enum constant name (For MongoDB default storage):
        try {
            return CandyName.valueOf(input);
        } catch (IllegalArgumentException e) {
            // If neither matches:
            throw new IllegalArgumentException("Unknown CandyName: " + input, e);
        }
    }
}
