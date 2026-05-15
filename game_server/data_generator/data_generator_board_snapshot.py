import logging
import random
import copy
from collections import defaultdict
from dataclasses import dataclass

from config.logging_config import setup_logging
from constant import PlayerEventType, TileType

from bson import ObjectId
from pymongo import MongoClient
from data_generator_level import Level
from data_generator_game_session import GameSession
from data_generator_player_event import PlayerEvent, MoveMade
from utils import check_if_objective_is_achieved, generate_move_progress, Tile

client = MongoClient("mongodb://mongodb:mongodb@localhost:27019")
db = client["candy_crush_db"]

board_snapshot_collection = db["boardSnapshot"]

setup_logging()
logger = logging.getLogger(__name__)
# logger.setLevel(logging.INFO)


@dataclass
class BoardSnapshot:
    snapshot_id: str
    timestamp: int
    level_id: str
    level: int
    level_type: str
    move_progress: float
    game_session_id: str
    event_id: str
    move_limit: int
    objective_progress: dict[str, int]  # cumulative
    move_left: int
    tiles: list[Tile]
    if_achieved: bool


def generate_board_snapshots(
    level: Level,
    game_session: GameSession,
    player_events: list[PlayerEvent],
    initial_tiles: list[Tile],
    objective: dict[str, int],
) -> list[BoardSnapshot]:

    snapshots = []
    # Get this variable of initial board from Player_Events:
    cumulative_objective_progress_initial_board = next(
        (
            e.objective_progress
            for e in player_events
            if e.player_event_type == PlayerEventType.LEVEL_START.name
        )
    )

    # 1. Generate initial board snapshot:
    # 3 horizontal or vertical matching tiles, 4 matching tiles in a square won't exist on an initial board:
    def generate_initial_board_snapshot() -> BoardSnapshot:
        initial_snapshot = BoardSnapshot(
            snapshot_id=str(ObjectId()),
            timestamp=int(
                game_session.start_time.timestamp() * 1000
            ),  # datetime -> int
            level_id=level.level_id,
            level=level.level,
            level_type=level.level_type,
            move_progress=generate_move_progress(0, level.move_limit),
            game_session_id=game_session.game_session_id,
            event_id=next(
                (
                    e.event_id
                    for e in player_events
                    if e.player_event_type == PlayerEventType.LEVEL_START.name
                )
            ),
            move_limit=level.move_limit,
            objective_progress=next(
                (
                    e.objective_progress
                    for e in player_events
                    if e.player_event_type == PlayerEventType.LEVEL_START.name
                )
            ),
            move_left=level.move_limit,
            tiles=initial_tiles,
            if_achieved=check_if_objective_is_achieved(
                objective, cumulative_objective_progress_initial_board
            ),
        )

        return initial_snapshot

    snapshots.append(generate_initial_board_snapshot())

    logger.info(
        f"[SNAPSHOT_GENERATION] event_id of initial snapshot={snapshots[0].event_id}"
    )

    def generate_board_snapshots_after_each_move(
        level: Level, game_session: GameSession
    ) -> list[BoardSnapshot]:

        snapshots_after_each_move = []

        # Deep copy initial tiles for preparation of updating tiles afterward:
        tiles_before = copy.deepcopy(initial_tiles)

        # Generate move_left before any move:
        move_left = level.move_limit

        # Get this variable after player_events of each game_session is generated completely:
        total_moves_made = next(
            (
                e.move_made
                for e in player_events
                if e.player_event_type == PlayerEventType.LEVEL_END.name
            )
        )

        for move_made in range(1, total_moves_made + 1):
            # Get candy drop for each move:
            candy_drop_after_each_move = next(
                (
                    e.candy_drop
                    for e in player_events
                    if isinstance(e, MoveMade)
                    and e.player_event_type == PlayerEventType.MOVE_MADE.name
                    and e.move_made == move_made
                )
            )
            assert candy_drop_after_each_move is not None, (
                f"MoveMade for move {move_made} not generated yet"
            )
            logger.info(
                f"[SNAPSHOT] amount of candy_drop_after_each_move={sum(candy_drop_after_each_move.values())},"
                f"move_made={move_made}"
            )

            # Generate objective_progress of each move:
            objective_progress = next(
                (
                    e.objective_progress
                    for e in player_events
                    if e.player_event_type == PlayerEventType.MOVE_MADE.name
                    and e.move_made == move_made
                )
            )
            assert objective_progress is not None, (
                f"objective_progress for {move_made} not generated yet"
            )

            # Generate cumulative_objective_progress of each move:

            cumulative_objective_progress = defaultdict(int)
            for target, amount in objective_progress.items():
                cumulative_objective_progress[target] = (
                    cumulative_objective_progress.get(target, 0) + amount
                )
            # deepcopy the dict of each move:
            cumulative_objective_progress_copy = copy.deepcopy(
                cumulative_objective_progress
            )

            # Update tiles based on candy drop after this move:
            tiles_after_each_move = update_tiles_after_each_move(
                tiles_before, candy_drop_after_each_move
            )
            move_left -= 1
            move_progress = generate_move_progress(move_made, level.move_limit)
            if_achieved = check_if_objective_is_achieved(
                level.level_objective, cumulative_objective_progress_copy
            )

            # Update tiles_before for the next iteration:
            tiles_before = tiles_after_each_move

            # Get MoveMade event from each move:
            move_made_event = next(
                (
                    e
                    for e in player_events
                    if e.player_event_type == PlayerEventType.MOVE_MADE.name
                    and e.move_made == move_made
                )
            )

            snapshot = BoardSnapshot(
                snapshot_id=str(ObjectId()),
                timestamp=move_made_event.timestamp,
                level_id=level.level_id,
                level=level.level,
                level_type=level.level_type,
                move_progress=move_progress,
                game_session_id=game_session.game_session_id,
                event_id=move_made_event.event_id if move_made_event else None,
                move_limit=level.move_limit,
                objective_progress=cumulative_objective_progress_copy,
                move_left=move_left,
                tiles=copy.deepcopy(tiles_after_each_move),
                if_achieved=if_achieved,
            )
            snapshots_after_each_move.append(snapshot)
        return snapshots_after_each_move

    snapshots_after_each_move = generate_board_snapshots_after_each_move(
        level, game_session
    )
    snapshots.extend(snapshots_after_each_move)

    return snapshots  # main function's return statement


# However, sometimes, k is bigger than the population in random.sample():
# Adjust the candy_drop so the total sum does not exceed max_amount:
def adjust_candy_drop(candy_drop: dict[str, int], max_amount: int) -> dict[str, int]:

    # Get the current candy_drop_amount_after_each_move:
    cur_candy_drop = sum(candy_drop.values())

    # Check if it exceeds max_amount:
    if cur_candy_drop <= max_amount:
        # Keep using the current candy_drop_amount_after_each_move if not:
        return candy_drop.copy()

    # Calculate the excess amount that needs to be deducted:
    excess = cur_candy_drop - max_amount
    new_candy_drop = candy_drop.copy()

    # Randomly reduce counts until the excess is gone:
    while excess > 0 and any(v > 0 for v in new_candy_drop.values()):
        # Filter for candy types that still have an amount (greater than 0):
        deducible_types = [c for c, v in new_candy_drop.items() if v > 0]

        if not deducible_types:
            break
        # Randomly choose one candy type to deduct:
        chosen_type = random.choice(deducible_types)

        # Decrease the amount and the excess by 1 respectively:
        new_candy_drop[chosen_type] -= 1
        excess -= 1

    # Clean up and return the new one:
    return {k: v for k, v in new_candy_drop.items() if v > 0}


def update_tiles_after_each_move(
    tiles_before: list[Tile], candy_drop_after_each_move: dict[str, int]
) -> list[Tile]:
    # Create a new list to save updated tiles afterward:
    tiles_after_each_move = []

    # Get the tiles that can be cleared from tiles_before,
    # only tiles of candies, ingredient and blockers can be cleared:
    tiles_can_be_cleared = [
        tile
        for tile in tiles_before
        if tile.board_element not in [TileType.BOOSTER.name, TileType.MECHANISM.name]
    ]

    # How many candies will drop, i.e. how many tiles to be cleared:
    candy_drop_amount_after_each_move = sum(candy_drop_after_each_move.values())

    get_min = 0
    # Adjust the candy_drop_amount_after_each_move and back-propagate the change:
    if candy_drop_amount_after_each_move > len(tiles_can_be_cleared):
        get_min = min(candy_drop_amount_after_each_move, len(tiles_can_be_cleared))
        logger.info(
            f"At cur move, ({candy_drop_amount_after_each_move}) candy drop exceeds the amount of tiles can be "
            f"cleared({len(tiles_can_be_cleared)}), so adjust it to {get_min}."
        )

        # Adjust the candy_drop using the helper function:
        updated_candy_drop = adjust_candy_drop(candy_drop_after_each_move, get_min)

        # Back-propagate the change to the MoveMade event (the mutable upstream data object):
        candy_drop_after_each_move = updated_candy_drop
        candy_drop_to_use = updated_candy_drop
    else:
        # Use the original dictionary if no adjustment is needed:
        candy_drop_to_use = candy_drop_after_each_move

    logger.info(
        f"No. of tiles_can_be_cleared={len(tiles_can_be_cleared)}, "
        f"candy_drop_amount_after_each_move={candy_drop_amount_after_each_move}"
    )

    # Simulate to clear as many tiles as the candy drop amount, candy will drop here, on empty tiles:
    tiles_cleared = random.sample(tiles_can_be_cleared, get_min)

    # What's the tile type of candy to drop, like "REGULAR_CANDY", "SPECIAL_CANDY":
    candy_drop_type = [k for k, v in candy_drop_to_use.items() for _ in range(v)]

    # Build a list of new Tile objects, which are the tiles with the updated tile_type for certain coordinates:
    updated_tiles = [
        Tile(row=row, col=col, board_element=board_element)
        for (row, col), board_element in zip(
            [(tile.row, tile.col) for tile in tiles_cleared], candy_drop_type
        )
    ]

    # Loop this list to map new Tile objects' coordinates to new Tile objects:
    map_coordinates_to_new_objects = {
        (tile.row, tile.col): tile for tile in updated_tiles
    }

    # Update the list:
    for tile in tiles_before:
        if (tile.row, tile.col) in map_coordinates_to_new_objects:
            # Add new Tile object in new list if its coordinate in updated_tiles:
            tiles_after_each_move.append(
                map_coordinates_to_new_objects[(tile.row, tile.col)]
            )
        else:
            # Add original Tile object otherwise:
            tiles_after_each_move.append(tile)
    return tiles_after_each_move
