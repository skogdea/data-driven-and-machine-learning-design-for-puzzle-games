package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.mechanism;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.SecondaryElement;

public enum MechanismName implements SecondaryElement {
    TELEPORTER("MECHANISM_TELEPORTER"),
    CANDY_CANNON("MECHANISM_CANDY_CANNON"),
    LIQUORICE_CANNON("MECHANISM_LIQUORICE_CANNON"),
    INGREDIENTS_CANNON("MECHANISM_INGREDIENTS_CANNON"),
    CANDY_BOMB_CANNON("MECHANISM_CANDY_BOMB_CANNON"),
    COMPOUND_CANNON("MECHANISM_COMPOUND_CANNON"),
    MYSTERY_CANDY("MECHANISM_MYSTERY_CANDY"),
    CHAMELEON_CANDY("MECHANISM_CHAMELEON_CANDY"),
    CONVEYOR_BELT("MECHANISM_CONVEYOR_BELT"),
    CORNER("MECHANISM_CORNER"),
    CANDY_FROG("MECHANISM_CANDY_FROG"),
    SUGAR_KEY("MECHANISM_SUGAR_KEY"),
    UFO("MECHANISM_UFO"),
    MYSTERY_CANDY_CANNON("MECHANISM_MYSTERY_CANDY_CANNON"),
    LUCKY_CANDY_CANNON("MECHANISM_LUCKY_CANDY_CANNON"),
    EXTRA_TIME_CANNON("MECHANISM_EXTRA_TIME_CANNON"),
    CHAMELEON_CANDY_CANNON("MECHANISM_CHAMELEON_CANDY_CANNON"),
    STRIPED_CANDY_CANNON("MECHANISM_STRIPED_CANDY_CANNON"),
    WRAPPED_CANDY_CANNON("MECHANISM_WRAPPED_CANDY_CANNON"),
    TOFFEE_SWIRL_CANNON("MECHANISM_TOFFEE_SWIRL_CANNON"),
    COLOR_BOMB_CANNON("MECHANISM_COLOR_BOMB_CANNON"),
    JELLY_FISH_CANNON("MECHANISM_JELLY_FISH_CANNON"),
    SUGAR_COAT_CANNON("MECHANISM_SUGAR_COAT_CANNON");

    private final String boardElement;

    MechanismName(String boardElement) {
        this.boardElement = boardElement;
    }

    // For Jackson (kafka) to use .value() to serialize instead of .name(), in this case use boardElement to serialize:
    @JsonValue
    public String getBoardElement() {
        return boardElement;
    }

    // For Jackson (kafka) to pass JSON to this static factory method to deserialize:
    @JsonCreator
    public static MechanismName fromBoardElement(String input) {
        // Scenario 1: Check against the serialized boardElement (For Kafka/JSON input):
        for (MechanismName m : MechanismName.values()) {
            if (m.boardElement.equals(input)) {
                return m;
            }
        }
        // Scenario 2: Check against the enum constant name (For MongoDB default storage):
        try {
            return MechanismName.valueOf(input);
        } catch (IllegalArgumentException e) {
            // If neither matches:
            throw new IllegalArgumentException("Unknown MechanismName: " + input, e);
        }
    }
}
