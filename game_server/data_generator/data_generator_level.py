import logging
import random
from collections import defaultdict
from dataclasses import dataclass
from itertools import combinations_with_replacement

from bson import ObjectId
from pymongo import MongoClient

from config.logging_config import setup_logging
from constant import (
    LevelType,
    CandyName,
    BoosterName,
    IngredientName,
    BlockerName,
    MechanismName,
    TileType,
    CandyColor,
)
from utils import (
    format_combo,
    get_candy_type,
    generate_target_score_to_gain_star,
    map_candy_color_to_regular_candy,
    split_combo,
)

client = MongoClient("mongodb://mongodb:mongodb@localhost:27019")
db = client["candy_crush_db"]

level_collection = db["level"]

setup_logging()
logger = logging.getLogger(__name__)
# logger.setLevel(logging.INFO)

# Which excludes Rainbow Rapids levels and Mixed Rapids levels, 17441 levels totally in this project, weights are
# calculated based on it:
LEVEL_TYPE_WEIGHTS = {
    LevelType.JELLY: 0.2256,
    LevelType.INGREDIENTS: 0.1362,
    LevelType.CANDY_ORDER: 0.1833,
    LevelType.MIXED_MODE: 0.4620,
}


# All attributes are metadata/blueprint of each level:
@dataclass
class Level:
    level_id: str
    level: int
    level_type: str
    level_objective: dict[str, int]
    move_limit: int
    target_score_to_gain_star: list[int]
    candy_drop_blueprint_candy: dict[str, int]
    candy_drop_blueprint_booster: dict[str, int]
    candy_drop_blueprint_ingredient: dict[str, int]
    candy_drop_blueprint_blocker: dict[str, int]
    candy_drop_blueprint_mechanism: dict[str, int]


def generate_level(candy_drop_blueprint_amount: int, level: int) -> Level:
    level_id = str(ObjectId())
    level_map = {}

    # Mapping in one game session:
    def map_level_id_to_level(level: int) -> str:
        return level_map.setdefault(level, level_id)

    # MIXED_MODE will have the most chance to be chosen, but it sticks to the reality:
    def generate_level_type() -> str:
        level_types = list(LEVEL_TYPE_WEIGHTS.keys())
        weights = list(LEVEL_TYPE_WEIGHTS.values())
        return random.choices(level_types, weights=weights, k=1)[0].name

    def generate_level_objective(level_type: str) -> dict[str, int]:
        if level_type == LevelType.JELLY.name:
            return generate_jelly_level_objective()
        if level_type == LevelType.INGREDIENTS.name:
            return generate_ingredients_level_objective()
        if level_type == LevelType.CANDY_ORDER.name:
            return generate_candy_order_level_objective()
        else:
            return generate_mixed_mode_level_objective()

    def generate_jelly_level_objective() -> dict[str, int]:
        jelly_level_objective = {}
        blocker_list = [
            BlockerName.BLOCKER_JELLY,
            BlockerName.BLOCKER_DOUBLE_JELLY,
            BlockerName.BLOCKER_JELLY_JAR,
        ]
        target = random.sample(blocker_list, k=2)
        for target in target:
            jelly_level_objective[target.name] = random.randint(50, 100)

        logger.info(
            f"[LEVEL - generate_jelly_level_objective()] jelly_level_objective={jelly_level_objective}"
        )
        return jelly_level_objective

    def generate_ingredients_level_objective() -> dict[str, int]:
        ingredients_level_objective = {}
        target = random.choice(list(IngredientName)).name
        ingredients_level_objective[target] = random.randint(3, 5)

        logger.info(
            f"[LEVEL - generate_ingredients_level_objective()] "
            f"ingredients_level_objective={ingredients_level_objective}"
        )
        return ingredients_level_objective

    def generate_candy_order_level_objective() -> dict[str, int]:
        candy_order_level_objective = {}
        num_objectives = random.randint(1, 2)
        # Build a set of 2 boosters can be objective:
        allowed_boosters = {
            BoosterName.BOOSTER_JELLY_FISH.name,
            BoosterName.BOOSTER_LUCKY_CANDY.name,
        }
        # Build a set of 2 mechanisms can be objective:
        allowed_mechanisms = {
            MechanismName.MECHANISM_MYSTERY_CANDY.name,
            MechanismName.MECHANISM_CANDY_FROG.name,
        }

        # Candy order level would have 1 or 2 objectives:
        for _ in range(num_objectives):
            # Candy order objective can be CANDY, INGREDIENT, BLOCKER and 4 types of BOOSTER and MECHANISM:
            order = random.choice(
                [
                    t
                    for t in TileType
                    if not (
                        (t == TileType.BOOSTER and t.name not in allowed_boosters)
                        or (
                            t == TileType.MECHANISM and t.name not in allowed_mechanisms
                        )
                    )
                ]
            ).name
            logger.info(f"order={order}")

            # Simulate that the objective is regular candy:
            if order == TileType.REGULAR.name:
                color = random.choice(list(CandyColor)).name
                candy_order_level_objective[color] = random.randint(10, 20)

                # Convert CandyColor to CandyName if regular candy is level objective:
                candy_order_level_objective = {
                    map_candy_color_to_regular_candy(k).name: v
                    for k, v in candy_order_level_objective.items()
                    if k in (c.name for c in CandyColor)
                }
            # Simulate that the objective is special candy:
            elif order == TileType.SPECIAL.name:
                # Simulate 30% chance that the objective is combo:
                if random.random() < 0.3:
                    special_candy_in_combo = [
                        candy
                        for candy in list(CandyName)
                        if get_candy_type(candy) == "SPECIAL"
                        and "LUCKY" not in candy.name
                    ]
                    combo_pairs = random.choices(
                        list(combinations_with_replacement(special_candy_in_combo, 2)),
                        k=random.randint(1, 5),
                    )
                    for candy1, candy2 in combo_pairs:
                        combo_str = format_combo(candy1, candy2)
                        candy_order_level_objective[combo_str] = random.randint(10, 15)

                # Simulate that the objective is special candy otherwise:
                else:
                    special_candies = [
                        candy.name
                        for candy in list(CandyName)
                        if get_candy_type(candy) == "SPECIAL"
                        and "SPECIAL" in candy.name
                    ]
                    special_candy = random.choice(special_candies)
                    candy_order_level_objective[special_candy] = random.randint(10, 20)
            # Simulate that the objective is gummi dragon:
            elif order == TileType.INGREDIENT.name:
                ingredient = IngredientName.INGREDIENT_GUMMI_DRAGON.name
                candy_order_level_objective[ingredient] = random.randint(5, 10)
            # Simulate that the objective is blocker:
            elif order == TileType.BLOCKER.name:
                blocker = random.choice(list(BlockerName)).name
                candy_order_level_objective[blocker] = random.randint(10, 20)
            # Simulate if not all above:
            else:
                candy_order_level_objective[order] = random.randint(10, 20)

        logger.info(
            f"[LEVEL - generate_candy_order_level_objective()] "
            f"candy_order_level_objective={candy_order_level_objective}"
        )
        return candy_order_level_objective

    def generate_mixed_mode_level_objective() -> dict[str, int]:
        objective_generator = [
            generate_jelly_level_objective,
            generate_ingredients_level_objective,
            generate_candy_order_level_objective,
        ]
        mixed = random.sample(objective_generator, k=2)
        objective1 = mixed[0]()
        objective2 = mixed[1]()
        # Create a dict to save objective, merge the same keys (targets) if any in the two objectives:
        mixed_mode_level_objective = defaultdict(int)
        for objective in (objective1, objective2):
            for k, v in objective.items():
                if not isinstance(v, int):
                    raise TypeError(f"Value for {k} is not int: {v} ({type(v)})")
                mixed_mode_level_objective[k] += v

        logger.info(
            f"[LEVEL - generate_mixed_mode_level_objective()] mixed_mode_level_objective={mixed_mode_level_objective}"
        )
        return mixed_mode_level_objective

    def generate_move_limit(level: int) -> int:
        if level < 50:
            return random.randint(20, 35)
        else:
            return random.choice([random.randint(15, 19), random.randint(36, 40)])

    level_type = generate_level_type()
    level_objective = generate_level_objective(level_type)

    # Generate weights for generate_candy_drop_blueprint_for_each_level():
    mechanism_list = generate_mechanism_list()
    booster_unlocked = generate_booster_unlocked(level)
    booster_inventory = generate_booster_inventory(level)
    weights = generate_fine_tuned_tile_type_weights(
        level_type, mechanism_list, booster_unlocked, booster_inventory
    )

    # Deduct objective amount from candy drop blueprint amount generated from main in order to distribute the remaining:
    candy_drop_blueprint_amount_after_objective = (
        deduct_objective_from_candy_drop_blueprint_amount(
            level_objective, candy_drop_blueprint_amount
        )
    )
    # Finally, this result has added the deduction back, so it's equal to candy drop blueprint amount generated in main:
    blueprint_result_dicts = generate_candy_drop_blueprint_for_each_level(
        candy_drop_blueprint_amount_after_objective, level_objective, weights
    )

    return Level(
        level_id=map_level_id_to_level(level),
        level=level,
        level_type=level_type,
        level_objective=level_objective,
        move_limit=generate_move_limit(level),
        target_score_to_gain_star=generate_target_score_to_gain_star(level),
        candy_drop_blueprint_candy=blueprint_result_dicts["candy_blueprint_by_candy"],
        candy_drop_blueprint_booster=blueprint_result_dicts[
            "booster_blueprint_by_booster"
        ],
        candy_drop_blueprint_ingredient=blueprint_result_dicts[
            "ingredient_blueprint_by_ingredient"
        ],
        candy_drop_blueprint_blocker=blueprint_result_dicts[
            "blocker_blueprint_by_blocker"
        ],
        candy_drop_blueprint_mechanism=blueprint_result_dicts[
            "mechanism_blueprint_by_mechanism"
        ],
    )


# Level objective is fixed, and it has to be included in candy drop blueprint, distribute the remaining to other
# candies in generate_candy_drop_blueprint_for_each_level():
def deduct_objective_from_candy_drop_blueprint_amount(
    objective: dict[str, int], candy_drop_blueprint_amount: int
) -> int:
    objective_amount = sum(objective.values())
    logger.info(
        f"[deduct_objective_from_candy_drop_blueprint_amount()] objective_amount={objective_amount}"
    )
    candy_drop_blueprint_amount_after_objective = (
        candy_drop_blueprint_amount - objective_amount
    )
    return candy_drop_blueprint_amount_after_objective


# Generate candy drop blueprint for each candy based on its tile type blueprint:
# This candy drop includes all elements on the board, like candy, booster, ingredient, blocker and mechanism, the
# name "candy_drop" is just for short and for convenience:
def generate_candy_drop_blueprint_for_each_level(
    candy_drop_blueprint_amount_after_objective: int,
    objective: dict[str, int],
    weights: dict[str, float],
) -> dict:
    # This has been deducted objective amount:
    candy_drop_blueprint_of_each_tile_type = (
        generate_candy_drop_blueprint_of_each_tile_type(
            candy_drop_blueprint_amount_after_objective, weights
        )
    )

    regular_candy_blueprint_by_candy = defaultdict(int)
    special_candy_blueprint_by_candy = defaultdict(int)
    booster_blueprint_by_booster = defaultdict(int)
    ingredient_blueprint_by_ingredient = defaultdict(int)
    blocker_blueprint_by_blocker = defaultdict(int)
    mechanism_blueprint_by_mechanism = defaultdict(int)

    # Generate regular candy blueprint by candy from REGULAR blueprint:
    regular_candies = [c.name for c in CandyName if "REGULAR" in c.name]
    # This has been deducted the amount of regular candy in objective if any:
    regular_candy_blueprint_by_tile_type_after_objective = (
        candy_drop_blueprint_of_each_tile_type.get(TileType.REGULAR.name, 0)
    )
    # Same, this has been deducted the amount of regular candy in objective if any:
    regular_candy_blueprint_by_candy.update(
        distribute_candy_drop_blueprint_of_each_tile_type_to_each_candy(
            regular_candy_blueprint_by_tile_type_after_objective, regular_candies
        )
        or {}
    )
    logger.info(
        f"amount of regular_candy_blueprint_by_candy={sum(regular_candy_blueprint_by_candy.values())}"
    )

    # Generate special candy blueprint by candy from SPECIAL blueprint:
    special_candies = [c.name for c in CandyName if "SPECIAL" in c.name]
    # This has been deducted the amount of special candy in objective if any:
    special_candy_blueprint_by_tile_type_after_objective = (
        candy_drop_blueprint_of_each_tile_type.get(TileType.SPECIAL.name, 0)
    )
    # Same, this has been deducted the amount of special candy in objective if any:
    special_candy_blueprint_by_candy.update(
        distribute_candy_drop_blueprint_of_each_tile_type_to_each_candy(
            special_candy_blueprint_by_tile_type_after_objective, special_candies
        )
        or {}
    )
    logger.info(
        f"amount of special_candy_blueprint_by_candy={sum(special_candy_blueprint_by_candy.values())}"
    )

    # Generate booster blueprint by booster from BOOSTER blueprint:
    boosters = [b.name for b in BoosterName]
    # This has been deducted the amount of booster in objective if any:
    booster_blueprint_by_tile_type_after_objective = (
        candy_drop_blueprint_of_each_tile_type.get(TileType.BOOSTER.name, 0)
    )
    # In case that there's no booster on the board:
    if booster_blueprint_by_tile_type_after_objective:
        # Same, this has been deducted the amount of booster in objective if any:
        booster_blueprint_by_booster.update(
            distribute_candy_drop_blueprint_of_each_tile_type_to_each_candy(
                booster_blueprint_by_tile_type_after_objective, boosters
            )
            or {}
        )
        # if booster_blueprint_by_booster:
        # logger.info(f"amount of booster_blueprint_by_booster={sum(booster_blueprint_by_booster.values())}")

    # Generate ingredient blueprint by ingredient from INGREDIENT blueprint:
    ingredients = [i.name for i in IngredientName]
    # This has been deducted the amount of ingredient in objective if any:
    ingredient_blueprint_by_tile_type_after_objective = (
        candy_drop_blueprint_of_each_tile_type.get(TileType.INGREDIENT.name, 0)
    )
    # In case that there's no ingredient on the board:
    if ingredient_blueprint_by_tile_type_after_objective:
        # Same, this has been deducted the amount of ingredient in objective if any:
        ingredient_blueprint_by_ingredient.update(
            distribute_candy_drop_blueprint_of_each_tile_type_to_each_candy(
                ingredient_blueprint_by_tile_type_after_objective, ingredients
            )
            or {}
        )
        # if ingredient_blueprint_by_ingredient:
        #     logger.info(
        #         f"amount of ingredient_blueprint_by_ingredient={sum(ingredient_blueprint_by_ingredient.values())}")

    # Generate blocker blueprint by blocker from BLOCKER blueprint:
    blockers = [b.name for b in BlockerName]
    # This has been deducted the amount of blocker in objective if any:
    blocker_blueprint_by_tile_type_after_objective = (
        candy_drop_blueprint_of_each_tile_type.get(TileType.BLOCKER.name, 0)
    )
    # Same, this has been deducted the amount of blocker in objective if any:
    blocker_blueprint_by_blocker.update(
        distribute_candy_drop_blueprint_of_each_tile_type_to_each_candy(
            blocker_blueprint_by_tile_type_after_objective, blockers
        )
        or {}
    )
    logger.info(
        f"amount of blocker_blueprint_by_blocker={sum(blocker_blueprint_by_blocker.values())}"
    )

    # Generate mechanism blueprint by mechanism from MECHANISM blueprint:
    mechanisms = [m.name for m in MechanismName]
    # This has been deducted the amount of mechanism in objective if any:
    mechanism_blueprint_by_tile_type_after_objective = (
        candy_drop_blueprint_of_each_tile_type.get(TileType.MECHANISM.name, 0)
    )
    # In case that there's no mechanism on the board:
    if mechanism_blueprint_by_tile_type_after_objective:
        # Same, this has been deducted the amount of mechanism in objective if any:
        mechanism_blueprint_by_mechanism.update(
            distribute_candy_drop_blueprint_of_each_tile_type_to_each_candy(
                mechanism_blueprint_by_tile_type_after_objective, mechanisms
            )
            or {}
        )
        # if mechanism_blueprint_by_mechanism:
        #  logger.info(f"amount of mechanism_blueprint_by_mechanism={sum(mechanism_blueprint_by_mechanism.values())}")

    # Update results, add objective amount back to the right dict according to the objective:
    for k, v in objective.items():
        # Now candy_drop_blueprint_of_each_tile_type amount is equal to candy drop blueprint amount generated in main:
        candy_drop_blueprint_of_each_tile_type[k] = (
            candy_drop_blueprint_of_each_tile_type.get(k, 0) + v
        )

        # Use this flag to check if the objective is combo:
        is_combo = " + " in k

        if TileType.REGULAR.name in k:
            regular_candy_blueprint_by_candy[k] += v
        elif (
            TileType.SPECIAL.name in k and not is_combo
        ):  # No combo, just special candies, add their amount directly
            special_candy_blueprint_by_candy[k] += v
        elif (
            TileType.SPECIAL.name in k and is_combo
        ):  # Split combo to special candies before adding their amount
            special_candies_list = split_combo(k)
            special_candy_blueprint_by_candy[special_candies_list[0]] += v
            special_candy_blueprint_by_candy[special_candies_list[1]] += v
        elif TileType.BOOSTER.name in k:
            booster_blueprint_by_booster[k] += v
        elif IngredientName.INGREDIENT_GUMMI_DRAGON.name in k:
            ingredient_blueprint_by_ingredient[k] += v
        elif TileType.BLOCKER.name in k:
            blocker_blueprint_by_blocker[k] += v
        else:
            mechanism_blueprint_by_mechanism[k] += v

    # Combine the regular and special candies blueprint dicts:
    candy_blueprint_by_candy = {
        **(regular_candy_blueprint_by_candy or {}),
        **(special_candy_blueprint_by_candy or {}),
    }

    logger.info(
        f"[amount + objective] candy_drop_blueprint_of_each_tile_type={
            sum(candy_drop_blueprint_of_each_tile_type.values())
        }, "
        f"regular_candy_blueprint_by_candy={sum(regular_candy_blueprint_by_candy.values())},"
        f"special_candy_blueprint_by_candy={sum(special_candy_blueprint_by_candy.values())},"
        f"candy_blueprint_by_candy={sum(candy_blueprint_by_candy.values())},"
        f"booster_blueprint_by_booster={sum(booster_blueprint_by_booster.values())},"
        f"ingredient_blueprint_by_ingredient={sum(ingredient_blueprint_by_ingredient.values())},"
        f"blocker_blueprint_by_blocker={sum(blocker_blueprint_by_blocker.values())},"
        f"mechanism_blueprint_by_mechanism={sum(mechanism_blueprint_by_mechanism.values())}"
    )

    return {
        "candy_drop_blueprint_of_each_tile_type": candy_drop_blueprint_of_each_tile_type,
        "regular_candy_blueprint_by_candy": regular_candy_blueprint_by_candy,
        "special_candy_blueprint_by_candy": special_candy_blueprint_by_candy,
        "candy_blueprint_by_candy": candy_blueprint_by_candy,
        "booster_blueprint_by_booster": booster_blueprint_by_booster,
        "ingredient_blueprint_by_ingredient": ingredient_blueprint_by_ingredient,
        "blocker_blueprint_by_blocker": blocker_blueprint_by_blocker,
        "mechanism_blueprint_by_mechanism": mechanism_blueprint_by_mechanism,
    }


# Tile type is the broad type, like REGULAR, BLOCKER, the result returned is summarized by tile type:
# candy_drop_amount is the amount of candy_drop_blueprint:
def generate_candy_drop_blueprint_of_each_tile_type(
    candy_drop_blueprint_amount_after_objective: int, weights: dict[str, float]
) -> dict[str, int]:
    logger.info(
        f"[ARGUMENT: generate candy drop bp of each tile type()] "
        f"candy_drop_blueprint_amount_after_objective={candy_drop_blueprint_amount_after_objective}"
    )

    tile_types = list(weights.keys())  # ['REGULAR', 'SPECIAL', 'BOOSTER', ...]
    tile_types_probs = list(weights.values())  # [0.6, 0.2, ...]

    # Randomly choose a specified number of broad types/tile types based on weights:
    choose_tile_types_based_on_weights = random.choices(
        tile_types,
        weights=tile_types_probs,
        k=candy_drop_blueprint_amount_after_objective,
    )
    logger.info(
        f"[generate candy drop bp of each tile type()] chosen tile types={len(choose_tile_types_based_on_weights)}"
    )

    candy_drop_blueprint_of_each_tile_type = defaultdict(int)
    for t in choose_tile_types_based_on_weights:
        candy_drop_blueprint_of_each_tile_type[t] += 1

    logger.info(
        f"[generate candy drop bp of each tile type()] candy drop blueprint of each tile type="
        f"{sum(dict(candy_drop_blueprint_of_each_tile_type).values())}"
    )

    return candy_drop_blueprint_of_each_tile_type


# In order to maintain the candy drop blueprint of each candy not to exceed the candy drop blueprint of each tile type:
# The name "candy/candies" is just  for short and for convenience, actually it refers to all the elements on the board,
# like candy, booster, ingredient, blocker and mechanism:
def distribute_candy_drop_blueprint_of_each_tile_type_to_each_candy(
    candy_drop_blueprint_amount_of_each_tile_type: int, candies: list[str]
) -> dict[str, int]:
    # Not None and at least 2:
    if candy_drop_blueprint_amount_of_each_tile_type > 1:
        # How many candies/partitions to share the candy drop blueprint of each broad/tile type:
        k = len(candies)

        # Candy drop blueprint to be distributed:
        population = range(1, candy_drop_blueprint_amount_of_each_tile_type)
        # In case that index out of range:
        if not population:
            raise ValueError(
                f"No values to choose from: "
                f"candy_drop_blueprint_amount_of_each_tile_type="
                f"{candy_drop_blueprint_amount_of_each_tile_type}"
            )

        # Split and distribute the total to k candies/partitions, and the same points can be chosen repeatedly,
        # therefore, some candies may not be chosen:
        split_points = sorted(random.choices(population, k=k - 1))

        # Get the candy drop amount by candy:
        candy_drop_blueprint_amount_by_candy = [
            a - b
            for a, b in zip(
                split_points + [candy_drop_blueprint_amount_of_each_tile_type],
                [0] + split_points,
            )
        ]
        # More realistic:
        random.shuffle(candy_drop_blueprint_amount_by_candy)

        # Make sure the number of key and value match before zip them to a dict:
        if len(list(candies)) != len(candy_drop_blueprint_amount_by_candy):
            raise ValueError(
                f"Length mismatch: {len(list(candies))} candies list vs {len(candy_drop_blueprint_amount_by_candy)} "
                f"candy drop blueprint amount by candy"
            )
        return dict(zip(candies, candy_drop_blueprint_amount_by_candy))


# Generate argument for generate_fine_tuned_tile_type_weights():
def generate_mechanism_list() -> list[MechanismName]:
    mechanism = [mechanism for mechanism in list(MechanismName)]
    return random.sample(mechanism, k=random.randint(1, 3))


# Generate argument for generate_fine_tuned_tile_type_weights():
# Booster is unlocked starting from level 20:
def generate_booster_unlocked(level: int) -> bool:
    return level >= 20


# Generate argument for generate_fine_tuned_tile_type_weights():
def generate_booster_inventory(level: int) -> int:
    return random.randint(0, 4) if generate_booster_unlocked(level) else 0


# The weights show the proportion of each TileType, will be normalized in generate_fine_tuned_tile_type_weights():
def generate_tile_type_weights(level_type: str) -> list[float]:
    match level_type:
        case "JELLY":
            # the weights mapping to 'REGULAR', 'SPECIAL', 'BOOSTER', 'INGREDIENT', 'BLOCKER', 'MECHANISM':
            return [5.97, 2.0, 0.005, 0.0, 2.0, 0.025]
        case "INGREDIENTS":
            return [6.955, 1.0, 0.005, 0.015, 2.0, 0.025]
        case "CANDY_ORDER":
            return [5.97, 3.0, 0.005, 0.0, 1.0, 0.025]
        case "MIXED_MODE":
            return [5.954, 2.0, 0.005, 0.015, 2.0, 0.026]
        case _:
            return [1.0 / 6] * 6  # Fallback: uniform


# Based on weights returned from generate_tile_type_weights(), this one's return is more realistic since more details
# are taken into account:
def generate_fine_tuned_tile_type_weights(
    level_type: str,
    mechanism_list: list[MechanismName],
    booster_unlocked: bool,
    booster_inventory: int,
) -> dict[str, float]:
    base_weights = generate_tile_type_weights(level_type)

    # Make sure the number of key and value match before zip them to be a dict:
    if len(list(TileType)) != len(base_weights):
        raise ValueError(
            f"Length mismatch: {len(list(TileType))} TileTypes vs {len(base_weights)} weights"
        )
    weight_map = {t.name: w for t, w in zip(list(TileType), base_weights)}

    # Check if there's mechanism on the board:
    if weight_map[TileType.MECHANISM.name] > 0:
        # Calculate how many mechanism with "cannon" in their names:
        cannon_count = sum("cannon" in mech.name.lower() for mech in mechanism_list)
        # Since these kinds of mechanism spawn special candy, booster, ingredient and blocker, the weights of
        # relevant tile types will be increased:
        if cannon_count > 0:
            weight_map[TileType.SPECIAL.name] += 0.5 * cannon_count
            weight_map[TileType.BOOSTER.name] += 0.001 * cannon_count
            weight_map[TileType.INGREDIENT.name] += 0.001 * cannon_count
            weight_map[TileType.BLOCKER.name] += 0.3 * cannon_count

    # Whether boosters exist in a level depends on whether they are unlocked and the player has the inventory:
    if booster_unlocked and booster_inventory > 0:
        weight_map[TileType.BOOSTER.name] += 0.001
    # Simulate that there's booster granted by the system:
    elif random.random() < 0.1:
        weight_map[TileType.BOOSTER.name] += 0.001
    # Reduce the probability otherwise:
    else:
        weight_map[TileType.BOOSTER.name] -= 0.001

    # Make sure there's no negative weights:
    total = sum(max(v, 0) for v in weight_map.values())
    # Normalizing:
    fine_tuned_weights = {k: max(v, 0) / total for k, v in weight_map.items()}
    return fine_tuned_weights
