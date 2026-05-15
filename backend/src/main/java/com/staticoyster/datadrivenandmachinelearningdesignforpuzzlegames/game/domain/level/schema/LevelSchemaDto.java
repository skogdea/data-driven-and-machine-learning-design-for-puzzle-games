package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.schema;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.ingredient.IngredientName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.blocker.BlockerName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.secondaryelement.mechanism.MechanismName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.LevelType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.TargetScoreToGainStar;
import java.util.Map;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableLevelSchemaDto.class)
@JsonDeserialize(as = ImmutableLevelSchemaDto.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface LevelSchemaDto {

    @JsonProperty("level_id")
    String getLevelId();

    @JsonProperty("level")
    int getLevel();

    @JsonProperty("level_type")
    LevelType getLevelType();

    @JsonProperty("level_objective")
    Map<String, Integer> getLevelObjective();

    @JsonProperty("move_limit")
    int getMoveLimit();

    @JsonProperty("target_score_to_gain_star")
    TargetScoreToGainStar getTargetScoreToGainStar();

    @JsonProperty("candy_drop_blueprint_candy")
    Map<CandyName, Integer> getCandyDropBlueprintCandy();

    @JsonProperty("candy_drop_blueprint_booster")
    Map<BoosterName, Integer> getCandyDropBlueprintBooster();

    @JsonProperty("candy_drop_blueprint_ingredient")
    Map<IngredientName, Integer> getCandyDropBlueprintIngredient();

    @JsonProperty("candy_drop_blueprint_blocker")
    Map<BlockerName, Integer> getCandyDropBlueprintBlocker();

    @JsonProperty("candy_drop_blueprint_mechanism")
    Map<MechanismName, Integer> getCandyDropBlueprintMechanism();
}
