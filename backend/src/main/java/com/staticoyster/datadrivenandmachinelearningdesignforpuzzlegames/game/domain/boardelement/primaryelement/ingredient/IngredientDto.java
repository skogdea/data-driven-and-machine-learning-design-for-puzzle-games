package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.ingredient;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableIngredientDto.class)
@JsonDeserialize(as = ImmutableIngredientDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface IngredientDto {

    @JsonProperty("ingredient_id")
    String getIngredientId();

    @JsonProperty("board_element")
    String getBoardElement();

    @JsonProperty("ingredient")
    IngredientName getIngredient();
}
