package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.boardsnapshot;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value;
import org.springframework.data.annotation.TypeAlias;

@Value.Immutable
@JsonSerialize(as = ImmutableTileDto.class)
@JsonDeserialize(as = ImmutableTileDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
@TypeAlias("Tile")
public interface TileDto {

    @JsonProperty("x")
    int getX();

    @JsonProperty("y")
    int getY();

    @JsonProperty("board_element")
    String getBoardElement();
}
