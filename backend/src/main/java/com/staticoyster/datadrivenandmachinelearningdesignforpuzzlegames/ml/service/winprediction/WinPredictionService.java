package com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.service.winprediction;

import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.winprediction.ImmutableWinPredictionRequest;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.winprediction.ImmutableWinPredictionResponse;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.winprediction.WinPredictionRequest;
import com.staticoyster.datadrivenandmachinelearningdesignforpuzzlegames.ml.domain.winprediction.WinPredictionResponse;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WinPredictionService {

    private final RestTemplate restTemplate;
    private final String mlPredictUrl;

    private static final Logger logger = LoggerFactory.getLogger(WinPredictionService.class);

    public WinPredictionService(RestTemplate restTemplate, @Value("${ml.predict.url}") String mlPredictUrl) {
        this.restTemplate = restTemplate;
        this.mlPredictUrl = mlPredictUrl;
    }

    // Also deal with 'retry' and 'timeout':
    @Retryable(retryFor = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 300))
    public WinPredictionResponse predict(Map<String, Double> features) {
        logger.debug("[argument] features are {}", features);
        logger.debug("Retry testing: attempting ML prediction...");

        WinPredictionRequest request =
                ImmutableWinPredictionRequest.builder().features(features).build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        logger.debug("headers are {}", headers);

        HttpEntity<WinPredictionRequest> entity = new HttpEntity<>(request, headers);
        logger.debug("The request body is {}", entity);

        ResponseEntity<WinPredictionResponse> response =
                restTemplate.postForEntity(mlPredictUrl, entity, WinPredictionResponse.class);

        return response.getBody();
    }

    // Fallback will be triggered when retry fails so the downstream can proceed:
    @Recover
    public WinPredictionResponse fallback(Exception ex, Map<String, Double> features) {

        return ImmutableWinPredictionResponse.builder()
                .winPrediction(1)
                .winProbability(0.5)
                .featureVersion("fallback")
                .modelVersion("fallback")
                .build();
    }
}
