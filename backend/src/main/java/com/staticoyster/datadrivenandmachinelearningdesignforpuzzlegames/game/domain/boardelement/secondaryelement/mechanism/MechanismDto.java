package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.mechanism;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableMechanismDto.class)
@JsonDeserialize(as = ImmutableMechanismDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface MechanismDto {

    @JsonProperty("mechanism_id")
    String getMechanismId();

    @JsonProperty("board_element")
    String getBoardElement();

    @JsonProperty("mechanism")
    MechanismName getMechanism();
}
