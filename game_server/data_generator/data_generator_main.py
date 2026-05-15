import logging
import random
from dataclasses import asdict

from pymongo import UpdateOne, MongoClient

from config.logging_config import setup_logging
from data_generator_level import generate_level, level_collection, Level
from data_generator_game_session import (
    generate_game_session,
    update_game_session_end_time,
    update_player_event_mapping_event_id,
    game_session_collection,
    update_total_moves_made,
    update_score,
    update_level_result,
)
from data_generator_player_event import generate_player_events, player_event_collection
from data_generator_board_snapshot import (
    generate_board_snapshots,
    board_snapshot_collection,
)
from utils import (
    generate_layout,
    generate_initial_candy_drop,
    choose_one_level_id,
    choose_one_player_id,
)
from data_generator_player import generate_player, player_collection, Player

client = MongoClient("mongodb://mongodb:mongodb@localhost:27019")
db = client["candy_crush_db"]

setup_logging()
logger = logging.getLogger(__name__)
# logger.setLevel(logging.INFO)


# Generate all levels (level 1 - 100):
def level_config():
    levels = []
    for i in range(1, 101):
        # Generate the total number of candy drop that needed to generate Level:
        candy_drop_blueprint_amount = random.choice([4000, 5000])
        # Generate Level:
        level = generate_level(candy_drop_blueprint_amount, i)
        levels.append(asdict(level))

    # Save in Mongodb:
    level_collection.insert_many(levels)
    logging.warning(f"Inserted {len(levels)} levels")
    return levels


# Generate all 100 players:
def player_config():
    players = []
    for i in range(1, 101):
        # Generate Player:
        player = generate_player(i)
        logger.info(f"[MAIN] player={player}")
        players.append(asdict(player))

    # Save in Mongodb:
    player_collection.insert_many(players)
    logging.warning(f"Inserted {len(players)} players")
    return players


def data_generator_game_session_player_event_board_snapshot():
    # Get the dict of {level: level_id} of all levels (level 1 - level 100) from Mongodb:
    all_levels_map_to_level_ids = {
        level["level"]: level["level_id"]
        for level in level_collection.find({}, {"level": 1, "level_id": 1})
    }

    if not all_levels_map_to_level_ids:
        raise RuntimeError(
            "No levels found in MongoDB! Did you run `python main.py level_config` first?"
        )

    # Get the dict of {player: player_id} of all 100 players from Mongodb:
    all_players_map_to_player_ids = {
        player["player"]: player["player_id"]
        for player in player_collection.find({}, {"player": 1, "player_id": 1})
    }

    if not all_players_map_to_player_ids:
        raise RuntimeError(
            "No players found in MongoDB! Did you run 'python main.py player_config' first?"
        )

    game_sessions = []
    player_events_to_dict = []
    board_snapshots_to_dict = []

    for _ in range(1000):  # 1000 each time
        # Choose one level_id from all levels:
        level_id = choose_one_level_id(all_levels_map_to_level_ids)

        # Using level_id to retrieve the level object from Mongodb and exclude the id field:
        level_dict = level_collection.find_one({"level_id": level_id}, {"_id": 0})
        logger.info(f"level_dict={level_dict}")

        # Convert level dict to object:
        level = Level(**level_dict)

        # Choose one player_id from all players:
        player_id = choose_one_player_id(all_players_map_to_player_ids)
        logger.info(f"[main] player_id={player_id}")

        # Using player_id to retrieve the player object from Mongodb and exclude the id field:
        player_dict = player_collection.find_one({"player_id": player_id}, {"_id": 0})
        logger.info(f"player_dict={player_dict}")

        # Convert player dict to object:
        player = Player(**player_dict)

        # Generate GameSession with the current level and player:
        game_session = generate_game_session(level, player)
        logger.info(f"[main] ARGUMENT: game_session: player_id={player.player_id}")

        # Generate PlayerEvents and all parameters needed:
        candy_drop_blueprint = {
            **(level.candy_drop_blueprint_candy or {}),
            **(level.candy_drop_blueprint_booster or {}),
            **(level.candy_drop_blueprint_ingredient or {}),
            **(level.candy_drop_blueprint_blocker or {}),
            **(level.candy_drop_blueprint_mechanism or {}),
        }
        logger.info(
            f"amount of candy_drop_blueprint={sum(candy_drop_blueprint.values())}"
        )

        layout = generate_layout(level.level)
        # Initialize candy dropped already:
        candy_dropped_already = {name: 0 for name in candy_drop_blueprint}
        logger.info(
            f"[main] amount of candy_dropped_already={sum(candy_dropped_already.values())}"
        )

        initial_candy_drop_and_tiles = generate_initial_candy_drop(
            level.candy_drop_blueprint_candy,
            layout,
            candy_drop_blueprint,
            candy_dropped_already,
        )
        initial_candy_drop = initial_candy_drop_and_tiles.get("initial_candy_drop", {})
        logger.info(
            f"[main] amount of initial_candy_drop={sum(initial_candy_drop.values())}"
        )
        initial_tiles = initial_candy_drop_and_tiles.get("initial_tiles", {})
        logger.info(f"[main] len of initial_tiles={len(initial_tiles)}")

        # Update candy_dropped_already after generating initial_candy_drop:
        candy_dropped_already = initial_candy_drop
        logger.info(
            f"[main] amount of candy_dropped_already after initial candy drop="
            f"{sum(candy_dropped_already.values())}"
        )

        # Generate player_events based on these arguments above, among them, candy_dropped_already is the updated
        # after generating initial candy drop:
        player_events = generate_player_events(
            level,
            game_session,
            player,
            candy_drop_blueprint,
            candy_dropped_already,
            initial_candy_drop,
            layout,
        )
        logger.info(
            f"main [ARGUMENT - generate_player_events()] player_events: player_id={player_id}",
            f"size of player_events={len(player_events)}"
            f"amount of candy_dropped_already after initial candy drop={sum(candy_dropped_already.values())}, "
            f"the result now is initial candy drop amount + candy drop amount in this game session",
        )
        player_events_to_dict.extend(asdict(event) for event in player_events)

        # Generate BoardSnapshot and all parameters needed:
        objective = level.level_objective

        snapshots = generate_board_snapshots(
            level, game_session, player_events, initial_tiles, objective
        )

        for snapshot in snapshots:
            board_snapshots_to_dict.append(asdict(snapshot))

        # Update the end_time of the GameSession using the timestamp of the Level_End event after game_session
        # and player_events are generated:
        update_game_session_end_time(game_session, player_events)

        # Update player_event_mapping_event_id of the GameSession using player_event_type and event_id
        # of player_events object after game_session and player_events are generated:
        update_player_event_mapping_event_id(game_session, player_events)

        # Same logic as update_game_session_end_time():
        update_total_moves_made(game_session, player_events)

        # Same logic as update_game_session_end_time():
        update_score(game_session, player_events)

        # Same logic as update_game_session_end_time():
        update_level_result(game_session, player_events)

        game_sessions.append(asdict(game_session))

    # Write the updated player_event_mapping_event_id, end_time, total_moves_made, score back to Mongodb:
    bulk_ops = []
    # Loop the objects in memory:
    for g in game_sessions:
        bulk_ops.append(
            UpdateOne(
                {"game_session_id": g["game_session_id"]}, {"$set": g}, upsert=True
            )
        )
    for g in game_sessions:
        logger.info(g["end_time"], g["total_moves_made"], g["score"], g["level_result"])

    if bulk_ops:
        game_session_collection.bulk_write(bulk_ops, ordered=False)
        # logger.info("Bulk write result:", result.bulk_api_result)
        logger.info(f"count_documents {game_session_collection.count_documents({})}")
        logging.warning(f"Inserted {len(game_sessions)} game sessions")

    player_event_collection.insert_many(player_events_to_dict)
    logging.warning(f"Inserted {len(player_events_to_dict)} sets of player events")

    board_snapshot_collection.insert_many(board_snapshots_to_dict)
    logging.warning(f"Inserted {len(board_snapshots_to_dict)} sets of board snapshots")

    return game_sessions, player_events_to_dict, board_snapshots_to_dict


def data_generator_main():
    levels = []
    players = []
    # Run level_config() first and once:
    if level_collection.count_documents({}) == 0:
        # Run it for the first time:
        levels = level_config()

    # As same as level_config():
    if player_collection.count_documents({}) == 0:
        players = player_config()

    # Run other 3 modules:
    game_sessions, player_events, board_snapshots = (
        data_generator_game_session_player_event_board_snapshot()
    )
    # Also return levels, if not first time run, return an empty list of levels:
    # This is for kafka_producer to send levelsSchema to KafkaConsumer:
    return levels, players, game_sessions, player_events, board_snapshots


if __name__ == "__main__":
    data_generator_main()
