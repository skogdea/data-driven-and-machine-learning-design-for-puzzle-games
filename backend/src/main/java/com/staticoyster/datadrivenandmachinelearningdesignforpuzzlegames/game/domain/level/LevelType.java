package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level;

public enum LevelType {
    JELLY, // clear all the jelly on the board.
    INGREDIENTS, // bring all the ingredients down to the exits
    CANDY_ORDER, // collect all orders by collecting wanted items, like candies, combos, many types of blockers,
    // booster candies and a few types of mechanism

    // Rainbow Rapids Level is not considered in this project and MIXED_MODE here excludes it too:
    MIXED_MODE // most common

    // RAINBOW_RAPIDS // clear the path to collect rainbow candies
    // Elements onboard in Rainbow Rapids Levels: Rainbow Cannon, Mold, Rainbow Stream/Path
}
