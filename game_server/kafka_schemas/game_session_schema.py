from datetime import datetime
from typing import Optional

from pydantic import BaseModel, Field, field_validator


class GameSessionSchema(BaseModel):
    game_session_id: str = Field(..., description="game session's unique ID")
    player_id: str = Field(..., description="player's unique ID")
    level_id: str = Field(..., description="level's unique ID")
    level: int = Field(..., description="level's unique number")
    start_time: datetime = Field(..., description="game session starts at")
    total_moves_made: int = Field(
        ..., description="the number of moves made till LEVEL_END"
    )
    score: int = Field(..., description="score of this game session")
    player_event_mapping_event_id: dict[str, str] = Field(
        ...,
        description="player_event_type map to event_id, which are two attributes of of player event object",
    )
    end_time: Optional[datetime] = None
    level_result: Optional[str] = None

    # Convert start_time, end_time to datetime before Pydantic serialization and validation:
    @field_validator("start_time", "end_time", mode="before")
    def convert_start_time_to_datetime(cls, v):
        if isinstance(v, (int, float, str)):
            return datetime.fromtimestamp(int(v) / 1000.0)
        return v
