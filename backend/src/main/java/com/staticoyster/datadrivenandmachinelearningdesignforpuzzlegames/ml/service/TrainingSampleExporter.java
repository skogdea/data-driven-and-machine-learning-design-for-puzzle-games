package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.service;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.trainingsample.TrainingSampleDto;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TrainingSampleExporter {
    /**
     * This class produces .csv, which is the final file to be fed to ML model.
     * Sample dtos include both feature vector and label.
     */

    // This is populated by loading FeatureSchema.json at startup:
    private final List<Map<String, Object>> featureSchema;

    private static final Logger logger = LoggerFactory.getLogger(TrainingSampleExporter.class);

    public TrainingSampleExporter(FeatureSchemaLoader featureSchemaLoader) {
        this.featureSchema = featureSchemaLoader.getFeatureSchema();
    }

    public void exportToCsv(List<TrainingSampleDto> sampleDtos, Path file) throws IOException {

        // Write header ONLY if the file doesn't exist yet:
        boolean isNewFile = !Files.exists(file);

        // Ensure parent directories exist:
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                file, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND)) {

            // Write header only for the very first batch of the run:
            if (isNewFile) {
                List<String> featureNames = new ArrayList<>();
                for (Map<String, Object> featureMetadata : featureSchema) {
                    String name = (String) featureMetadata.get("name");
                    featureNames.add(name);
                }
                // List<String> featureNames -> strings joined with commas:
                String header = featureNames.stream().map(String::valueOf).collect(Collectors.joining(","));
                writer.write(header + "," + "label");
                writer.newLine();
            }

            // Write data (append rows):
            for (TrainingSampleDto dto : sampleDtos) {
                // List<Double> features -> strings joined with commas (join numerical values with commas):
                String featureValues =
                        dto.getFeatures().stream().map(String::valueOf).collect(Collectors.joining(","));

                writer.write(featureValues + "," + dto.getLabel());
                writer.newLine();
            }
            logger.info("⭐Exported {} sampleDtos to {}", sampleDtos.size(), file);

        } catch (IOException e) {
            logger.error("Failed to export sampleDtos to .csv.", e);
            throw e;
        }
    }
}
