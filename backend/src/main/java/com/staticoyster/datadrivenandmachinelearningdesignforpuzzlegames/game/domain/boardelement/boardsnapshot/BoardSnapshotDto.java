package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.BoardElement;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.LevelType;
import java.util.List;
import java.util.Map;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableBoardSnapshotDto.class)
@JsonDeserialize(as = ImmutableBoardSnapshotDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface BoardSnapshotDto {

    @JsonProperty("snapshot_id")
    String getSnapshotId();

    @JsonProperty("timestamp")
    long getTimestamp();

    @JsonProperty("level_id")
    String getLevelId();

    @JsonProperty("level")
    int getLevel();

    @JsonProperty("level_type")
    LevelType getLevelType();

    @JsonProperty("game_session_id")
    String getGameSessionId();

    @JsonProperty("event_id")
    String getEventId();

    @JsonProperty("move_limit")
    int getMoveLimit();

    @JsonProperty("objective_progress")
    Map<BoardElement, Integer> getObjectiveProgress(); // cumulative

    @JsonProperty("move_left")
    int getMoveLeft();

    @JsonProperty("tiles")
    List<Tile> getTiles();
}
