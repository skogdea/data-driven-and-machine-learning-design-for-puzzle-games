import glob
import logging
import os
from pathlib import Path

import pandas as pd
from dotenv import load_dotenv
from sklearn.compose import ColumnTransformer
from sklearn.model_selection import train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler, OrdinalEncoder, OneHotEncoder
from xgboost import XGBClassifier
from sklearn.metrics import (
    accuracy_score,
    roc_auc_score,
    classification_report,
    average_precision_score,
)
import joblib
import matplotlib.pyplot as plt

from config.logging_config import setup_logging
from win_prediction_service.custom_feature_transformer import CustomFeatureTransformer
from win_prediction_service.feature_schema_loader import SCHEMA_PATH, MODEL_OUTPUT_FILE
from win_prediction_service.feature_specs import FeatureSpec

setup_logging()
logger = logging.getLogger(__name__)
logger.setLevel(logging.INFO)


# Look for an .env file in the current directory, load the variables from it into the system environment:
# Call this before try to access to the Environment Variable:
load_dotenv()

logger.debug(f"WIN_PREDICTION ENV: {os.environ.get('FEATURE_SCHEMA_PATH')}")

# Configuration:

# 1.Get the .csv data:

# Get the directory where win_prediction.py is located:
BASE_DIR = Path(__file__).resolve().parent
# Point to the export folder relative to this script:
DATA_DIR = BASE_DIR / "export"

# 2. Other configuration:
IMAGE_OUTPUT_FILE = "feature_importance.png"
# Initialize Feature Spec:
spec = FeatureSpec(SCHEMA_PATH)
TARGET_COLUMN = "label"
# Try to get the ML_MODEL_VERSION from the Environment Variable:
MODEL_VERSION = os.getenv("ML_MODEL_VERSION", "dev")


# Define model:
def define_model():
    return XGBClassifier(
        n_estimators=200,
        max_depth=6,
        learning_rate=0.1,
        subsample=0.8,
        colsample_bytree=0.8,
        eval_metric="logloss",
        random_state=42,
        tree_method="hist",  # Generally faster training
    )


# Define transformers:
class PipelineBuilder:
    def __init__(self, feature_spec: FeatureSpec):
        self.spec = feature_spec

    # Use the spec to dynamically build the ColumnTransformer, in other words, dynamically map JSON 'transform' to
    # Sklearn objects:
    def build_preprocessor(self):

        transformers = []

        binary_cols = self.spec.get_names_by_transform("binary_encoding")
        if binary_cols:
            # For binary, OrdinalEncoder or OneHot(drop='if_binary') works
            transformers.append(("bin", OrdinalEncoder(), binary_cols))
            logger.debug(f"Successfully append binary_cols {binary_cols}")

        one_hot_cols = self.spec.get_names_by_transform("one_hot_encoding")
        if one_hot_cols:
            transformers.append(
                ("one_hot", OneHotEncoder(handle_unknown="ignore"), one_hot_cols)
            )
            logger.debug(f"Successfully append one_hot_cols {one_hot_cols}")

        ordinal_cols = self.spec.get_names_by_transform("ordinal_encoding")
        if ordinal_cols:
            transformers.append(("ord", OrdinalEncoder(), ordinal_cols))
            logger.debug(f"Successfully append ordinal_cols {ordinal_cols}")

        scaled_cols = self.spec.get_names_by_transform("standard_scale")
        if scaled_cols:
            transformers.append(("scale", StandardScaler(), scaled_cols))
            logger.debug(f"Successfully append scaled_cols {scaled_cols}")

        logger.info("Successfully build transformers.")
        return ColumnTransformer(transformers, remainder="passthrough")

    def build_full_pipeline(self, model):
        preprocessor = self.build_preprocessor()
        custom_transformer = CustomFeatureTransformer()
        return Pipeline(
            [
                ("custom_transformer", custom_transformer),
                ("preprocessor", preprocessor),
                ("model", model),
            ]
        )


def train_win_prediction_model():

    if not DATA_DIR.exists():
        logger.warning(f"Data directory '{DATA_DIR}' not found.")
        return

    try:
        # Load Data (读取数据):
        df = load_data(DATA_DIR)
        if df is not None:
            logger.info("Data is loaded successfully.")
        else:
            logger.warning("Data is empty.")

        # Build Pipeline using the Spec:
        builder = PipelineBuilder(spec)
        model = define_model()
        pipeline = builder.build_full_pipeline(model)
        logger.info("Pipeline is built successfully.")

        # Print all feature names in the schema, which includes raw input features and synthetic features:
        logger.debug(f"Features expected: {spec.get_all_feature_names()}")
        # Print all column names in the dataframe, which includes label and the synthetic features:
        logger.debug(
            f"All columns in df including 'label' and synthetic features: {df.columns.tolist()}"
        )

        # Schema validation:

        assert TARGET_COLUMN in df.columns, f"Target {TARGET_COLUMN} missing from .csv!"

        # Check if dataframe includes the columns needed for the custom transformer:
        columns_custom_transformer_needed = {
            "moveMade",
            "moveLimit",
            "objectiveProgressAmount",
            "levelObjectiveAmount",
        }
        assert columns_custom_transformer_needed.issubset(df.columns), (
            f"Missing columns needed for transformation: {columns_custom_transformer_needed}"
        )

        # Get all raw input feature names excluding the synthetic features which will be calculated by the pipeline:
        artifact_input_feature_columns = spec.get_input_feature_names()

        X = df[artifact_input_feature_columns]
        y = df[TARGET_COLUMN].astype(int)
        if X.empty:
            logger.warning("X is empty.")
        if y.empty:
            logger.warning("y is empty.")

        # Check for empty DataFrame:
        if df.shape[0] == 0:  # how many samples
            logger.warning("The loaded dataset contains 0 rows of data.")
            return

        # Split Training and Validation Sets (划分训练/验证集):
        X_train, X_val, y_train, y_val = train_test_split(
            X, y, test_size=0.2, stratify=y, random_state=42
        )
        logger.info("Training and Validation Sets are split successfully.")

        train_indices = set(X_train.index)
        val_indices = set(X_val.index)
        # Check for intersection
        intersection_size = len(train_indices.intersection(val_indices))
        # This should always be 0
        if intersection_size != 0:
            raise RuntimeError(f"Train/val leakage detected: {intersection_size}")

        # Train:
        pipeline.fit(X_train, y_train)
        logger.info("Training succeeds.")

        # Persistence:
        # Save pipeline in hard disk (Serialization):
        joblib.dump(
            {
                "pipeline": pipeline,
                # "feature_columns" here represents raw input columns required by the pipeline;
                # Synthetic features are generated inside CustomFeatureTransformer:
                "feature_columns": spec.get_input_feature_names(),
                "feature_version": spec.version,
                "model_version": MODEL_VERSION,
            },
            MODEL_OUTPUT_FILE,
        )
        logger.info("Model has been saved at win_prediction_artifact.joblib")

        # Evaluation:
        logger.debug(f"pipeline.classes: {pipeline.classes_}")
        # Predicted class label (分类结果):
        y_pred = pipeline.predict(X_val)
        logger.info(f"y_pred: {y_pred}")

        # Positive class probability (正类概率):
        # (n_samples, n_classes), get class-1 proba of all samples:
        y_proba = pipeline.predict_proba(X_val)[:, 1]
        logger.info("y_proba: \n%s", y_proba)

        logger.info("--- Model Evaluation ---")

        # (TP + TN) / all samples:
        accuracy = accuracy_score(y_val, y_pred)
        logger.info(f"Accuracy: {accuracy}")

        # Place positive before negative samples:
        roc_auc = roc_auc_score(y_val, y_proba)
        logger.info(f"ROC-AUC: {roc_auc}")

        # In case that less positive samples:
        pr_auc = average_precision_score(y_val, y_proba)
        logger.info(f"PR-AUC: {pr_auc}")

        report = classification_report(y_val, y_pred)
        logger.info("Classification Report:\n%s", report)

        # Analyze and Visualize Feature Importance (可视化特征重要性):

        # Get the importance values from the model:
        importance = model.feature_importances_

        # Extract the transformed feature names directly from the preprocessor step of the pipeline:
        preprocessor = pipeline.named_steps["preprocessor"]
        if hasattr(preprocessor, "get_feature_names_out"):
            feature_names = preprocessor.get_feature_names_out()
            logger.debug(f"Get feature names: {feature_names} from the preprocessor.")

            # Model-space importance (真实特征 What the model sees):
            # Use feature_names for the importance series:
            feature_importance_model = pd.Series(importance, index=feature_names)
            # Schema-space importance（aggregate the 4 levelTypes: levelType_0.0, ...）, otherwise each levelType will
            # occupy one bar in the chart:
            feature_importance_schema = (
                feature_importance_model.rename(
                    lambda x: x.split("__")[1].split("_")[0]
                )
                .groupby(level=0)
                .sum()
                .sort_values(ascending=False)
            )
            logger.info("Feature Importance:\n%s", feature_importance_schema)

            # Plot:
            plt.figure(figsize=(10, 6))
            feature_importance_schema.plot(kind="bar", color="#3182CE")
            plt.title("Feature Importance")
            plt.tight_layout()
            plt.savefig(IMAGE_OUTPUT_FILE)
            plt.show()

    except Exception as e:
        logger.info(f"An unexpected error occurred during training: {e}")


# Load the latest .csv:
def load_data(directory):
    # Search for all .csv files in the directory
    list_of_files = glob.glob(os.path.join(directory, "*.csv"))
    if not list_of_files:
        logger.warning("No .csv file found in directory.")
        return pd.DataFrame()
    # Return the file with the latest modification time
    latest_file = max(list_of_files, key=os.path.getmtime)
    logger.info(f"Loaded {latest_file}.")
    return pd.read_csv(latest_file)


# Open all .csv files in DATA_DIR:
# for csv_path in DATA_DIR.glob("*.csv"):
#     with csv_path.open() as f:
#         logger.info(f"Processing {csv_path.name}")


# Load all .csv files in the directory:
# def load_data(directory) -> pd.DataFrame:
#     # Load all .csvs in the directory:
#     files = glob.glob(os.path.join(directory, "*.csv"))
#     if not files:
#         logger.warning("No .csv files found in directory.")
#         return pd.DataFrame()
#
#     # Convert each .csv to df and combine them into one DataFrame:
#     df_list = [pd.read_csv(f) for f in files]
#     combined_df = pd.concat(df_list, ignore_index=True)
#
#     logger.info(f"Loaded {len(files)} files with a total of {len(combined_df)} rows.")
#     return combined_df


if __name__ == "__main__":
    train_win_prediction_model()
