package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.BoardElement;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.Combo;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Result;
import java.util.Map;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutablePlayerEventDto.class)
@JsonDeserialize(as = ImmutablePlayerEventDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface PlayerEventDto {

    @JsonProperty("event_id")
    String getEventId();

    @JsonProperty("player_id")
    String getPlayerId();

    @JsonProperty("lives_before_start")
    int getLivesBeforeStart();

    @JsonProperty("game_session_id")
    String getGameSessionId();

    @JsonProperty("timestamp")
    long getTimestamp();

    @JsonProperty("player_event_type")
    PlayerEventType getPlayerEventType();

    @JsonProperty("level_id")
    String getLevelId();

    @JsonProperty("level")
    int getLevel();

    @JsonProperty("special_candy_matched")
    Map<CandyName, Integer> getSpecialCandyMatched();

    @JsonProperty("combo_combined")
    Map<Combo, Integer> getComboCombined();

    @JsonProperty("booster_used")
    Map<BoosterName, Integer> getBoosterUsed();

    @JsonProperty("lives_lost")
    int getLivesLost();

    @JsonProperty("lives_recharged")
    int getLivesRecharged();

    @JsonProperty("move_made")
    int getMoveMade();

    @JsonProperty("objective_progress")
    Map<BoardElement, Integer> getObjectiveProgress();

    @JsonProperty("level_result")
    Result getLevelResult();

    @JsonProperty("score")
    int getScore();

    @JsonProperty("star")
    int getStar();

    @JsonProperty("candy_drop")
    Map<BoardElement, Integer> getCandyDrop();

    @JsonProperty("extra_data")
    Map<String, Object> getExtraData();
}
