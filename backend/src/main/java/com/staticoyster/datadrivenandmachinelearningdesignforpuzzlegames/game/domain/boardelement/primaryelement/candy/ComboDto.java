package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.util.Set;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableComboDto.class)
@JsonDeserialize(as = ImmutableComboDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface ComboDto {

    @JsonProperty("combo_id")
    String getComboId();

    @JsonProperty("combo")
    Set<CandyName> getCombo();
}
