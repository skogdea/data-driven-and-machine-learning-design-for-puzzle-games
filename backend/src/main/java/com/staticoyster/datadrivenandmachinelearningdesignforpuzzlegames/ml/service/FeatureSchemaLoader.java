package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FeatureSchemaLoader {
    /*
    This class is for loading the feature schema.
     */

    private final List<Map<String, Object>> featureSchema;
    private static final Logger logger = LoggerFactory.getLogger(FeatureSchemaLoader.class);

    public FeatureSchemaLoader(ObjectMapper mapper, @Value("${feature.schema.path}") String schemaPath)
            throws IOException {

        if (schemaPath == null || schemaPath.isEmpty()) {
            throw new IOException("The property, feature.schema.path is not set");
        }

        try (InputStream is = Files.newInputStream(Paths.get(schemaPath))) {
            Map<String, Object> root = mapper.readValue(is, new TypeReference<>() {});

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> features = (List<Map<String, Object>>) root.get("features");

            if (features == null) {
                throw new IOException("Invalid schema: missing 'features'");
            }
            this.featureSchema = List.copyOf(features);
        }
    }

    public List<Map<String, Object>> getFeatureSchema() {
        return featureSchema;
    }
}
