import uuid
from dataclasses import dataclass
from datetime import datetime, timezone
from typing import Optional, TYPE_CHECKING
from pymongo import MongoClient
from constant import PlayerEventType
from data_generator_player import Player
from data_generator_level import Level

if TYPE_CHECKING:
    # Import the actual class here, which is only used by the linter/IDE:
    from data_generator_player_event import PlayerEvent

client = MongoClient("mongodb://mongodb:mongodb@localhost:27019")
db = client["candy_crush_db"]

game_session_collection = db["gameSession"]


@dataclass
class GameSession:
    game_session_id: str
    player_id: str
    level_id: str
    level: int
    start_time: datetime
    total_moves_made: int
    score: int
    player_event_mapping_event_id: dict[str, str]
    # end_time is a placeholder int until player events are generated, and it will be set by the caller retrieving
    # LevelEnd which has the attribute - timestamp:
    end_time: Optional[datetime] = None
    level_result: Optional[str] = None  # also a placeholder


def generate_game_session(level: Level, player: Player) -> GameSession:

    player_event_mapping_event_id = {}
    total_moves_made = 0
    score = 0

    return GameSession(
        game_session_id=str(uuid.uuid4()),
        player_id=player.player_id,
        level_id=level.level_id,
        level=level.level,
        start_time=datetime.now(timezone.utc),
        end_time=None,
        level_result=None,
        total_moves_made=total_moves_made,
        score=score,
        player_event_mapping_event_id=player_event_mapping_event_id,
    )


# Update the end_time of the GameSession using the timestamp of the Level_End event, the caller(main.py) will call it
# when game_session and player_events are generated:
# list["PlayerEvent"] - double quotes is to avoid the circular imports, and GameSession upstreams PlayerEvent,
# upstream shouldn't import downstream:
def update_game_session_end_time(
    game_session: GameSession, player_events: list["PlayerEvent"]
) -> None:
    level_end_event = next(
        (
            e
            for e in player_events
            if e.player_event_type == PlayerEventType.LEVEL_END.name
        ),
        None,
    )
    if level_end_event:
        game_session.end_time = datetime.fromtimestamp(
            level_end_event.timestamp / 1000, tz=timezone.utc
        )


# Update player_event_mapping_event_id of the GameSession using attributes player_event_type and event_id
# of player event object, the caller(main.py) will call it when game_session and player_events are generated:
def update_player_event_mapping_event_id(
    game_session: GameSession, player_events: list["PlayerEvent"]
) -> None:
    player_event_mapping_event_id = {
        e.player_event_type: e.event_id for e in player_events
    }
    game_session.player_event_mapping_event_id = player_event_mapping_event_id


def update_total_moves_made(
    game_session: GameSession, player_events: list["PlayerEvent"]
) -> None:
    level_end_event = next(
        (
            e
            for e in player_events
            if e.player_event_type == PlayerEventType.LEVEL_END.name
        ),
        None,
    )
    if level_end_event:
        game_session.total_moves_made = level_end_event.move_made


def update_score(game_session: GameSession, player_events: list["PlayerEvent"]) -> None:
    score_gained_event = next(
        (
            e
            for e in player_events
            if e.player_event_type == PlayerEventType.SCORE_GAINED.name
        ),
        None,
    )
    if score_gained_event:
        game_session.score = score_gained_event.score


def update_level_result(
    game_session: GameSession, player_events: list["PlayerEvent"]
) -> None:
    level_result_event = next(
        (
            e
            for e in player_events
            if e.player_event_type == PlayerEventType.LEVEL_RESULT.name
        ),
        None,
    )
    if level_result_event:
        game_session.level_result = level_result_event.level_result
