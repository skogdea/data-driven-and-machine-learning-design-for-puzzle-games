package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.schema;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.booster.BoosterName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.boardelement.primaryelement.candy.CandyName;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.event.playerevent.PlayerEventType;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.game.domain.level.Result;
import java.util.Map;
import org.immutables.value.Value;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "player_event_type", visible = true)
@JsonSubTypes({
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.LevelStartSchemaDto.class, name = "LEVEL_START"),
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.MoveMadeSchemaDto.class, name = "MOVE_MADE"),
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.SpecialCandyMatchedSchemaDto.class, name = "SPECIAL_CANDY_MATCHED"),
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.ComboCombinedSchemaDto.class, name = "COMBO_COMBINED"),
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.BoosterUsedSchemaDto.class, name = "BOOSTER_USED"),
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.LivesLostSchemaDto.class, name = "LIVES_LOST"),
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.LivesRechargedSchemaDto.class, name = "LIVES_RECHARGED"),
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.LevelResultSchemaDto.class, name = "LEVEL_RESULT"),
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.ScoreGainedSchemaDto.class, name = "SCORE_GAINED"),
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.StarGainedSchemaDto.class, name = "STAR_GAINED"),
    @JsonSubTypes.Type(value = PlayerEventSchemaDto.LevelEndSchemaDto.class, name = "LEVEL_END"),
})
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public interface PlayerEventSchemaDto {

    @JsonProperty("event_id")
    String getEventId();

    @JsonProperty("player_id")
    String getPlayerId();

    @JsonProperty("game_session_id")
    String getGameSessionId();

    @JsonProperty("timestamp")
    long getTimestamp();

    @JsonProperty("player_event_type")
    PlayerEventType getPlayerEventType();

    @JsonProperty("level_id")
    String getLevelId();

    @JsonProperty("level")
    int getLevel();

    @JsonProperty("actual_progress")
    double getMoveProgress();

    @JsonProperty("move_made")
    int getMoveMade();

    @JsonProperty("objective_progress")
    Map<String, Integer> getObjectiveProgress();

    @Value.Immutable
    @JsonSerialize(as = ImmutableLevelStartSchemaDto.class)
    @JsonDeserialize(as = ImmutableLevelStartSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface LevelStartSchemaDto extends PlayerEventSchemaDto {
        Map<String, Integer> getCandyDrop();
    }

    @Value.Immutable
    @JsonSerialize(as = ImmutableMoveMadeSchemaDto.class)
    @JsonDeserialize(as = ImmutableMoveMadeSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface MoveMadeSchemaDto extends PlayerEventSchemaDto {
        Map<String, Integer> getCandyDrop();
    }

    @Value.Immutable
    @JsonSerialize(as = ImmutableSpecialCandyMatchedSchemaDto.class)
    @JsonDeserialize(as = ImmutableSpecialCandyMatchedSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface SpecialCandyMatchedSchemaDto extends PlayerEventSchemaDto {
        Map<String, Integer> getCandyDrop();

        Map<CandyName, Integer> getSpecialCandyMatched();
    }

    @Value.Immutable
    @JsonSerialize(as = ImmutableComboCombinedSchemaDto.class)
    @JsonDeserialize(as = ImmutableComboCombinedSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface ComboCombinedSchemaDto extends PlayerEventSchemaDto {
        Map<String, Integer> getCandyDrop();

        Map<String, Integer> getComboCombined();
    }

    @Value.Immutable
    @JsonSerialize(as = ImmutableBoosterUsedSchemaDto.class)
    @JsonDeserialize(as = ImmutableBoosterUsedSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface BoosterUsedSchemaDto extends PlayerEventSchemaDto {
        Map<String, Integer> getCandyDrop();

        Map<BoosterName, Integer> getBoosterUsed();
    }

    @Value.Immutable
    @JsonSerialize(as = ImmutableLivesLostSchemaDto.class)
    @JsonDeserialize(as = ImmutableLivesLostSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface LivesLostSchemaDto extends PlayerEventSchemaDto {
        @JsonProperty("lives_before_start")
        int getLivesBeforeStart();

        @JsonProperty("lives_lost")
        int getLivesLost();
    }

    @Value.Immutable
    @JsonSerialize(as = ImmutableLivesRechargedSchemaDto.class)
    @JsonDeserialize(as = ImmutableLivesRechargedSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface LivesRechargedSchemaDto extends PlayerEventSchemaDto {
        @JsonProperty("lives_before_start")
        int getLivesBeforeStart();

        @JsonProperty("lives_recharged")
        int getLivesRecharged();
    }

    @Value.Immutable
    @JsonSerialize(as = ImmutableLevelResultSchemaDto.class)
    @JsonDeserialize(as = ImmutableLevelResultSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface LevelResultSchemaDto extends PlayerEventSchemaDto {
        @JsonProperty("level_result")
        Result getLevelResult();
    }

    @Value.Immutable
    @JsonSerialize(as = ImmutableScoreGainedSchemaDto.class)
    @JsonDeserialize(as = ImmutableScoreGainedSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface ScoreGainedSchemaDto extends PlayerEventSchemaDto {
        int getScore();
    }

    @Value.Immutable
    @JsonSerialize(as = ImmutableStarGainedSchemaDto.class)
    @JsonDeserialize(as = ImmutableStarGainedSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface StarGainedSchemaDto extends PlayerEventSchemaDto {
        int getStar();
    }

    @Value.Immutable
    @JsonSerialize(as = ImmutableLevelEndSchemaDto.class)
    @JsonDeserialize(as = ImmutableLevelEndSchemaDto.class)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    interface LevelEndSchemaDto extends PlayerEventSchemaDto {}
}
