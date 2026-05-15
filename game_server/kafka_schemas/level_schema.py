import logging
from collections import defaultdict

from pydantic import BaseModel, Field, field_validator
from typing import List

from pydantic_core.core_schema import ValidationInfo

from config.logging_config import setup_logging
from data_generator.constant import (
    CandyName,
    BoosterName,
    IngredientName,
    BlockerName,
    MechanismName,
    LevelType,
)

setup_logging()
logger = logging.getLogger(__name__)
# logger.setLevel(logging.INFO)


class LevelObjectiveSchema(BaseModel):
    level_type: LevelType
    objective: str = Field(
        ..., description="'RED', 'STRIPED_CANDY', 'BLOCKER_JELLY', ..."
    )
    amount: int


class CandyDropBlueprintCandyWrapper(BaseModel):
    candy_name: CandyName
    amount: int


class CandyDropBlueprintBoosterWrapper(BaseModel):
    booster_name: BoosterName
    amount: int


class CandyDropBlueprintIngredientWrapper(BaseModel):
    ingredient_name: IngredientName
    amount: int


class CandyDropBlueprintBlockerWrapper(BaseModel):
    blocker_name: BlockerName
    amount: int


class CandyDropBlueprintMechanismWrapper(BaseModel):
    mechanism_name: MechanismName
    amount: int


# Type constraint:
class LevelSchema(BaseModel):
    level_id: str = Field(..., description="level's unique ID")
    level: int = Field(..., description="level's unique number")
    level_type: str = Field(
        ..., description="level's type, like jelly level, candy order level"
    )
    level_objective: list[LevelObjectiveSchema] = Field(
        ..., description="level's objective，like {'BLOCKER_JELLY': 12} with level_type"
    )
    move_limit: int = Field(..., description="max. number of move")
    target_score_to_gain_star: List[int] = Field(
        ..., description="min. score to get stars [1 star, 2 stars, 3 stars]"
    )
    candy_drop_blueprint_candy: list[CandyDropBlueprintCandyWrapper] = Field(
        ..., description="candy drop blueprint of regular and special candy"
    )
    candy_drop_blueprint_booster: list[CandyDropBlueprintBoosterWrapper] = Field(
        ..., description="candy drop blueprint of booster"
    )
    candy_drop_blueprint_ingredient: list[CandyDropBlueprintIngredientWrapper] = Field(
        ..., description="candy drop blueprint of ingredient"
    )
    candy_drop_blueprint_blocker: list[CandyDropBlueprintBlockerWrapper] = Field(
        ..., description="candy drop blueprint of blocker"
    )
    candy_drop_blueprint_mechanism: list[CandyDropBlueprintMechanismWrapper] = Field(
        ..., description="candy drop blueprint of mechanism、"
    )

    # Convert defaultdict to a regular dict if necessary:
    @staticmethod
    def _convert_default_dict_to_dict(v: dict):
        if isinstance(v, defaultdict):
            return dict(v)
        return v

    @staticmethod
    def _convert_dict_to_list(v: dict, name_field: str):
        logger.info(f"dict is {v}")
        if isinstance(v, dict):
            return [{name_field: name, "amount": amount} for name, amount in v.items()]
        return v

    # Convert dict to list[ObjectiveWrapper] for level_objective before Pydantic serialization and validation:
    @field_validator("level_objective", mode="before")
    def convert_level_objective_to_list(cls, v, info: ValidationInfo):
        v = cls._convert_default_dict_to_dict(v)
        if isinstance(v, dict):
            # Get level_type from ValidationInfo:
            level_type = info.data.get("level_type")

            converted = []
            for name, amount in v.items():
                converted.append(
                    {"level_type": level_type, "objective": name, "amount": amount}
                )
            return converted
        return v

    # Convert dict to list[CandyDropBluePrintByCandyWrapper] for candy_drop_blueprint_candy
    # before Pydantic serialization and validation:
    @field_validator("candy_drop_blueprint_candy", mode="before")
    def convert_candy_drop_blueprint_candy_to_list_wrapper(cls, v):
        v = cls._convert_default_dict_to_dict(v)
        return cls._convert_dict_to_list(v, "candy_name")

    # Convert dict to list[CandyDropBluePrintByBoosterWrapper] for candy_drop_blueprint_booster
    # before Pydantic validation:
    @field_validator("candy_drop_blueprint_booster", mode="before")
    def convert_candy_drop_blueprint_booster_to_list_wrapper(cls, v):
        v = cls._convert_default_dict_to_dict(v)
        return cls._convert_dict_to_list(v, "booster_name")

    # Convert dict to list[CandyDropBluePrintByIngredientWrapper] for candy_drop_blueprint_ingredient
    # before Pydantic serialization and validation:
    @field_validator("candy_drop_blueprint_ingredient", mode="before")
    def convert_candy_drop_blueprint_ingredient_to_list_wrapper(cls, v):
        v = cls._convert_default_dict_to_dict(v)
        return cls._convert_dict_to_list(v, "ingredient_name")

    # Convert dict to list[CandyDropBluePrintByBlockerWrapper] for candy_drop_blueprint_blocker
    # before Pydantic serialization and validation:
    @field_validator("candy_drop_blueprint_blocker", mode="before")
    def convert_candy_drop_blueprint_blocker_to_list_wrapper(cls, v):
        v = cls._convert_default_dict_to_dict(v)
        return cls._convert_dict_to_list(v, "blocker_name")

    # Convert dict to list[CandyDropBluePrintByMechanismWrapper] for candy_drop_blueprint_mechanism
    # before Pydantic serialization and validation:
    @field_validator("candy_drop_blueprint_mechanism", mode="before")
    def convert_candy_drop_blueprint_mechanism_to_list_wrapper(cls, v):
        v = cls._convert_default_dict_to_dict(v)
        return cls._convert_dict_to_list(v, "mechanism_name")
