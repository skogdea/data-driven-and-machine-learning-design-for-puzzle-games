package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.LevelType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Result;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableTrainingSampleDto.class)
@JsonDeserialize(as = ImmutableTrainingSampleDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface TrainingSampleDto {
    /**
     * TrainingSampleDto is based on each game session.
     */
    @JsonProperty("game_session_id")
    String getGameSessionId();

    @JsonProperty("player_id")
    String getPlayerId();

    @JsonProperty("level")
    int getLevel();

    @JsonProperty("level_type")
    LevelType getLevelType();

    @JsonProperty("level_objective")
    Map<String, Integer> getLevelObjective();

    @JsonProperty("move_limit")
    int getMoveLimit();

    @JsonProperty("target_score_to_gain_star")
    List<Integer> getTargetScoreToGainStar();

    @JsonProperty("has_booster")
    boolean hasBooster();

    @JsonProperty("has_blocker")
    boolean hasBlocker();

    @JsonProperty("start_time")
    Instant getStartTime();

    @JsonProperty("end_time")
    Instant getEndTime();

    @JsonProperty("total_moves_made")
    int getTotalMovesMade();

    @JsonProperty("move_made_list")
    List<Integer> getMoveMadeList();

    @JsonProperty("timestamp_list")
    List<Long> getTimestampList();

    @JsonProperty("player_event_type_list")
    List<PlayerEventType> getPlayerEventTypeList();

    @JsonProperty("special_candy_matched_list")
    List<Map<CandyName, Integer>> getSpecialCandyMatchedList();

    @JsonProperty("combo_combined_list")
    List<Map<String, Integer>> getComboCombinedList();

    @JsonProperty("booster_used_list")
    List<Map<BoosterName, Integer>> getBoosterUsedList();

    @JsonProperty("score")
    @Value.Default
    default int getScore() {
        return -1;
    }

    @JsonProperty("star")
    @Value.Default
    default int getStar() {
        return -1;
    }

    @JsonProperty("objective_progress_list")
    List<Map<String, Integer>> getObjectiveProgressList(); // cumulative objective progress at each move

    @JsonProperty("level_result")
    Result getLevelResult();

    @JsonProperty("features")
    List<Double> getFeatures();

    @JsonProperty("label")
    @Value.Default
    default double getLabel() {
        return -1.0;
    }
}
