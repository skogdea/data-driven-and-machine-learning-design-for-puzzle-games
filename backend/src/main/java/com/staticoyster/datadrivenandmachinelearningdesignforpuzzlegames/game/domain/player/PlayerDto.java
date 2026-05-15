package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.player;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutablePlayerDto.class)
@JsonDeserialize(as = ImmutablePlayerDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface PlayerDto {

    @JsonProperty("player_id")
    String getPlayerId();

    @JsonProperty("player")
    int getPlayer();

    //    @JsonProperty("account_name")
    //    String getAccountName();
    //
    //    @JsonProperty("email")
    //    String getEmail();
    //
    //    @JsonProperty("score")
    //    int getScore();
    //
    //    @JsonProperty("star")
    //    int getStar();
    //
    //    @JsonProperty("xp")
    //    int getXp();
    //
    //    @JsonProperty("lives")
    //    int getLives();
    //
    //    @JsonProperty("booster_inventory")
    //    int getBoosterInventory();
    //
    //    @JsonProperty("levels_completed")
    //    int getLevelsCompleted();
    //
    //    @JsonProperty("extra_data")
    //    Map<String, Object> getExtraData();
}
