package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level;

import java.util.List;

public enum TargetScoreToGainStar {
    /**
     * This enum is the threshold to get 1, 2, 3 stars.
     */
    LEVEL_1_50(List.of(50000, 100000, 125000)),
    LEVEL_AFTER_50(List.of(100000, 200000, 300000));

    private final List<Integer> targetScoreToGainStar;

    TargetScoreToGainStar(List<Integer> targetScoreToGainStar) {
        this.targetScoreToGainStar = targetScoreToGainStar;
    }

    public int calculateStar(int score) {
        for (int i = 0; i < targetScoreToGainStar.size(); i++) {
            if (score < targetScoreToGainStar.get(i)) {
                return i;
            }
        }
        return targetScoreToGainStar.size(); // 3 stars otherwise
    }

    public static TargetScoreToGainStar fromLevel(int level) {
        return level <= 50 ? LEVEL_1_50 : LEVEL_AFTER_50;
    }
}
