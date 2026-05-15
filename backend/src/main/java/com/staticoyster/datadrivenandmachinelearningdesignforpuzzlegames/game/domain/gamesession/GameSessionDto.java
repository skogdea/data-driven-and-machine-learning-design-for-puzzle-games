package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.gamesession;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Result;
import java.time.Instant;
import java.util.Map;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableGameSessionDto.class)
@JsonDeserialize(as = ImmutableGameSessionDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface GameSessionDto {

    @JsonProperty("id")
    String getId();

    @JsonProperty("game_session_id")
    String getGameSessionId();

    @JsonProperty("player_id")
    String getPlayerId();

    @JsonProperty("level_id")
    String getLevelId();

    @JsonProperty("level")
    int getLevel();

    @JsonProperty("start_time")
    Instant getStartTime();

    @JsonProperty("end_time")
    Instant getEndTime();

    @JsonProperty("level_result")
    Result getLevelResult();

    @JsonProperty("total_moves_made")
    int getTotalMovesMade();

    @JsonProperty("score")
    int getScore();

    @JsonProperty("player_events")
    Map<PlayerEventType, String> getPlayerEventMappingEventId();
}
