import logging
import random
import uuid
from dataclasses import dataclass

from pymongo import MongoClient

from config.logging_config import setup_logging

client = MongoClient("mongodb://mongodb:mongodb@localhost:27019")
db = client["candy_crush_db"]

player_collection = db["player"]

setup_logging()
logger = logging.getLogger(__name__)
# logger.setLevel(logging.INFO)


@dataclass
class Player:
    player_id: str
    player: int


def generate_player(player: int) -> Player:

    players_pool = generate_players_pool()
    logger.info(f"[MAIN] size of players_pool={len(players_pool)}")

    player_id = generate_player_id(players_pool)
    player_map = {}

    # Mapping in one game session:
    def map_player_id_to_player(player: int) -> str:
        return player_map.setdefault(player, player_id)

    return Player(
        player_id=map_player_id_to_player(player),
        player=player,  # which is player No.
    )


# Sample of only 100 players will avoid a sparse data distribution:
def generate_players_pool() -> list[str]:
    return [str(uuid.uuid4()) for _ in range(100)]


# Choose one player from the pool:
def generate_player_id(players_pool: list[str]) -> str:
    return random.choice(players_pool)
