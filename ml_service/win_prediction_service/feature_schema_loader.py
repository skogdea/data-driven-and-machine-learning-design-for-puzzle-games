import logging
import os
from pathlib import Path

from dotenv import load_dotenv

from config.logging_config import setup_logging

setup_logging()
logger = logging.getLogger(__name__)
logger.setLevel(logging.INFO)


# Look for an .env file in the current directory, load the variables from it into the system environment:
# Call this before try to access to the Environment Variable:
load_dotenv()


logger.debug(f"UTILS ENV: {os.environ.get('FEATURE_SCHEMA_PATH')}")

MODEL_OUTPUT_FILE = "win_prediction_artifact.joblib"


# Load FeatureSchema.json:

# Try to get the FEATURE_SCHEMA_PATH from the Environment Variable:
env_schema_path = os.getenv("FEATURE_SCHEMA_PATH")
if not env_schema_path:
    raise ValueError("FEATURE_SCHEMA_PATH environment variable is not set")

# Load FeatureSchema.json:
SCHEMA_PATH = Path(env_schema_path)
logger.info(f"Loading schema from Environment Variable: {SCHEMA_PATH}")

if not SCHEMA_PATH.exists():
    raise FileNotFoundError(f"FeatureSchema.json not found at: {SCHEMA_PATH}")
