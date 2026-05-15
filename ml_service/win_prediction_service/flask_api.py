import difflib
import logging

import pandas as pd
from flask import Flask, request, jsonify
import joblib
from waitress import serve

from config.logging_config import setup_logging
from win_prediction_service.feature_schema_loader import MODEL_OUTPUT_FILE

"""
This script is for Serving, which calls the pipeline.
"""

app = Flask(__name__)

setup_logging()
logger = logging.getLogger(__name__)
logger.setLevel(logging.INFO)


# Load the Artifact:
# The ML Serving Contract:
# The win_prediction.py saves a dict with 'pipeline', 'feature_columns', 'feature_version', 'model_version':
try:
    # Deserialization:
    artifact = joblib.load(MODEL_OUTPUT_FILE)  # Load into memory
    PIPELINE = artifact["pipeline"]
    # The raw input feature names, which excludes the synthetic features:
    FEATURE_COLUMNS = artifact["feature_columns"]
    logger.debug(f"FEATURE_COLUMNS from artifact: {FEATURE_COLUMNS}")
    FEATURE_VERSION = artifact["feature_version"]
    logger.info(f"Model loaded successfully. Version: {FEATURE_VERSION}")
    MODEL_VERSION = artifact["model_version"]


except Exception as e:
    logger.error(f"Failed to load model artifact: {e}")
    raise e


# Define a custom exception for validation:
class ValidationError(Exception):
    def __init__(self, message):
        self.message = message


# Register the global error handler to convert the exception into a JSON response which will be sent to the client :
@app.errorhandler(ValidationError)
def handle_validation_error(exception):
    # This will be responded to the client if any exception raised by validate_required_fields()
    # and validate_numeric_fields():
    return jsonify({"error": "Bad Request", "message": exception.message}), 400


@app.route("/predict", methods=["POST"])
def predict():
    # Only for testing read timeout:
    # time.sleep(3)
    try:
        data = request.get_json()["features"]
        if data is None:
            return jsonify({"error": "Invalid JSON"}), 400

        # Transform raw input to DataFrame (names and order matter):
        X_df = build_feature_row(data)

        # Serving's ONLY legal operation: predict on the pipeline.
        # The pipeline internally handles:
        #   - FeatureStatsTransformer (calculating moveProgress, etc.)
        #   - ColumnTransformer (Scaling/Encoding)
        #   - XGBoost Prediction
        # Row names come from FeatureSchema, order is taken care of by PIPELINE and all transformers come from Training:
        # (列名来自 FeatureSchema,顺序由 Pipeline 内部保证,所有 transform 来自训练期)

        # The pipeline automatically calculates synthetic features and performs scaling/encoding before predicting:
        prediction = PIPELINE.predict(X_df)
        prob = PIPELINE.predict_proba(X_df)[0][1]

        return jsonify(
            {
                "win_prediction": int(prediction[0]),
                "win_probability": float(prob),
                "feature_version": FEATURE_VERSION,
                "model_version": MODEL_VERSION,
            }
        )

    # Global error handler raise before Exception, which will be displayed in the console:
    except ValidationError as e:
        logger.error(f"Validation failed: {e.message}")
        raise

    except Exception as e:
        logger.error(f"Prediction error: {e}")
        return jsonify({"error": "Internal prediction error"}), 500


# Converts raw input JSON into a DataFrame aligned with the raw input features:
def build_feature_row(data: dict) -> pd.DataFrame:

    # Pre-process the JSON keys against typos and different naming conventions to align with the raw input features:
    cleaned_data = clean_input_keys(data, FEATURE_COLUMNS)

    # Schema Validation first to make sure that the client is sending the correct JSON:

    # 1.Check if any missing fields:
    validate_required_fields(cleaned_data)

    # 2.Check if any non-numeric fields:
    validate_numeric_fields(cleaned_data)

    # Create DataFrame, which is 1 row * n cols:
    X = pd.DataFrame([cleaned_data])

    # Alignment:
    # To ensure columns match the training order, in other words, the model always sees the features in the
    # same order they were seen during training:
    # Fill missing columns (columns in FEATURE_COLUMNS not in X) with -1.0, and also convert NaN to -1.0 if any:
    X = X.reindex(columns=FEATURE_COLUMNS, fill_value=-1.0).fillna(-1.0)

    return X


# Check if all raw input features are present in JSON:
def validate_required_fields(data: dict):
    missing_features = [feature for feature in FEATURE_COLUMNS if feature not in data]
    if missing_features:
        # This triggers handle_validation_error() automatically:
        raise ValidationError(
            f"The following required fields are missing: {missing_features}."
        )


# Check if any non-numeric fields in JSON:
def validate_numeric_fields(data: dict):
    invalid_keys = []
    for k, v in data.items():
        # Attempt to convert each value to numeric, if it fails, it's a bad input:
        try:
            float(v)
        except (ValueError, TypeError):
            invalid_keys.append(k)
    if invalid_keys:
        raise ValidationError(f"The following fields must be numeric: {invalid_keys}.")


# Define known aliases for clean_input_keys() to handle predictable mismatches:


# Map the snake_case version of feature column names to the actual feature column names which is camelCase:
def map_snake_case_to_camel_case(feature_columns: list) -> dict:
    mapping = {}
    for col in feature_columns:
        # Iterate each char in each col name and convert to snake_case, e.g.: 'levelType' -> 'level_type':
        snake_case = "".join(
            ["_" + c.lower() if c.isupper() else c for c in col]
        ).lstrip("_")
        mapping[snake_case] = col
    return mapping


snake_camel_mapping = map_snake_case_to_camel_case(FEATURE_COLUMNS)


# More robust against different naming conventions or typos:
def clean_input_keys(data: dict, feature_columns: list) -> dict:
    cleaned_data = {}
    for key, value in data.items():
        # Check against different naming conventions:
        mapped_camel_case = snake_camel_mapping.get(key)
        if mapped_camel_case and mapped_camel_case in feature_columns:
            cleaned_data[mapped_camel_case] = value
            continue

        # Check any typo: Fuzzy Matching (Catch typos like 'moveMad')
        # Look for the closest match in the raw input features with a high similarity threshold (0.8):
        fuzzy_matches = difflib.get_close_matches(key, feature_columns, n=1, cutoff=0.8)
        if fuzzy_matches:
            cleaned_data[fuzzy_matches[0]] = value
            logger.debug(f"Fuzzy matched key '{key}' to '{fuzzy_matches[0]}'")
        else:
            # Still store it even if no match (it will be dropped by reindex() later):
            cleaned_data[key] = value

    return cleaned_data


if __name__ == "__main__":
    serve(app, host="0.0.0.0", port=5000)
