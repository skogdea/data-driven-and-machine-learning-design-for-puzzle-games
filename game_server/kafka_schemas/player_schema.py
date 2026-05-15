from pydantic import BaseModel, Field


class PlayerSchema(BaseModel):
    player_id: str = Field(..., description="player's unique ID")
    player: int = Field(..., description="player's unique number")
