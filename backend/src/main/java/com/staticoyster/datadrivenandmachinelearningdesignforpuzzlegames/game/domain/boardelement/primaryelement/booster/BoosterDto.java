package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableBoosterDto.class)
@JsonDeserialize(as = ImmutableBoosterDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface BoosterDto {

    @JsonProperty("booster_id")
    String getBoosterId();

    @JsonProperty("board_element")
    String getBoardElement();

    @JsonProperty("booster")
    BoosterName getBooster();
}
