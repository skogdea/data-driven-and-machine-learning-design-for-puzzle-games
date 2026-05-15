package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.blocker;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableBlockerDto.class)
@JsonDeserialize(as = ImmutableBlockerDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface BlockerDto {

    @JsonProperty("blocker_id")
    String getBlockerId();

    @JsonProperty("board_element")
    String getBoardElement();

    @JsonProperty("blocker")
    BlockerName getBlocker();
}
