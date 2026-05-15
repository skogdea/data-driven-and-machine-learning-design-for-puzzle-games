package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.blocker;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.SecondaryElement;

public enum BlockerName implements SecondaryElement {
    FROSTING("BLOCKER_FROSTING"),
    MARMALADE("BLOCKER_MARMALADE"),
    LIQUORICE_CURL("BLOCKER_LIQUORICE_CURL"),
    LIQUORICE_FENCE("BLOCKER_LIQUORICE_FENCE"),
    LIQUORICE_LOCK("BLOCKER_LIQUORICE_LOCK"),
    LIQUORICE_SHELL("BLOCKER_LIQUORICE_SHELL"), //  formerly popcorn
    LIQUORICE_SWIRL("BLOCKER_LIQUORICE_SWIRL"),
    CANDY_BOMB("BLOCKER_CANDY_BOMB"),
    CHOCOLATE("BLOCKER_CHOCOLATE"),
    CHOCOLATE_FOUNTAIN("BLOCKER_CHOCOLATE_FOUNTAIN"),
    BUBBLEGUM_POP("BLOCKER_BUBBLEGUM_POP"),
    TOFFEE_SWIRL("BLOCKER_TOFFEE_SWIRL"),
    CAKE_BOMB("BLOCKER_CAKE_BOMB"),
    SUGAR_CHEST("BLOCKER_SUGAR_CHEST"),
    MAGIC_MIXER("BLOCKER_MAGIC_MIXER"),
    BOBBER("BLOCKER_BOBBER"),
    CANDY_CANE_FENCE("BLOCKER_CANDY_CANE_FENCE"),
    CANDY_CANE_CURL("BLOCKER_CANDY_CANE_CURL"),
    CRYSTAL_CANDY("BLOCKER_CRYSTAL_CANDY"),
    RAINBOW_TWIST("BLOCKER_RAINBOW_TWIST"),
    SUGAR_COAT("BLOCKER_SUGAR_COAT"),
    // RAINBOW_RAPIDS("BLOCKER_RAINBOW_RAPIDS"), // it excludes Rainbow Rapids levels (also Mixed Mode levels
    // involving it) in this project
    ORDER_LOCK("BLOCKER_ORDER_LOCK"),
    SOUR_SKULL("BLOCKER_SOUR_SKULL"),
    BONBON_BLITZ("BLOCKER_BONBON_BLITZ"),
    DARK_CHOCOLATE_FOUNTAIN("BLOCKER_DARK_CHOCOLATE_FOUNTAIN"),
    JELLY_JAR("BLOCKER_JELLY_JAR"),
    CANDY_COBRA("BLOCKER_CANDY_COBRA"),
    WONDERFUL_WRAPPER("BLOCKER_WONDERFUL_WRAPPER"),
    GUMBALL_MACHINE("BLOCKER_GUMBALL_MACHINE"),
    // Although Jelly is called a "Primary Element" in some references, it functions as a Blocker in gameplay logic
    // and is modeled accordingly:
    JELLY("BLOCKER_JELLY"),
    DOUBLE_JELLY("BLOCKER_DOUBLE_JELLY");

    private final String boardElement;

    BlockerName(String boardElement) {
        this.boardElement = boardElement;
    }

    // For Jackson (kafka) to use .value() to serialize instead of .name(), in this case use boardElement to serialize:
    @JsonValue
    public String getBoardElement() {
        return boardElement;
    }

    // For Jackson (kafka) to pass JSON to this static factory method to deserialize:
    @JsonCreator
    public static BlockerName fromBoardElement(String input) {
        // Scenario 1: Check against the serialized boardElement (For Kafka/JSON input):
        for (BlockerName b : BlockerName.values()) {
            if (b.boardElement.equals(input)) {
                return b;
            }
        }
        // Scenario 2: Check against the enum constant name (For MongoDB default storage):
        try {
            return BlockerName.valueOf(input);
        } catch (IllegalArgumentException e) {
            // If neither matches:
            throw new IllegalArgumentException("Unknown BlockerName: " + input, e);
        }
    }
}
