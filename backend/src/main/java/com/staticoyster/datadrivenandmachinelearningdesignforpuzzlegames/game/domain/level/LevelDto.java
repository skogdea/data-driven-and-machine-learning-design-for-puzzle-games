package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.ingredient.IngredientName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.blocker.BlockerName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.mechanism.MechanismName;
import java.util.Map;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableLevelDto.class)
@JsonDeserialize(as = ImmutableLevelDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface LevelDto {

    @JsonProperty("level_id")
    String getLevelId();

    @JsonProperty("level")
    int getLevel();

    @JsonProperty("level_type")
    LevelType getLevelType();

    @JsonProperty("level_objective")
    Map<LevelObjective, Integer> getLevelObjective();

    @JsonProperty("move_limit")
    int getMoveLimit();

    @JsonProperty("target_score_to_gain_star")
    TargetScoreToGainStar getTargetScoreToGainStar();

    @JsonProperty("candy_drop_blueprint_by_candy")
    Map<CandyName, Integer> getCandyDropBlueprintByCandy();

    @JsonProperty("candy_drop_blueprint_by_booster")
    Map<BoosterName, Integer> getCandyDropBlueprintByBooster();

    @JsonProperty("candy_drop_blueprint_by_ingredient")
    Map<IngredientName, Integer> getCandyDropBlueprintByIngredient();

    @JsonProperty("candy_drop_blueprint_by_blocker")
    Map<BlockerName, Integer> getCandyDropBlueprintByBlocker();

    @JsonProperty("candy_drop_blueprint_by_mechanism")
    Map<MechanismName, Integer> getCandyDropBlueprintByMechanism();
}
