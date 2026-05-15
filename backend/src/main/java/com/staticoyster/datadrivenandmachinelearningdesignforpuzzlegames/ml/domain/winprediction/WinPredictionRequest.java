package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.winprediction;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.util.Map;
import org.immutables.value.Value;

@Value.Immutable
@JsonSerialize(as = ImmutableWinPredictionRequest.class)
@JsonDeserialize(as = ImmutableWinPredictionRequest.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
public interface WinPredictionRequest {

    @JsonProperty("features")
    Map<String, Double> getFeatures();
}
