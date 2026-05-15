import logging

from pydantic import BaseModel, Field, field_validator

from config.logging_config import setup_logging
from data_generator.constant import CandyName, BoosterName, Result, PlayerEventType

setup_logging()
logger = logging.getLogger(__name__)
# logger.setLevel(logging.INFO)


class CandyDropWrapper(BaseModel):
    name: str
    amount: int


class SpecialCandyMatchedWrapper(BaseModel):
    special_candy_matched: CandyName
    amount: int


class ComboCombinedWrapper(BaseModel):
    combo: str
    amount: int


class BoosterUsedWrapper(BaseModel):
    booster_used: BoosterName
    amount: int


class ObjectiveProgressWrapper(BaseModel):
    objective: str
    progress: int


# Encapsulate candy_drop field and its validator:
class ConvertCandyDropToList(BaseModel):
    candy_drop: list[CandyDropWrapper] | None = None

    # Convert dict to list[CandyDropWrapper] for candy_drop before Pydantic serialization and validation:
    @field_validator("candy_drop", mode="before")
    def convert_candy_drop_to_list_wrapper(cls, v):
        if isinstance(v, dict):
            return [{"name": k, "amount": v} for k, v in v.items()]
        return v


class PlayerEventSchema(BaseModel):
    event_id: str = Field(..., description="player event's unique ID")
    player_id: str = Field(..., description="player's unique ID")
    game_session_id: str = Field(..., description="game session's unique ID")
    timestamp: int = Field(..., description="timestamp when this player event occurred")
    player_event_type: PlayerEventType = Field(
        ..., description="like LEVEL_START, BOOSTER_USED etc."
    )
    level_id: str = Field(..., description="level's unique ID")
    level: int = Field(..., description="level's unique number")
    move_progress: float = Field(..., description="move_limit divided by move_made")
    move_made: int = Field(..., description="current move")
    objective_progress: list[ObjectiveProgressWrapper] = Field(
        ...,
        description="How much has been completed against level objectives at each move_made",
    )

    # Convert dict to list[ObjectiveProgressWrapper] for objective_progress
    # before Pydantic serialization and validation:
    @field_validator("objective_progress", mode="before")
    def convert_objective_progress_to_list_wrapper(cls, v):

        logger.info(f"objective_progress input: {v} with type {type(v)}")
        if isinstance(v, dict):
            converted = []
            for name, amount in v.items():
                converted.append({"objective": name, "progress": amount})
            return converted
        return v


class LevelStartSchema(PlayerEventSchema, ConvertCandyDropToList):
    candy_drop: list[CandyDropWrapper] = Field(
        ...,
        description="can be regarded as the board state of the initial board, what the element is in each tile",
    )


class MoveMadeSchema(PlayerEventSchema, ConvertCandyDropToList):
    candy_drop: list[CandyDropWrapper] = Field(
        ..., description="candy drop after each move"
    )


class SpecialCandyMatchedSchema(PlayerEventSchema, ConvertCandyDropToList):
    candy_drop: list[CandyDropWrapper] = Field(
        ..., description="candy drop after the move when this event occurred"
    )
    special_candy_matched: list[SpecialCandyMatchedWrapper] = Field(
        ..., description="which and how many special candies matched"
    )

    # Convert dict to list[SpecialCandyMatchedWrapper] for special_candy_matched
    # before Pydantic serialization and validation:
    @field_validator("special_candy_matched", mode="before")
    def convert_special_candy_matched_to_list_wrapper(cls, v):
        if isinstance(v, dict):
            return [{"special_candy_matched": k, "amount": v} for k, v in v.items()]
        return v


class ComboCombinedSchema(PlayerEventSchema, ConvertCandyDropToList):
    candy_drop: list[CandyDropWrapper] = Field(
        ..., description="candy drop after the move when this event occurred"
    )
    combo_combined: list[ComboCombinedWrapper] = Field(
        ..., description="which and how many combo combined"
    )

    # Convert dict to list[ComboCombinedWrapper] for combo_combined before Pydantic serialization and validation:
    @field_validator("combo_combined", mode="before")
    def convert_combo_combined_to_list_wrapper(cls, v):
        if isinstance(v, dict):
            return [{"combo": k, "amount": v} for k, v in v.items()]
        return v


class BoosterUsedSchema(PlayerEventSchema, ConvertCandyDropToList):
    candy_drop: list[CandyDropWrapper] = Field(
        ..., description="candy drop after the move when this event occurred"
    )
    booster_used: list[BoosterUsedWrapper] = Field(
        ..., description="which booster is used"
    )

    # Convert dict to list[BoosterUsedWrapper] for booster_used before Pydantic serialization and validation:
    @field_validator("booster_used", mode="before")
    def convert_combo_combined_to_list_wrapper(cls, v):
        if isinstance(v, dict):
            return [{"booster_used": k, "amount": v} for k, v in v.items()]
        return v


class LivesLostSchema(PlayerEventSchema):
    lives_before_start: int = Field(
        ...,
        description="how many lives/hearts does the player have before start this game session",
    )
    lives_lost: int = Field(
        ..., description="how many lives/hearts lost in this game session"
    )


class LivesRechargedSchema(PlayerEventSchema):
    lives_before_start: int = Field(
        ...,
        description="how many lives/hearts does the player have before this game session",
    )
    lives_recharged: int = Field(
        ...,
        description="how many lives/hearts recharged in this game session, one each 30 min",
    )


class LevelResultSchema(PlayerEventSchema):
    level_result: Result = Field(..., description="it's WIN or LOSE")


class ScoreGainedSchema(PlayerEventSchema):
    score: int = Field(..., description="what's the score for this game session")


class StarGainedSchema(PlayerEventSchema):
    star: int = Field(..., description="how many stars gained in this game session")


class LevelEndSchema(PlayerEventSchema):
    pass
