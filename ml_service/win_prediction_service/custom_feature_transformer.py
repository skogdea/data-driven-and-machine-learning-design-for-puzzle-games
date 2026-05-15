import numpy as np
from sklearn.base import BaseEstimator, TransformerMixin


class CustomFeatureTransformer(BaseEstimator, TransformerMixin):
    """
    This class is to implement a stateless feature engineering transformer by inheriting from BaseEstimator and
    TransformerMixin, making it fully compatible with the scikit-learn Pipeline framework, and calculate the
    synthetic/derived features from the raw input features.
    """

    # stateless transformer, which doesn't learn from X:
    def fit(self, X, y=None):
        return self

    def transform(self, X):
        X = X.copy()

        # Manually construct features:
        X["moveProgress"] = X["moveMade"] / X["moveLimit"].replace(
            0, np.nan
        )  # Prevent division by zero
        X["objectiveProgressRatio"] = X["objectiveProgressAmount"] / X[
            "levelObjectiveAmount"
        ].replace(0, np.nan)

        return X
