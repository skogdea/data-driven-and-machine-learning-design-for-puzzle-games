import copy
import logging
import random
from bson import ObjectId
from collections import defaultdict
from dataclasses import dataclass
from itertools import combinations_with_replacement
from pymongo import MongoClient

from config.logging_config import setup_logging
from data_generator_player import Player
from data_generator_level import Level
from constant import PlayerEventType, CandyName, BoosterName, LevelType
from utils import (
    format_combo,
    get_candy_type,
    generate_target_score_to_gain_star,
    check_if_objective_is_achieved,
    generate_move_progress,
    generate_objective_progress,
    BOARD_LAYOUT_TEMPLATE,
    max_tiles_on_board,
    generate_level_result,
    generate_lives_lost,
)
from data_generator_game_session import GameSession

client = MongoClient("mongodb://mongodb:mongodb@localhost:27019")
db = client["candy_crush_db"]

player_event_collection = db["playerEvent"]

setup_logging()
logger = logging.getLogger(__name__)
# logger.setLevel(logging.INFO)


@dataclass
class PlayerEvent:
    event_id: str
    player_id: str
    game_session_id: str
    timestamp: int
    player_event_type: str
    level_id: str
    level: int
    move_progress: float
    move_made: int  # current move
    objective_progress: dict[str, int]  # cumulative


@dataclass
class LevelStart(PlayerEvent):
    candy_drop: dict[str, int]


@dataclass
class MoveMade(PlayerEvent):
    candy_drop: dict[str, int]


@dataclass
class SpecialCandyMatched(PlayerEvent):
    candy_drop: dict[str, int]
    special_candy_matched: dict[str, int]


@dataclass
class ComboCombined(PlayerEvent):
    candy_drop: dict[str, int]
    combo_combined: dict[str, int]


@dataclass
class BoosterUsed(PlayerEvent):
    candy_drop: dict[str, int]
    booster_used: dict[str, int]


@dataclass
class LivesLost(PlayerEvent):
    lives_before_start: int
    lives_lost: int


@dataclass
class LivesRecharged(PlayerEvent):
    lives_before_start: int
    lives_recharged: int


@dataclass
class LevelResult(PlayerEvent):
    level_result: str


@dataclass
class ScoreGained(PlayerEvent):
    score: int


# Sugar stars isn't considered in this project:
@dataclass
class StarGained(PlayerEvent):
    star: int


@dataclass
class LevelEnd(PlayerEvent):
    pass


def generate_player_events(
    level: Level,
    game_session: GameSession,
    player: Player,
    candy_drop_blueprint: dict[str, int],
    candy_dropped_already: dict[str, int],
    initial_candy_drop: dict[str, int],
    layout: list[list[int]],
) -> list[PlayerEvent]:
    logger.debug(
        f"[PLAYER_EVENT - ARGUMENT of generate_player_events()] "
        f"amount of candy_dropped_already={sum(candy_dropped_already.values())}, player_id={player.player_id}"
    )

    player_events = []
    total_moves_made = 0

    # Randomly selected from 5, 15 and 30 minutes in ms:
    five_minutes_ms = 300_000
    fifteen_minutes_ms = 900_000
    thirty_minutes_ms = 1_800_000
    session_duration_blueprint = random.choice(
        [five_minutes_ms, fifteen_minutes_ms, thirty_minutes_ms]
    )
    session_start_time = int(
        game_session.start_time.timestamp() * 1000
    )  # datetime -> int
    # -2000 won't make in-game and after-game timestamp precedes timestamp of start_time,
    # because the max move_limit is only 40, e.g. session_start_time + int(1/40 * 300000) - 2000:
    jitter = random.randint(-2_000, 2_000)  # +/- 2 seconds in ms

    def generate_timestamp(move_progress: float) -> int:
        return (
            session_start_time
            + int(move_progress * session_duration_blueprint)
            + jitter
        )

    move_progress = generate_move_progress(0, level.move_limit)

    # Generate objective_progress for LEVEL_START:
    objective_progress_of_level_start = {k: 0 for k in level.level_objective}

    # Player event to take a snapshot:
    player_events.append(
        LevelStart(
            event_id=str(ObjectId()),
            player_id=player.player_id,
            game_session_id=game_session.game_session_id,
            timestamp=session_start_time,  # be equal to start_time of game_session
            player_event_type=PlayerEventType.LEVEL_START.name,
            level_id=level.level_id,
            level=level.level,
            move_progress=move_progress,
            move_made=0,
            objective_progress=objective_progress_of_level_start,
            candy_drop=initial_candy_drop,
        )
    )

    # Create a list to save candy_drop_dict of each move:
    candy_drop_list = []
    # Create a list to save events_occurred list of each move if any:
    events_occurred_list = []

    # Initialize cumulative_objective_progress:
    cumulative_objective_progress = defaultdict(int)
    # Initialize cumulative_objective_progress_copy which is the deepcopy of cumulative_objective_progress of each move:
    cumulative_objective_progress_copy = defaultdict(int)

    for move_made in range(1, level.move_limit + 1):
        logger.debug(f"move_made={move_made}")
        # Generate occurred events with each move made:
        events_occurred = generate_player_events_occurred_along_with_each_move()

        # Generate objective_progress of each move:
        objective_progress = generate_objective_progress(
            level.level_objective, cumulative_objective_progress
        )

        # Generate cumulative_objective_progress of each move:

        for target, amount in objective_progress.items():
            cumulative_objective_progress[target] = (
                cumulative_objective_progress.get(target, 0) + amount
            )
        # deepcopy the dict of each move:
        cumulative_objective_progress_copy = copy.deepcopy(
            cumulative_objective_progress
        )

        if_achieved = check_if_objective_is_achieved(
            level.level_objective, cumulative_objective_progress_copy
        )
        logger.debug(
            f"🤍cumulative_objective_progress: {cumulative_objective_progress_copy}"
        )

        # Argument: candy_dropped_already is equal to initial_candy_drop:
        candy_drop_after_each_move = generate_candy_drop_after_each_move(
            level,
            events_occurred,
            move_made,
            candy_drop_blueprint,
            candy_dropped_already,
            layout,
            if_achieved,
        )

        # Save events_occurred of each move to the list:
        events_occurred_list.append(events_occurred)
        # Save candy_drop of each to the list:
        candy_drop_list.append(candy_drop_after_each_move)
        move_progress = generate_move_progress(move_made, level.move_limit)
        logger.debug(
            f"move_made={move_made}, move_progress={move_progress}, "
            f"timestamp={generate_timestamp(move_progress)}"
        )

        # Player event to take a snapshot:
        player_events.append(
            MoveMade(
                event_id=str(ObjectId()),
                player_id=player.player_id,
                game_session_id=game_session.game_session_id,
                timestamp=generate_timestamp(move_progress),
                player_event_type=PlayerEventType.MOVE_MADE.name,
                level_id=level.level_id,
                level=level.level,
                move_progress=move_progress,
                move_made=move_made,
                objective_progress=cumulative_objective_progress_copy,
                candy_drop=candy_drop_list[move_made - 1].get(
                    "candy_drop_by_candy_after_each_move", {}
                ),
            )
        )

        # SpecialCandyMatched, ComboCombined and BoosterUsed events are synchronous with
        # MoveMade event, because they are the side effect of a move:
        # Make sure that current move_made of MoveMade isn't None:
        assert isinstance(move_made, int), f"Expected int, got {move_made!r}"

        move_progress_for_special_events = generate_move_progress(
            move_made, level.move_limit
        )
        # This event would or wouldn't occur along with each move made, so check it move by move:
        if (
            PlayerEventType.SPECIAL_CANDY_MATCHED.name
            in events_occurred_list[move_made - 1]
        ):
            player_events.append(
                SpecialCandyMatched(
                    event_id=str(ObjectId()),
                    player_id=player.player_id,
                    game_session_id=game_session.game_session_id,
                    timestamp=next(
                        (
                            e.timestamp
                            for e in player_events
                            if e.player_event_type == PlayerEventType.MOVE_MADE.name
                            and e.move_made == move_made
                        ),
                        None,
                    ),
                    player_event_type=PlayerEventType.SPECIAL_CANDY_MATCHED.name,
                    level_id=level.level_id,
                    level=level.level,
                    move_progress=move_progress_for_special_events,
                    move_made=move_made,
                    objective_progress=cumulative_objective_progress_copy,
                    candy_drop=next(
                        (
                            e.candy_drop
                            for e in player_events
                            if e.player_event_type == PlayerEventType.MOVE_MADE.name
                            and e.move_made == move_made
                        ),
                        None,
                    ),
                    special_candy_matched=candy_drop_list[move_made - 1].get(
                        PlayerEventType.SPECIAL_CANDY_MATCHED, {}
                    ),
                )
            )

        # This event would or wouldn't occur along with each move made, so check it move by move:
        if PlayerEventType.COMBO_COMBINED.name in events_occurred_list[move_made - 1]:
            player_events.append(
                ComboCombined(
                    event_id=str(ObjectId()),
                    player_id=player.player_id,
                    game_session_id=game_session.game_session_id,
                    timestamp=next(
                        (
                            e.timestamp
                            for e in player_events
                            if e.player_event_type == PlayerEventType.MOVE_MADE.name
                            and e.move_made == move_made
                        ),
                        None,
                    ),
                    player_event_type=PlayerEventType.COMBO_COMBINED.name,
                    level_id=level.level_id,
                    level=level.level,
                    move_progress=move_progress_for_special_events,
                    move_made=move_made,
                    objective_progress=cumulative_objective_progress_copy,
                    candy_drop=next(
                        (
                            e.candy_drop
                            for e in player_events
                            if e.player_event_type == PlayerEventType.MOVE_MADE.name
                            and e.move_made == move_made
                        ),
                        None,
                    ),
                    combo_combined=candy_drop_list[move_made - 1].get(
                        PlayerEventType.COMBO_COMBINED, {}
                    ),
                )
            )

        # This event would or wouldn't occur along with each move made, so check it move by move:
        if PlayerEventType.BOOSTER_USED.name in events_occurred_list[move_made - 1]:
            player_events.append(
                BoosterUsed(
                    event_id=str(ObjectId()),
                    player_id=player.player_id,
                    game_session_id=game_session.game_session_id,
                    timestamp=next(
                        (
                            e.timestamp
                            for e in player_events
                            if e.player_event_type == PlayerEventType.MOVE_MADE.name
                            and e.move_made == move_made
                        ),
                        None,
                    ),
                    player_event_type=PlayerEventType.BOOSTER_USED.name,
                    level_id=level.level_id,
                    level=level.level,
                    move_progress=move_progress_for_special_events,
                    move_made=move_made,
                    objective_progress=cumulative_objective_progress_copy,
                    candy_drop=next(
                        (
                            e.candy_drop
                            for e in player_events
                            if e.player_event_type == PlayerEventType.MOVE_MADE.name
                            and e.move_made == move_made
                        ),
                        None,
                    ),
                    booster_used=candy_drop_list[move_made - 1].get(
                        PlayerEventType.BOOSTER_USED, {}
                    ),
                )
            )

        # total_moves_made is set when the session ends:
        total_moves_made = move_made
        logger.info(f"total_moves_made: {total_moves_made}, move_made: {move_made}")

        # When level_objective is achieved, stop the iteration:
        if if_achieved:
            break

    def generate_lives_before_start() -> int:
        return int(random.randint(1, 5))

    # Events below occur when the game session is over, so-called ending events:

    move_progress_when_game_end = generate_move_progress(
        total_moves_made, level.move_limit
    )
    lives_before_start = generate_lives_before_start()
    if_achieved = check_if_objective_is_achieved(
        level.level_objective, cumulative_objective_progress_copy
    )
    lives_lost = generate_lives_lost(if_achieved, total_moves_made, level.move_limit)
    player_events.append(
        LivesLost(
            event_id=str(ObjectId()),
            player_id=player.player_id,
            game_session_id=game_session.game_session_id,
            timestamp=generate_timestamp(move_progress_when_game_end),
            player_event_type=PlayerEventType.LIVES_LOST.name,
            level_id=level.level_id,
            level=level.level,
            move_progress=move_progress_when_game_end,
            move_made=total_moves_made,
            objective_progress=cumulative_objective_progress_copy,
            lives_before_start=lives_before_start,
            lives_lost=lives_lost,
        )
    )

    def generate_lives_recharged(lives_before_start: int, session_duration: int) -> int:
        thirty_minutes_ms = 1800000
        if lives_before_start < 5 and session_duration >= thirty_minutes_ms:
            return 1
        else:
            return 0

    session_duration = 0
    start_time = next(
        (
            e.timestamp
            for e in player_events
            if e.player_event_type == PlayerEventType.LEVEL_START.name
        ),
        None,
    )
    end_time = next(
        (
            e.timestamp
            for e in player_events
            if e.player_event_type == PlayerEventType.LEVEL_END.name
        ),
        None,
    )
    if start_time and end_time:
        session_duration = end_time - start_time
    player_events.append(
        LivesRecharged(
            event_id=str(ObjectId()),
            player_id=player.player_id,
            game_session_id=game_session.game_session_id,
            timestamp=generate_timestamp(move_progress_when_game_end),
            player_event_type=PlayerEventType.LIVES_RECHARGED.name,
            level_id=level.level_id,
            level=level.level,
            move_progress=move_progress_when_game_end,
            move_made=total_moves_made,
            objective_progress=cumulative_objective_progress_copy,
            lives_before_start=lives_before_start,
            lives_recharged=generate_lives_recharged(
                lives_before_start, session_duration
            ),
        )
    )

    # Here not consider initial candy drop:
    # Argument - candy_drop_list comes from the list composed by results returned by
    # generate_candy_drop_after_each_move():
    def generate_score(candy_drop_list: list) -> int:
        logger.debug(f"len of candy_drop_list={len(candy_drop_list)}")
        # Get the total candy drop amount in this session:
        candy_drop_amount_in_curr_game_session = 0
        for item in candy_drop_list:
            val = item.get("candy_drop_by_candy_after_each_move", {})
            candy_drop_amount_in_curr_game_session += sum(val.values())
        logger.debug(
            f"candy_drop_amount_in_curr_game_session={candy_drop_amount_in_curr_game_session}"
        )

        # The two constants used is just to make the result close to TargetScoreToGainStar:
        score = round(candy_drop_amount_in_curr_game_session**1.5 * 50)
        logger.debug(f"score={score}")
        return score

    def calculate_star(level: Level, score: int) -> int:
        target_score_to_gain_star = generate_target_score_to_gain_star(level.level)
        if score is not None:
            if score < target_score_to_gain_star[0]:
                return 0
            elif score < target_score_to_gain_star[1]:
                return 1
            elif score < target_score_to_gain_star[2]:
                return 2
            else:
                return 3

    lives_lost = next(
        (
            e.lives_lost
            for e in player_events
            if e.player_event_type == PlayerEventType.LIVES_LOST.name
        ),
        None,
    )
    player_events.append(
        LevelResult(
            event_id=str(ObjectId()),
            player_id=player.player_id,
            game_session_id=game_session.game_session_id,
            timestamp=generate_timestamp(move_progress_when_game_end),
            player_event_type=PlayerEventType.LEVEL_RESULT.name,
            level_id=level.level_id,
            level=level.level,
            move_progress=move_progress_when_game_end,
            move_made=total_moves_made,
            objective_progress=cumulative_objective_progress_copy,
            level_result=generate_level_result(lives_lost),
        )
    )

    player_events.append(
        ScoreGained(
            event_id=str(ObjectId()),
            player_id=player.player_id,
            game_session_id=game_session.game_session_id,
            timestamp=generate_timestamp(move_progress_when_game_end),
            player_event_type=PlayerEventType.SCORE_GAINED.name,
            level_id=level.level_id,
            level=level.level,
            move_progress=move_progress_when_game_end,
            move_made=total_moves_made,
            objective_progress=cumulative_objective_progress_copy,
            score=generate_score(candy_drop_list),
        )
    )

    # Argument to calculate star:
    score = next(
        (
            e.score
            for e in player_events
            if e.player_event_type == PlayerEventType.SCORE_GAINED.name
        ),
        None,
    )
    logger.debug(f"score={score}")
    # Sugar stars isn't considered in this project:
    player_events.append(
        StarGained(
            event_id=str(ObjectId()),
            player_id=player.player_id,
            game_session_id=game_session.game_session_id,
            timestamp=generate_timestamp(move_progress_when_game_end),
            player_event_type=PlayerEventType.STAR_GAINED.name,
            level_id=level.level_id,
            level=level.level,
            move_progress=move_progress_when_game_end,
            move_made=total_moves_made,
            objective_progress=cumulative_objective_progress_copy,
            star=calculate_star(level, score),
        )
    )

    player_events.append(
        LevelEnd(
            event_id=str(ObjectId()),
            player_id=player.player_id,
            game_session_id=game_session.game_session_id,
            timestamp=generate_timestamp(move_progress_when_game_end),
            player_event_type=PlayerEventType.LEVEL_END.name,
            level_id=level.level_id,
            level=level.level,
            move_progress=move_progress_when_game_end,
            objective_progress=cumulative_objective_progress_copy,
            move_made=total_moves_made,
        )
    )
    level_start_event = next(
        (
            e
            for e in player_events
            if e.player_event_type == PlayerEventType.LEVEL_START.name
        ),
        None,
    )
    level_end_event = next(
        (
            e
            for e in player_events
            if e.player_event_type == PlayerEventType.LEVEL_END.name
        ),
        None,
    )
    if level_end_event.timestamp - level_start_event.timestamp <= 0:
        logger.info(
            f"duration: {level_end_event.timestamp - level_start_event.timestamp}, "
            f"level: {level_start_event.level}"
        )
    else:
        logger.info("timestamp of LevelEnd > timestamp of LevelStart")

    return player_events  # main function's return statement


# Player events, like SpecialCandyMatched, ComboCombined, BoosterUsed would occur along with each move:
# These events change the board more effectively than a simple move:
def generate_player_events_occurred_along_with_each_move() -> list[str]:
    events_occurred = []

    # Determine which events occurred along with the current move:

    # Simulate 40% chance that SpecialCandyMatched would occur:
    if random.random() < 0.4:
        events_occurred.append(PlayerEventType.SPECIAL_CANDY_MATCHED.name)
    # Simulate 30% chance that ComboCombined would occur:
    if random.random() < 0.3:
        events_occurred.append(PlayerEventType.COMBO_COMBINED.name)
    # Simulate 20% chance that BoosterUsed would occur:
    if random.random() < 0.2:
        events_occurred.append(PlayerEventType.BOOSTER_USED.name)
    return events_occurred


# tiles_to_affect is estimated considering the 3 types of board layout and effects produced by a simple match
# or a special one:
def generate_candy_drop_after_each_move(
    level: Level,
    events_occurred: list[str],
    move_made: int,
    candy_drop_blueprint: dict[str, int],
    candy_dropped_already: dict[str, int],
    layout: list[list[int]],
    if_achieved: bool,
):
    logger.debug(
        f"[PLAYER_EVENT - ARGUMENT of generate_candy_drop_after_each_move()"
        f"amount of candy_dropped_already={sum(candy_dropped_already.values())}, "
        f"which should be initial_candy_drop or initial_candy_drop + candy drop for each move made"
    )

    # Simulate a simple match occur:
    tiles_to_affect = random.randint(3, 6)
    logger.debug(f"[A simple match] tiles_to_affect={tiles_to_affect}")

    if PlayerEventType.SPECIAL_CANDY_MATCHED.name in events_occurred:
        # Number of candies, ingredients and blockers to be removed/diminished after event triggered:
        if layout == BOARD_LAYOUT_TEMPLATE[(9, 9)]:  # 9 rows, 9 cols, 81 tiles
            tiles_to_affect += random.randint(3, 9)
        elif layout == BOARD_LAYOUT_TEMPLATE[(8, 6)]:  # 8 rows, 6 cols, 48 tiles
            tiles_to_affect += random.randint(3, 8)
        else:  # crab shaped: 7 rows, 9 cols, 59 tiles with 1 missing tile at each of the four vertices
            tiles_to_affect += random.randint(3, 9)
    if PlayerEventType.COMBO_COMBINED.name in events_occurred:
        # Number of candies, ingredients and blockers to be removed/diminished after event triggered:
        if layout == BOARD_LAYOUT_TEMPLATE[(9, 9)]:
            tiles_to_affect += random.randint(3, 18)
        elif layout == BOARD_LAYOUT_TEMPLATE[(8, 6)]:
            tiles_to_affect += random.randint(3, 14)
        else:  # crab shaped: 59 tiles
            tiles_to_affect += random.randint(3, 16)

    if PlayerEventType.BOOSTER_USED.name in events_occurred:
        # Some boosters only exist in a certain type of level:
        # Remove candies based on boosters' types to simulate different booster effects:
        booster_patterns = booster_patterns_for_different_layout(layout, level)

        # Number of candies, ingredients and blockers to be removed/diminished by randomly selecting a booster:
        tiles_to_affect += random.choice(list(booster_patterns.values()))

    logger.debug(f"[+=Total] tiles_to_affect={tiles_to_affect}")

    # Get the max_tiles on the board, and it is one of the limits to drop candy:
    within_max_tiles = max_tiles_on_board(layout)
    logger.debug(f"[max_tiles_on_board(layout)] within_max_tiles={within_max_tiles}")

    # Candy drop after each move comes from candy drop blueprint:
    result = choose_candy_drop_from_blueprint(
        candy_drop_blueprint, candy_dropped_already, tiles_to_affect, within_max_tiles
    )
    # candy drop by candy like candy drop of JELLY_BEAN, or of STRIPED_CANDY etc.:
    candy_drop_by_candy_after_each_move = result[0]

    logger.debug(
        f"[1st call] within_max_tiles={within_max_tiles}, "
        f"amount of candy_dropped_already={sum(candy_dropped_already.values())} "
        f"should be initial_candy_drop amount + tiles_to_affect"
    )

    # Cascade occurs when the player triggers a chain reaction with one move, it can occur in the middle of
    # a game session, or when the player achieves level objectives at move limit (this last move may trigger
    # one cascade), or the player achieves level objectives before reaching the move limit (system will finish up
    # the move left, during which may trigger one, usually more cascades):
    def simulate_cascade(
        level: Level,
        move_made: int,
        candy_drop_blueprint: dict[str, int],
        candy_dropped_already: dict[str, int],
        if_achieved: bool,
        within_max_tiles: int,
    ) -> dict[str, int]:

        logger.debug(
            f"[ARGUMENT of simulate_cascade()] within_max_tiles={within_max_tiles}, "
            f"amount of candy_dropped_already={sum(candy_dropped_already.values())} "
            f"should deduct initial_candy_drop amount and amount dropped"
        )

        candy_drop_from_cascade = defaultdict(int)
        # Simulate how significant the cascade is with one move:
        tiles_to_affect_for_cascade = random.randint(9, 30)

        # The variable is move_left at each move until total_moves_made:
        move_left = level.move_limit - move_made

        # Scenario 1: simulate in the middle of a game session:
        if not if_achieved and move_left > 0:
            # 10% chance to trigger a cascade:
            if random.random() < 0.1:
                cascade_drop = choose_candy_drop_from_blueprint(
                    candy_drop_blueprint,
                    candy_dropped_already,
                    tiles_to_affect_for_cascade,
                    within_max_tiles,
                )[0]

                logger.debug(
                    f"[CASCADE 1: simulate_cascade()] within_max_tiles={within_max_tiles}"
                )

                for name, value in cascade_drop.items():
                    candy_drop_from_cascade[name] += value

        # Simulate the player wins the level:
        if if_achieved:
            # Scenario 2: simulate level objectives achieved at move limit:
            if move_left == 0:
                # 20% chance to trigger a cascade:
                if random.random() < 0.2:
                    cascade_drop = choose_candy_drop_from_blueprint(
                        candy_drop_blueprint,
                        candy_dropped_already,
                        tiles_to_affect_for_cascade,
                        within_max_tiles,
                    )[0]

                    logger.debug(
                        f"[CASCADE 2: simulate_cascade()] within_max_tiles={within_max_tiles}"
                    )

                    for name, value in cascade_drop.items():
                        candy_drop_from_cascade[name] += value
            # Scenario 3: simulate level objectives achieved before reaching move limit:
            elif move_left > 0:
                for _ in range(move_left + 1):
                    cascade_drop = choose_candy_drop_from_blueprint(
                        candy_drop_blueprint,
                        candy_dropped_already,
                        tiles_to_affect_for_cascade,
                        within_max_tiles,
                    )[0]

                    logger.debug(
                        f"[CASCADE 3: simulate_cascade()] within_max_tiles={within_max_tiles}"
                    )

                    for name, value in cascade_drop.items():
                        candy_drop_from_cascade[name] += value
        return candy_drop_from_cascade

    # Back to generate_candy_drop_after_each_move():

    # Get the latest within_max_tiles after checking if SpecialCandyMatched, ComboCombined, BoosterUsed events occurred:
    within_max_tiles = result[1]
    logger.debug(
        f"[LATEST from choose_candy_drop_from_blueprint()[1]] within_max_tiles={within_max_tiles}"
    )

    # Simulate to trigger cascades:
    candy_drop_from_cascades = simulate_cascade(
        level,
        move_made,
        candy_drop_blueprint,
        candy_dropped_already,
        if_achieved,
        within_max_tiles,
    )

    # If there's cascades occurred:
    if candy_drop_from_cascades:
        logger.debug(
            f"[if there's cascades occurred in generate_candy_drop_after_each_move()] "
            f"within_max_tiles={within_max_tiles}, "
            f"amount of candy_dropped_already={sum(candy_dropped_already.values())} "
            f"should deduct initial_candy_drop amount and amount dropped"
        )

        # Add cascades to candy drop:
        for k, v in candy_drop_from_cascades.items():
            candy_drop_by_candy_after_each_move[k] = (
                candy_drop_by_candy_after_each_move.get(k, 0) + v
            )

        logger.debug(
            f"amount of candy_drop_from_cascade={sum(candy_drop_from_cascades.values())}"
        )

    # Get how many candies dropped, in other words, how many tiles having been cleared, so the amount of the event
    # related candies coming from it:
    candy_drop_by_candy_amount_after_each_move = sum(
        candy_drop_by_candy_after_each_move.values()
    )

    logger.debug(
        f"candy_drop_by_candy_amount_after_each_move={candy_drop_by_candy_amount_after_each_move}"
    )

    # For player event construction, dict of the event to present types and amount is necessary:
    # Generate dict for SpecialCandyMatched event construction:
    # Get the special candy pool:
    special_candy_pool = [s.name for s in CandyName if "SPECIAL" in s.name]
    # Max. 5 special candies matched if SpecialCandyMatched occurred at the current move:
    special_candies_amount = min(candy_drop_by_candy_amount_after_each_move, 5)

    if special_candies_amount <= 0:
        special_candy_matched_dict = {}
    else:
        # Randomly select 3 different special candies:
        chosen = random.sample(special_candy_pool, 3)
        remaining = special_candies_amount
        special_candy_matched_dict = {}
        for s in chosen[:-1]:
            v = random.randint(0, remaining)
            special_candy_matched_dict[s] = v
            remaining -= v
        # Give remaining to the last one so that all special_candies_amount is distributed:
        special_candy_matched_dict[chosen[-1]] = remaining
        logger.debug(f"special_candy_matched_dict={special_candy_matched_dict}")
        # Update this data for 2 events below in case they occurred too:
        candy_drop_by_candy_amount_after_each_move -= special_candies_amount

    # Generate dict for BoosterUsed event construction:
    # Only 1 booster being used if BoosterUsed occurred at the current move:
    booster_amount = 1
    # Randomly select one booster and mapping to the amount:
    booster_used_dict = {random.choice([b.name for b in BoosterName]): booster_amount}
    logger.debug(f"booster_used_dict={booster_used_dict}")
    # Update this data for ComboCombined event in case it occurred too:
    candy_drop_by_candy_amount_after_each_move -= booster_amount

    # Generate dict for ComboCombined event construction:
    combo_combined_dict = defaultdict(int)
    special_candy = [
        candy
        for candy in list(CandyName)
        if get_candy_type(candy) == "SPECIAL" and "LUCKY" not in candy.name
    ]
    # Max. 3 combos, which amounts to 6 special candies, if ComboCombined occurred at the current move:
    combo_amount = min(candy_drop_by_candy_amount_after_each_move, 3)
    combo_pairs = random.choices(
        list(combinations_with_replacement(special_candy, 2)), k=combo_amount
    )
    for candy1, candy2 in combo_pairs:
        combo_str = format_combo(candy1, candy2)
        combo_combined_dict[combo_str] += 1
    logger.debug(f"combo_combined_dict={combo_combined_dict}")

    return {
        "candy_drop_by_candy_after_each_move": candy_drop_by_candy_after_each_move,
        PlayerEventType.SPECIAL_CANDY_MATCHED: special_candy_matched_dict,
        PlayerEventType.COMBO_COMBINED: combo_combined_dict,
        PlayerEventType.BOOSTER_USED: booster_used_dict,
    }


def booster_patterns_for_different_layout(
    layout: list[list[int]], level: Level
) -> dict[str, int]:
    if layout == BOARD_LAYOUT_TEMPLATE[(9, 9)]:
        booster_patterns = {
            BoosterName.BOOSTER_LOLLIPOP_HAMMER.name: random.randint(1, 9),
            BoosterName.BOOSTER_JELLY_FISH.name: 4,
            BoosterName.BOOSTER_COLOR_BOMB.name: random.randint(3, 17),
            BoosterName.BOOSTER_COCONUT_WHEEL.name: (
                random.randint(3, 9)
                if level.level_type == LevelType.INGREDIENTS.name
                else 0
            ),
            BoosterName.BOOSTER_FREE_SWITCH.name: random.randint(3, 9),
            BoosterName.BOOSTER_SWEET_TEETH.name: random.randint(3, 9),
            BoosterName.BOOSTER_LUCKY_CANDY.name: (
                random.randint(0, 9)
                if level.level_type == LevelType.CANDY_ORDER.name
                else 0
            ),
            BoosterName.BOOSTER_UFO.name: random.randint(1, 9),
            BoosterName.BOOSTER_STRIPED_BRUSH.name: random.randint(0, 9),
            BoosterName.BOOSTER_STRIPED_CANDY.name: random.randint(0, 9),
            # Simulate to clear all candies on the board:
            BoosterName.BOOSTER_PARTY_POPPER_BOOSTER.name: random.randint(0, 50),
        }
    elif layout == BOARD_LAYOUT_TEMPLATE[(8, 6)]:
        booster_patterns = {
            BoosterName.BOOSTER_LOLLIPOP_HAMMER.name: random.randint(1, 8),
            BoosterName.BOOSTER_JELLY_FISH.name: 4,
            BoosterName.BOOSTER_COLOR_BOMB.name: random.randint(3, 13),
            BoosterName.BOOSTER_COCONUT_WHEEL.name: (
                random.randint(3, 8)
                if level.level_type == LevelType.INGREDIENTS.name
                else 0
            ),
            BoosterName.BOOSTER_FREE_SWITCH.name: random.randint(3, 8),
            BoosterName.BOOSTER_SWEET_TEETH.name: random.randint(3, 8),
            BoosterName.BOOSTER_LUCKY_CANDY.name: (
                random.randint(0, 8)
                if level.level_type == LevelType.CANDY_ORDER.name
                else 0
            ),
            BoosterName.BOOSTER_UFO.name: random.randint(1, 8),
            BoosterName.BOOSTER_STRIPED_BRUSH.name: random.randint(0, 8),
            BoosterName.BOOSTER_STRIPED_CANDY.name: random.randint(0, 8),
            # Simulate to clear all candies on the board:
            BoosterName.BOOSTER_PARTY_POPPER_BOOSTER.name: random.randint(0, 25),
        }
    else:
        booster_patterns = {
            BoosterName.BOOSTER_LOLLIPOP_HAMMER.name: random.randint(1, 9),
            BoosterName.BOOSTER_JELLY_FISH.name: 4,
            BoosterName.BOOSTER_COLOR_BOMB.name: random.randint(3, 15),
            BoosterName.BOOSTER_COCONUT_WHEEL.name: (
                random.randint(3, 9)
                if level.level_type == LevelType.INGREDIENTS.name
                else 0
            ),
            BoosterName.BOOSTER_FREE_SWITCH.name: random.randint(3, 9),
            BoosterName.BOOSTER_SWEET_TEETH.name: random.randint(3, 9),
            BoosterName.BOOSTER_LUCKY_CANDY.name: (
                random.randint(0, 9)
                if level.level_type == LevelType.CANDY_ORDER.name
                else 0
            ),
            BoosterName.BOOSTER_UFO.name: random.randint(1, 9),
            BoosterName.BOOSTER_STRIPED_BRUSH.name: random.randint(0, 9),
            BoosterName.BOOSTER_STRIPED_CANDY.name: random.randint(0, 9),
            # Simulate to clear all candies on the board:
            BoosterName.BOOSTER_PARTY_POPPER_BOOSTER.name: random.randint(0, 30),
        }
    return booster_patterns


# Choose candy drop from the blueprint, including candy, booster, ingredient, blocker and mechanism, to guarantee
# the actual candy drop does not exceed the candy drop blueprint of each level :
def choose_candy_drop_from_blueprint(
    candy_drop_blueprint: dict[str, int],
    candy_dropped_already: dict[str, int],
    tiles_to_affect: int,
    within_max_tiles: int,
) -> tuple:
    logger.debug(
        f"[ARGUMENT: choose_candy_drop_from_blueprint()] "
        f"amount of candy_drop_blueprint={sum(candy_drop_blueprint.values())}, "
        f"amount of candy_dropped_already={sum(candy_dropped_already.values())}, "
        f"tiles_to_affect={tiles_to_affect}"
    )

    candy_drop = defaultdict(int)

    # Get the candy drop remaining:
    remaining = {
        name: candy_drop_blueprint.get(name, 0) - candy_dropped_already.get(name, 0)
        for name in candy_drop_blueprint
    }
    logger.debug(f"amount of remaining={sum(remaining.values())}")

    # Make sure that candy drop after each move won't exceed the max tiles on the board:
    # Not considering tiles can't be cleared for the time being, like booster, mechanism:
    limit_for_each_move = min(tiles_to_affect, within_max_tiles)

    # A temporary variable (for the loop) of max. amount of candy drop for this move, in other words,
    # max. amount of candy drop each time choose_candy_drop_from_blueprint() is called:
    remaining_quota = limit_for_each_move

    logger.debug(
        f"[choose_candy_drop_from_blueprint()] limit_for_each_move={limit_for_each_move}, "
        f"remaining_quota={remaining_quota}"
    )

    # Filter out candies without amount, candy drop only comes out of candies having amount:
    remaining_more_than_zero = {k: v for k, v in remaining.items() if v > 0}

    # There will be candy drop as long as the two conditions met:
    while remaining_quota > 0 and remaining_more_than_zero:
        # Randomly select a candy according to the amount left as their weights:
        random_name = random.choices(
            list(remaining_more_than_zero.keys()),
            weights=[remaining_more_than_zero[k] for k in remaining_more_than_zero],
            k=1,
        )[0]

        logger.debug(
            f"[while LOOP - choose_candy_drop_from_blueprint()] random_name={random_name}"
        )

        # Get its value:
        value_of_random_name = remaining_more_than_zero[random_name]

        logger.debug(f"value_of_random_name={value_of_random_name}")

        # Drop one each time it's chosen:
        candy_drop[random_name] += 1
        remaining_quota -= 1

        logger.debug(
            f"candy_drop[random_name]={candy_drop[random_name]}, UPDATED remaining_quota={remaining_quota}"
        )

        # Update the amount left of the candy selected:
        remaining_more_than_zero[random_name] -= 1

        logger.debug(
            f"remaining_more_than_zero[random_name]={remaining_more_than_zero[random_name]}"
        )

        # Delete the candy from the dict if it has no more amount:
        if remaining_more_than_zero[random_name] <= 0:
            del remaining_more_than_zero[random_name]

    # Deduct the total candy drop consumed when this time choose_candy_drop_from_blueprint() is called:
    within_max_tiles -= limit_for_each_move

    # Update candy dropped already:
    for name in candy_drop:
        candy_dropped_already[name] = candy_dropped_already.get(
            name, 0
        ) + candy_drop.get(name, 0)

    logger.debug(
        f"[END: choose_candy_drop_from_blueprint()] "
        f"amount of candy_drop_blueprint={sum(candy_drop_blueprint.values())}, "
        f"amount of candy_dropped_already={sum(candy_dropped_already.values())}, "
        f"tiles_to_affect={tiles_to_affect}"
    )

    return candy_drop, within_max_tiles
