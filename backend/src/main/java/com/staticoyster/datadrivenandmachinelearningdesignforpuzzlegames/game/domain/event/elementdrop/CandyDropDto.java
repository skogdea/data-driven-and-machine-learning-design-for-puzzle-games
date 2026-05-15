package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.elementdrop;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import java.util.Map;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableCandyDropDto.class)
@JsonDeserialize(as = ImmutableCandyDropDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface CandyDropDto {

    @JsonProperty("board_element")
    String getBoardElement();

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

    @JsonProperty("candy")
    Map<CandyName, Integer> getCandy();

    @JsonProperty("extra_data")
    Map<String, Object> getExtraData();
}
