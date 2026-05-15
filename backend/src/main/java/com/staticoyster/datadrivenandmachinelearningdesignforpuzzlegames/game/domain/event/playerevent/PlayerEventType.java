package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent;

public enum PlayerEventType {
    LEVEL_START,
    MOVE_MADE,
    SPECIAL_CANDY_MATCHED, // a special candy is matched by a switch or an effect
    COMBO_COMBINED,
    BOOSTER_USED,
    LIVES_LOST,
    LIVES_RECHARGED, // recharged every 30 minutes
    LEVEL_RESULT,
    SCORE_GAINED,
    STAR_GAINED,
    LEVEL_END
}
