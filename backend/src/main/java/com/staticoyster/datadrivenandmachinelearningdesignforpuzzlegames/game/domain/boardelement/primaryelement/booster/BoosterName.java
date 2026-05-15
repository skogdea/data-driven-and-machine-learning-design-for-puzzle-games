package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.PrimaryElement;

public enum BoosterName implements PrimaryElement {
    LOLLIPOP_HAMMER("BOOSTER_LOLLIPOP_HAMMER"),
    EXTRA_MOVES_5("BOOSTER_EXTRA_MOVES_5"),
    EXTRA_MOVES_3("BOOSTER_EXTRA_MOVES_3"),
    JELLY_FISH("BOOSTER_JELLY_FISH"),
    COLOR_BOMB("BOOSTER_COLOR_BOMB"),
    COCONUT_WHEEL("BOOSTER_COCONUT_WHEEL"),
    FREE_SWITCH("BOOSTER_FREE_SWITCH"),
    SWEET_TEETH("BOOSTER_SWEET_TEETH"),
    BOMB_COOLER("BOOSTER_BOMB_COOLER"),
    LUCKY_CANDY("BOOSTER_LUCKY_CANDY"),
    UFO("BOOSTER_UFO"),
    STRIPED_BRUSH("BOOSTER_STRIPED_BRUSH"),
    STRIPED_CANDY("BOOSTER_STRIPED_CANDY"),
    PARTY_POPPER_BOOSTER("BOOSTER_PARTY_POPPER_BOOSTER");

    private final String boardElement;

    BoosterName(String boardElement) {
        this.boardElement = boardElement;
    }

    // For Jackson (kafka) to use .value() to serialize instead of .name(), in this case use boardElement to serialize:
    @JsonValue
    public String getBoardElement() {
        return boardElement;
    }

    // For Jackson (kafka) to pass JSON to this static factory method to deserialize:
    @JsonCreator
    public static BoosterName fromBoardElement(String input) {
        // Scenario 1: Check against the serialized boardElement (For Kafka/JSON input):
        for (BoosterName b : BoosterName.values()) {
            if (b.boardElement.equals(input)) {
                return b;
            }
        }
        // Scenario 2: Check against the enum constant name (For MongoDB default storage):
        try {
            return BoosterName.valueOf(input);
        } catch (IllegalArgumentException e) {
            // If neither matches:
            throw new IllegalArgumentException("Unknown BoosterName: " + input, e);
        }
    }
}
