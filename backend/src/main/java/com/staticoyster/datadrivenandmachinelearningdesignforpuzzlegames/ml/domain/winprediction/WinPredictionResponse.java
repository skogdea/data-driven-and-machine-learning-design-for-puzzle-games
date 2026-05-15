package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.winprediction;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableWinPredictionResponse.class)
@JsonDeserialize(as = ImmutableWinPredictionResponse.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface WinPredictionResponse {

    @JsonProperty("win_prediction")
    int getWinPrediction();

    @JsonProperty("win_probability")
    double getWinProbability();

    @JsonProperty("feature_version")
    String getFeatureVersion();

    @JsonProperty("model_version")
    String getModelVersion();
}
