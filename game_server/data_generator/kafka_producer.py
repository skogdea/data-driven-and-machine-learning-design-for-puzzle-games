from datetime import datetime, timezone
import json
import logging
from enum import Enum

from bson import ObjectId
from confluent_kafka import Producer
from pymongo import MongoClient

from data_generator.data_generator_main import data_generator_main
from kafka_schemas.board_snapshot_schema import BoardSnapshotSchema
from kafka_schemas.game_session_schema import GameSessionSchema
from kafka_schemas.level_schema import LevelSchema
from kafka_schemas.player_event_schema import (
    PlayerEventSchema,
    LevelStartSchema,
    MoveMadeSchema,
    SpecialCandyMatchedSchema,
    ComboCombinedSchema,
    BoosterUsedSchema,
    LivesLostSchema,
    LivesRechargedSchema,
    LevelResultSchema,
    ScoreGainedSchema,
    StarGainedSchema,
)
from kafka_schemas.player_schema import PlayerSchema

# Kafka config:
producer = Producer({"bootstrap.servers": "localhost:9092"})

# MongoDB config:
mongo_client = MongoClient(
    "mongodb://mongodb:mongodb@localhost:27019/candy_crush_db?authSource=admin"
)
db = mongo_client["candy_crush_db"]
collection = db["kafka"]

# Log config:
logger = logging.getLogger(__name__)
# Set level of logger:
logger.setLevel(logging.ERROR)
# Not print into the console:
logger.propagate = False
# Initialize handler for this class:
handler = logging.FileHandler("producer_error.log")
# Set level:
handler.setLevel(logging.ERROR)
# Set format:
formatter = logging.Formatter("%(asctime)s [%(levelname)s] %(message)s")
handler.setFormatter(formatter)
# Add handler to logger:
logger.addHandler(handler)


# Call the main function of data_generator_main.py to produce data and send to Kafka one by one:
def produce_and_send(
    levels: list,
    players: list,
    game_sessions: list,
    player_events: list,
    board_snapshots: list,
):
    level = {}
    player = {}
    game_session = {}
    player_event = {}
    board_snapshot = {}
    try:
        for level in levels:
            # Data validating: unpack levels, pass each level object to LevelSchema to validate and instantiate it to
            # a levelSchema object:
            validated = LevelSchema(**level)
            producer.produce(
                "levels",
                key=str(level["level_id"]),
                value=json.dumps(
                    validated.model_dump(by_alias=True), default=json_serializer
                ).encode("utf-8"),
                callback=delivery_report,
            )

        for player in players:
            validated = PlayerSchema(**player)
            producer.produce(
                "players",
                key=str(player["player_id"]),
                value=json.dumps(
                    validated.model_dump(by_alias=True), default=json_serializer
                ).encode("utf-8"),
                callback=delivery_report,
            )

        for game_session in game_sessions:
            logger.debug("game_session before validate", game_session)
            # Data validating: unpack game_sessions, pass each game session object to GameSessionSchema to validate and
            # instantiate it to a GameSessionSchema object:
            validated = GameSessionSchema(**game_session)
            logger.debug(f"game_session after validate: {validated.model_dump()}")
            # Send game_session (data transfer), convert object to JSON:
            producer.produce(
                "game-sessions",
                key=str(game_session["player_id"]),
                value=json.dumps(
                    validated.model_dump(by_alias=True), default=json_serializer
                ).encode("utf-8"),
                callback=delivery_report,
            )

        for player_event in player_events:
            logger.debug(f"player_event before validate: {player_event}")
            # Data validating:
            validated = {}
            match player_event["player_event_type"]:
                case "LEVEL_START":
                    validated = LevelStartSchema(**player_event)
                case "MOVE_MADE":
                    validated = MoveMadeSchema(**player_event)
                case "SPECIAL_CANDY_MATCHED":
                    validated = SpecialCandyMatchedSchema(**player_event)
                case "COMBO_COMBINED":
                    validated = ComboCombinedSchema(**player_event)
                case "BOOSTER_USED":
                    validated = BoosterUsedSchema(**player_event)
                case "LIVES_LOST":
                    validated = LivesLostSchema(**player_event)
                case "LIVES_RECHARGED":
                    validated = LivesRechargedSchema(**player_event)
                case "LEVEL_RESULT":
                    validated = LevelResultSchema(**player_event)
                case "SCORE_GAINED":
                    validated = ScoreGainedSchema(**player_event)
                case "STAR_GAINED":
                    validated = StarGainedSchema(**player_event)
                case "LEVEL_END":
                    validated = PlayerEventSchema(**player_event)
            logger.debug("player-event after validate: {validated.model_dump()}")
            # Send player_event, convert object to JSON:
            producer.produce(
                "player-events",
                key=str(player_event["player_id"]),
                value=json.dumps(
                    validated.model_dump(by_alias=True), default=json_serializer
                ).encode("utf-8"),
                callback=delivery_report,
            )

        for board_snapshot in board_snapshots:
            logger.debug(f"board_snapshot before validate: {board_snapshot}")
            # Data validating:
            validated = BoardSnapshotSchema(**board_snapshot)
            logger.debug(f"board_snapshot after validate: {validated.model_dump()}")
            logger.debug(f"level_type value: {validated.level_type}")
            payload = validated.model_dump(by_alias=True)
            logger.debug(
                f"Final payload to Kafka: {json.dumps(payload, indent=2, default=json_serializer)}"
            )
            # Send board_snapshot, convert object to JSON:
            producer.produce(
                "board-snapshots",
                key=str(board_snapshot["snapshot_id"]),
                value=json.dumps(payload, default=json_serializer).encode("utf-8"),
                callback=delivery_report,
            )
    except Exception as e:
        # Validation failed → Drop the data and log it:
        logger.error(f"Validation failed for level: {level}, error: {e}")
        logger.error(f"Validation failed for player: {player}, error: {e}")
        logger.error(f"Validation failed for game_session: {game_session}, error: {e}")
        logger.error(f"Validation failed for player_event: {player_event}, error: {e}")
        logger.error(
            f"Validation failed for board_snapshot: {board_snapshot}, error: {e}"
        )
    finally:
        producer.flush()


def delivery_report(err, msg):
    if err:
        logger.error(f"Message delivery failed: {err}")
    else:
        logger.info(f"Message delivered to {msg.topic()} [{msg.partition()}]")


def json_serializer(obj):
    # Convert datetime to ISO and with UTC as time zone:
    if isinstance(obj, datetime):
        return obj.replace(tzinfo=timezone.utc).isoformat()
    # Convert ObjectId to str before serialize object to json by json.dumps():
    if isinstance(obj, ObjectId):
        return str(obj)
    # Convert Enum to its value
    if isinstance(obj, Enum):
        return obj.value
    raise TypeError(f"Type {obj.__class__.__name__} not serializable")


if __name__ == "__main__":
    levels, players, game_sessions, player_events, board_snapshots = (
        data_generator_main()
    )
    produce_and_send(levels, players, game_sessions, player_events, board_snapshots)
