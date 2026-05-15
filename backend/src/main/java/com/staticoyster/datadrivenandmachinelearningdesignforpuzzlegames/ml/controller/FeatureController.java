package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.controller;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample.TrainingSampleDto;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.service.FeatureService;
import jakarta.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/feature")
public class FeatureController {

    private final FeatureService featureService;
    private static final Logger logger = LoggerFactory.getLogger(FeatureController.class);

    public FeatureController(FeatureService featureService) {
        this.featureService = featureService;
    }

    @GetMapping("/get-build-export")
    public ResponseEntity<String> getBuildAndExport() {
        try {
            featureService.getBuildAndExport();
            logger.info("Training samples are built and exported successfully.");
            return ResponseEntity.ok("Training samples are built and exported successfully.");
        } catch (Exception exception) {
            logger.error("Failed to build and export training samples.", exception);
            return ResponseEntity.status(500).body("Failed to build and export training samples.");
        }
    }

    // Save models in MongoDB at one go:
    @PostMapping("/save-samples")
    public ResponseEntity<List<TrainingSampleDto>> createTrainingSamples(
            @Valid @RequestBody List<TrainingSampleDto> dtosBuilt) {

        List<TrainingSampleDto> dtosSaved = featureService.saveTrainingSamples(dtosBuilt).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (dtosSaved.isEmpty()) {
            logger.warn("dtoSaved is empty.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList()); // All failed
        }
        logger.info("Samples saved: {}/{}", dtosSaved.size(), dtosBuilt.size());
        return new ResponseEntity<>(dtosSaved, HttpStatus.CREATED);
    }

    @GetMapping("/training-sample/game-session-id/{gameSessionId}")
    public ResponseEntity<TrainingSampleDto> getTrainingSampleByGameSessionId(
            @Valid @PathVariable String gameSessionId) {

        logger.debug("Received game session id is: {}", gameSessionId);
        TrainingSampleDto dtoRequested = featureService.getTrainingSampleByGameSessionId(gameSessionId);
        return ResponseEntity.ok(dtoRequested);
    }

    @GetMapping("/training-sample/level/{level}")
    public ResponseEntity<TrainingSampleDto> getTrainingSampleByLevel(@Valid @PathVariable int level) {
        logger.debug("Received level number is: {}", level);
        TrainingSampleDto dtoRequested = featureService.getTrainingSampleByLevel(level);
        return ResponseEntity.ok(dtoRequested);
    }
}
