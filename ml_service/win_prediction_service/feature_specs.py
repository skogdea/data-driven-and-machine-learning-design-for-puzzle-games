import json


class FeatureSpec:
    """
    This class is to transform the feature schema into a runtime object that can be safely consumed by pipelines,
    inference services, and model artifacts.
    """

    def __init__(self, schema_path):
        with open(schema_path, "r", encoding="utf-8") as f:
            data = json.load(f)
        self.version = data.get("feature_version", "unknown")
        self.features = data.get("features", [])

    # Filter features based on their transform type (e.g.: 'binary_encoding'):
    def get_names_by_transform(self, transform_type: str) -> list:
        return [f["name"] for f in self.features if f["transform"] == transform_type]

    # Return all feature names defined in the schema:
    def get_all_feature_names(self) -> list:
        return [f["name"] for f in self.features]

    # Return all raw input feature names, which excludes the synthetic features:
    def get_input_feature_names(self) -> list:
        return [
            f["name"] for f in self.features if f["required"]
        ]  # if f["required"] == True not allowed by linter
