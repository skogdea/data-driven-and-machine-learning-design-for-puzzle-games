package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.controller.winprediction;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.winprediction.WinPredictionResponse;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.service.winprediction.WinPredictionService;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WinPredictionController {

    private final WinPredictionService winPredictionService;
    private static final Logger logger = LoggerFactory.getLogger(WinPredictionController.class);

    public WinPredictionController(WinPredictionService winPredictionService) {
        this.winPredictionService = winPredictionService;
    }

    Map<String, Double> features = Map.ofEntries(
            Map.entry("level", 6.0),
            Map.entry("levelType", 3.0),
            Map.entry("levelObjectiveAmount", 34.0),
            Map.entry("hasBooster", 1.0),
            Map.entry("hasBlocker", 1.0),
            Map.entry("moveLimit", 29.0),
            Map.entry("moveMade", 21.0),
            Map.entry("specialCandyMatchedAmount", 25.0),
            Map.entry("comboCombinedAmount", 32.0),
            Map.entry("boosterUsedAmount", 4.0),
            Map.entry("objectiveProgressAmount", 29.0));

    @PostMapping("/predict")
    public ResponseEntity<WinPredictionResponse> predict() {
        try {
            WinPredictionResponse result = winPredictionService.predict(features);
            logger.info("Win prediction succeeds.");
            return ResponseEntity.status(HttpStatus.OK).body(result);
        } catch (Exception exception) {
            logger.error("Failed to predict the win prediction.", exception);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
