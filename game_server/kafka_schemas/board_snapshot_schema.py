import logging

from pydantic import BaseModel, Field, field_validator

from config.logging_config import setup_logging
from data_generator.constant import LevelType

setup_logging()
logger = logging.getLogger(__name__)
# logger.setLevel(logging.INFO)


class Tile(BaseModel):
    x: int = Field(..., alias="row")
    y: int = Field(..., alias="col")
    board_element: str = Field(..., alias="board_element")


class ObjectiveProgressWrapper(BaseModel):
    objective: str
    progress: int


class BoardSnapshotSchema(BaseModel):
    snapshot_id: str = Field(..., description="snapshot's unique ID")
    timestamp: int = Field(..., description="timestamp when the snapshot is taken")
    level_id: str = Field(..., description="level's unique ID")
    level: int = Field(..., description="level's unique number")
    level_type: LevelType = Field(
        ..., description="level's type, like jelly level, candy order level"
    )
    move_progress: float = Field(..., description="move_limit divided by move_made")
    game_session_id: str = Field(..., description="game session's unique ID")
    event_id: str = Field(..., description="player event's unique ID")
    move_limit: int = Field(..., description="max. number of move for each level")
    objective_progress: list[ObjectiveProgressWrapper] = Field(
        ...,
        description="How much has been completed against level objectives at each move_made",
    )
    move_left: int = Field(
        ..., description="How many moves left comparing move_made against move_limit"
    )
    tiles: list[Tile] = Field(
        ...,
        description="what the board element is in each tile, in other words, board state",
    )
    if_achieved: bool = Field(
        ..., description="whether the level objective is achieved"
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
