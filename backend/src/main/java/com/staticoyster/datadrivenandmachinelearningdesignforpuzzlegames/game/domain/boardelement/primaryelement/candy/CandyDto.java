package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableCandyDto.class)
@JsonDeserialize(as = ImmutableCandyDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface CandyDto {

    @JsonProperty("candy_id")
    String getCandyId();

    @JsonProperty("board_element")
    String getBoardElement();

    @JsonProperty("candy_type")
    CandyType getCandyType();

    @JsonProperty("candy")
    Candy getCandy();

    @JsonProperty("candy_color")
    CandyColor getCandyColor();
}
