import logging
import random
from collections import defaultdict
from dataclasses import dataclass

from config.logging_config import setup_logging
from constant import CandyName, TargetScoreToGainStar, TileType, CandyColor, Result

setup_logging()
logger = logging.getLogger(__name__)
logger.setLevel(logging.INFO)


@dataclass
class Tile:
    row: int
    col: int
    board_element: str  # which is like "CANDY_REGULAR_JELLY_BEAN", "STRIPED_CANDY", "BLOCKER_JELLY", ...


# tile is 0 means empty tile, tile is 1 otherwise:
# For crab shaped board: 7 rows and 9 cols with max.index (6, 8):
BOARD_LAYOUT_TEMPLATE = {
    # 9 rows, 9 cols, 81 tiles:
    (9, 9): [[1] * 9 for _ in range(9)],
    # 8 rows, 6 cols, 48 tiles:
    (8, 6): [[0 if (x == 8 and 8 > y > 5) else 1 for x in range(8)] for y in range(6)],
    # 7 rows, 9 cols, 59 tiles with 1 missing tile at each of the four vertices:
    ("crab shaped",): [
        [0 if (x == 0 or x == 6) and (y == 0 or y == 8) else 1 for x in range(7)]
        for y in range(9)
    ],
}


def format_combo(c1: CandyName, c2: CandyName) -> str:
    return " + ".join(sorted([c1.name, c2.name]))


def split_combo(combo: str) -> list[str]:
    return combo.split(" + ")


def get_candy_type(candy: CandyName) -> str:
    if "SPECIAL" in candy.name:
        return TileType.SPECIAL.name
    elif "REGULAR" in candy.name:
        return TileType.REGULAR.name
    else:
        return "UNKNOWN"


# Generate layout of the board based on the level:
# (9, 9): 81 tiles, (8, 6): 48 tiles, crab shaped: 59 tiles:
def generate_layout(level: int) -> list[list[int]]:
    if level <= 20:
        layout = BOARD_LAYOUT_TEMPLATE[random.choice([(9, 9), (8, 6)])]
    elif 20 < level <= 30:
        layout = BOARD_LAYOUT_TEMPLATE[random.choice([(9, 9), ("crab shaped",)])]
    elif 30 < level <= 50:
        layout = BOARD_LAYOUT_TEMPLATE[random.choice([(8, 6), ("crab shaped",)])]
    else:
        layout = BOARD_LAYOUT_TEMPLATE[
            random.choice([(9, 9), (8, 6), ("crab shaped",)])
        ]
    return layout


# This function with parameter {level: level_id}, returns a level_id:
def choose_one_level_id(levels_map_to_level_ids: dict) -> str:
    # A list of all levels:
    all_levels = [v for k, v in levels_map_to_level_ids.items() if k in range(1, 101)]
    return random.choice(all_levels)


# This function with parameter {player: player_id}, returns a player_id:
def choose_one_player_id(players_map_to_player_ids: dict) -> str:
    # A list of all players:
    all_players = [
        v for k, v in players_map_to_player_ids.items() if k in range(1, 101)
    ]
    return random.choice(all_players)


# Generate max. number of tiles (0 / 1) on board depending on its layout, which is a rule for candy drop:
def max_tiles_on_board(layout) -> int:
    if layout == BOARD_LAYOUT_TEMPLATE[(9, 9)]:
        return 81
    elif layout == BOARD_LAYOUT_TEMPLATE[(8, 6)]:
        return 48
    else:
        return 59


# Which is the threshold to get 1, 2, 3 stars:
def generate_target_score_to_gain_star(level: int) -> list[int]:
    if level <= 50:
        return TargetScoreToGainStar.LEVEL_1_50.value
    else:
        return TargetScoreToGainStar.LEVEL_AFTER_50.value


# Generate actual progress after each move, and it won't be greater than 1.0:
def generate_move_progress(move_made: int, move_limit: int) -> float:
    if move_made != 0:
        return min(move_made / move_limit, 1.0)
    else:  # LevelStart
        return 0.0


# Simulate the gameplay progress against the level objective:
def generate_objective_progress(
    level_objective: dict[str, int], cumulative_objective_progress: dict[str, int]
) -> dict[str, int]:
    objective_progress = {}
    level_objective_left = {
        target: amount - cumulative_objective_progress.get(target, 0)
        for target, amount in level_objective.items()
    }
    logger.debug(f"level_objective_left: {level_objective_left}")

    # if any left:
    if any(v > 0 for v in level_objective_left.values()):
        # Simulate progress at each move:
        for target, amount in level_objective_left.items():
            if amount <= 0:
                continue
            # Limit objective_progress to roughly 10% of level_objective_left per move for each target :
            max_per_move = random.choice(
                [max(1, int(amount * 0.1)), max(2, int(amount * 0.1))]
            )
            objective_progress[target] = random.randint(0, min(amount, max_per_move))
            logger.debug(
                f"objective_progress[target]: {objective_progress[target]}, target: {target}"
            )
    return objective_progress


# Compare objective progress against level objective:
def check_if_objective_is_achieved(
    level_objective: dict[str, int], cumulative_objective_progress: dict[str, int]
) -> bool:
    return all(
        cumulative_objective_progress.get(target, 0) >= amount
        for target, amount in level_objective.items()
    )


# If lives_lost != 0, LOSE:
def generate_level_result(lives_lost: int) -> str:
    if lives_lost == 0:
        return Result.WIN.name
    return Result.LOSE.name


# max lost 1 life/heart in one game session, because lose a life means LOSE the game:
def generate_lives_lost(
    if_achieved: bool, total_moves_made: int, move_limit: int
) -> int:
    if not if_achieved and total_moves_made == move_limit:
        return 1
    else:
        return 0


# Generate candy drop at Level Start, which represents the initial board and includes all the elements on the board,
# like candy, booster, ingredient, blocker and mechanism depending on level type:
def generate_initial_candy_drop(
    candy_drop_blueprint_candy: dict[str, int],
    layout: list[list[int]],
    candy_drop_blueprint: dict[str, int],
    candy_dropped_already: dict[str, int],
):

    # Create a list of all tiles (objects) on the initial board:
    initial_tiles = []

    # Limit max. number of tiles on board depending on the layout:
    max_tiles = max_tiles_on_board(layout)
    tiles_count = 0

    rows = len(layout)
    cols = len(layout[0])

    # Randomly choose one tile having remaining amount out of candy drop blueprint:
    def choose_tile_from_blueprint() -> str | None:

        # candy_dropped_already is an argument of choose_tile_from_blueprint()'s outer function, in order to update it,
        # it has to be nonlocal:
        nonlocal candy_dropped_already

        # Get the candy drop remaining:
        remaining = {
            name: candy_drop_blueprint.get(name, 0) - candy_dropped_already.get(name, 0)
            for name in candy_drop_blueprint
        }

        # Filter to get the candy drop having remaining amount:
        available = [k for k, v in remaining.items() if v > 0]
        if not available:
            return None

        # Choose one from above list:
        chosen_tile = random.choice(available)

        # Update candy dropped already after choosing each tile and pass it back to its outer function, and then as one
        # of the arguments of generate_initial_candy_drop(), it will be the updated one when the iteration is exhausted:
        candy_dropped_already[chosen_tile] = (
            candy_dropped_already.get(chosen_tile, 0) + 1
        )
        return chosen_tile

    # Initialize the dict of initial candy drop:
    initial_candy_drop = defaultdict(int)

    # Save what is it in each tile in a 2D list and initialize it to None:
    tile_matrix: list[list[str | None]] = [
        [None for _ in range(cols)] for _ in range(rows)
    ]

    # Loop tiles on the board one by one:
    for r in range(rows):
        for c in range(cols):
            # If not an empty tile and total number of tiles is not more than its max.:
            if layout[r][c] == 1 and tiles_count < max_tiles:
                # Build a list which contains keys of the candy drop blueprint by candy:
                possible_tiles = list(candy_drop_blueprint_candy.keys())

                # The constraint that no 3 or 4 matching tiles is only for regular and special candy:
                if tile_matrix[r][c] in [TileType.REGULAR.name, TileType.SPECIAL.name]:
                    # Avoid generating 3 horizontal matching tiles:
                    if c >= 2 and tile_matrix[r][c - 1] == tile_matrix[r][c - 2]:
                        val = tile_matrix[r][c - 1]
                        if val is not None and val in possible_tiles:
                            possible_tiles.remove(val)

                    # Avoid generating 3 vertical matching tiles:
                    if r >= 2 and tile_matrix[r - 1][c] == tile_matrix[r - 2][c]:
                        val = tile_matrix[r - 1][c]
                        if val is not None and val in possible_tiles:
                            possible_tiles.remove(val)

                    # Avoid generating 4 matching tiles in a square:
                    if (
                        r > 0
                        and c > 0
                        and tile_matrix[r - 1][c]
                        == tile_matrix[r - 1][c - 1]
                        == tile_matrix[r][c - 1]
                    ):
                        val = tile_matrix[r - 1][c]
                        if val is not None and val in possible_tiles:
                            possible_tiles.remove(val)

                # Choose one tile from candy drop blueprint:
                tile_chosen_from_blueprint = choose_tile_from_blueprint()
                # Skip if no more remaining:
                if tile_chosen_from_blueprint is None:
                    continue

                # Fill the tile at the current position:
                tile_matrix[r][c] = tile_chosen_from_blueprint

                # Add this tile to the list:
                initial_tiles.append(
                    Tile(row=r, col=c, board_element=tile_matrix[r][c])
                )

                # Update the count so that max. number of tiles on board of the layout won't be exceeded:
                tiles_count += 1

                initial_candy_drop[tile_matrix[r][c]] += 1

    return {"initial_candy_drop": initial_candy_drop, "initial_tiles": initial_tiles}


# For level objective of regular candy, to convert CandyColor to CandyName so that the amount of the relevant candy can
# be deducted from candy drop blueprint:
def map_candy_color_to_regular_candy(candy_color: str):
    match candy_color:
        case CandyColor.RED.name:
            return CandyName.CANDY_REGULAR_JELLY_BEAN
        case CandyColor.ORANGE.name:
            return CandyName.CANDY_REGULAR_LOZENGE
        case CandyColor.YELLOW.name:
            return CandyName.CANDY_REGULAR_LEMON_DROP
        case CandyColor.GREEN.name:
            return CandyName.CANDY_REGULAR_GUM_SQUARE
        case CandyColor.BLUE.name:
            return CandyName.CANDY_REGULAR_LOLLIPOP_HEAD
        case CandyColor.PURPLE.name:
            return CandyName.CANDY_REGULAR_LOLLIPOP_HEAD
        case _:
            return None
